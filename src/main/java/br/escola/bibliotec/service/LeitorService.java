package br.escola.bibliotec.service;

import br.escola.bibliotec.model.Leitor;
import br.escola.bibliotec.model.Livro;
import br.escola.bibliotec.repository.LeitorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LeitorService {

    private final LeitorRepository leitorRepository;

    public LeitorService(LeitorRepository leitorRepository){
        this.leitorRepository = leitorRepository;
    }

    public List<Leitor> listarTodos() { return leitorRepository.findAllByOrderByNomeAsc(); }

    public void salvar(Leitor leitor) {
        leitor.setNome(leitor.getNome().trim());
        leitor.setMatricula(leitor.getMatricula().trim());

        leitorRepository.save(leitor);
    }

    public boolean matriculaJaExiste(Leitor leitor) {
        String matricula = leitor.getMatricula();
        if (matricula == null || matricula.isBlank()) {
            return false;
        }
        return leitorRepository.findByMatricula(matricula)
                .filter(existente -> !existente.getId().equals(leitor.getId()))
                .isPresent();
    }
}
