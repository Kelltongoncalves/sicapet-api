
package br.com.sicapet.api.service;

import br.com.sicapet.api.dto.*;
import br.com.sicapet.api.repository.AnimalRepository;
import br.com.sicapet.api.entity.Tutor;
import br.com.sicapet.api.exception.ResourceNotFoundException;
import br.com.sicapet.api.repository.TutorRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TutorService {

	private final TutorRepository repository;
	private final AnimalRepository animalRepository;

	public TutorService(TutorRepository repository, AnimalRepository animalRepository) {
	    this.repository = repository;
	    this.animalRepository = animalRepository;
	}

    public TutorResponse criar(TutorRequest r) {
        Tutor t = new Tutor();
        t.setNome(r.nome());
        t.setCpf(r.cpf());
        t.setTelefone(r.telefone());
        t.setEmail(r.email());
        t.setBairro(r.bairro());

        return toResponse(repository.save(t));
    }

    public List<TutorResponse> listar() {
        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Tutor buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Tutor não encontrado: " + id));
    }
    public TutorResponse inativar(Long id) {
        Tutor tutor = buscar(id);

        tutor.setAtivo(false);

        return toResponse(repository.save(tutor));
    }

    public TutorResponse ativar(Long id) {
        Tutor tutor = buscar(id);

        tutor.setAtivo(true);

        return toResponse(repository.save(tutor));
    }

    public TutorResponse buscarResponse(Long id) {
        return toResponse(buscar(id));
    }

    // Atualizar tutor
    public TutorResponse atualizar(Long id, TutorRequest r) {

        Tutor t = buscar(id);

        t.setNome(r.nome());
        t.setCpf(r.cpf());
        t.setTelefone(r.telefone());
        t.setEmail(r.email());
        t.setBairro(r.bairro());

        return toResponse(repository.save(t));
    }

    private TutorResponse toResponse(Tutor t) {
        return new TutorResponse(
                t.getId(),
                t.getNome(),
                t.getCpf(),
                t.getTelefone(),
                t.getEmail(),
                t.getBairro(),
                t.isAtivo()
        );
    }
    public void excluir(Long id) {
        Tutor tutor = buscar(id);

        if (animalRepository.existsByTutor_Id(id)) {
            throw new IllegalArgumentException(
                "Não é possível excluir este tutor porque existem animais vinculados a ele."
            );
        }

        repository.delete(tutor);
    }
}
