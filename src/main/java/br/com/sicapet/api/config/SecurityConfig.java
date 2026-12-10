
package br.com.sicapet.api.config;
import jakarta.servlet.DispatcherType;
import br.com.sicapet.api.repository.UsuarioRepository;
import br.com.sicapet.api.security.JwtAuthenticationFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(
            JwtAuthenticationFilter filter) {

        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);

        return registration;
    }

    @Bean
    public UserDetailsService userDetailsService(
        UsuarioRepository repository) {

    return email -> repository.findByEmail(email)
        .map(usuario -> User.withUsername(usuario.getEmail())
            .password(usuario.getSenha())
            .roles(usuario.getPerfil().name())
            .disabled(!usuario.isAtivo())
            .build())
        .orElseThrow(() ->
            new UsernameNotFoundException(
                "Usuário não encontrado"
            ));
    }


    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    // 1. Configuração exclusiva do console H2
    @Bean
    @Order(1)
    public SecurityFilterChain h2SecurityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .securityMatcher("/h2-console", "/h2-console/**")
            .csrf(csrf -> csrf.disable())
            .headers(headers -> headers
                .frameOptions(frame -> frame.disable())
            )
            .authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll()
            );

        return http.build();
    }
    // 2. Configuração da API SICAPET
    @Bean
    @Order(2)
    public SecurityFilterChain apiSecurityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtFilter) throws Exception {

        http
            .cors(cors -> {})
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
            	    .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
            	    .requestMatchers("/error").permitAll()

            	    // Login e documentação
            	    .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
            	    .requestMatchers(
            	        "/swagger-ui/**",
            	        "/v3/api-docs/**"
            	    ).permitAll()

            	    // Requisições CORS
            	    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

            	    // Gerenciamento de usuários: somente ADMIN
            	    .requestMatchers("/api/usuarios/**").hasRole("ADMIN")

            	    // Consultas: ADMIN e OPERADOR
            	    .requestMatchers(HttpMethod.GET,
            	        "/api/tutores/**",
            	        "/api/animais/**",
            	        "/api/relatorios/**"
            	    ).hasAnyRole("ADMIN", "OPERADOR")

            	    // Cadastros: ADMIN e OPERADOR
            	    .requestMatchers(HttpMethod.POST,
            	        "/api/tutores/**",
            	        "/api/animais/**"
            	    ).hasAnyRole("ADMIN", "OPERADOR")

            	    // Edições: somente ADMIN
            	    .requestMatchers(HttpMethod.PUT,
            	        "/api/tutores/**",
            	        "/api/animais/**"
            	    ).hasRole("ADMIN")

            	    // Exclusões: somente ADMIN
            	    .requestMatchers(HttpMethod.DELETE,
            	        "/api/tutores/**",
            	        "/api/animais/**"
            	    ).hasRole("ADMIN")

            	    .anyRequest().authenticated()
            	)
            .addFilterBefore(
                jwtFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(
            List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
