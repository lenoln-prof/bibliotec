package br.escola.bibliotec.service;

import br.escola.bibliotec.model.Leitor;
import br.escola.bibliotec.model.TipoLeitor;
import br.escola.bibliotec.repository.LeitorRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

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

    public void excluir(Long id) {
        leitorRepository.deleteById(id);
    }

    public List<Leitor> buscar(String nome, TipoLeitor tipo) {
        String nomeBusca = (nome == null) ? "" : nome;
        boolean nomeVazio = nomeBusca.trim().isEmpty();
        boolean tipoVazio = tipo == null;

        if (nomeVazio && tipoVazio) {
            return listarTodos();
        }

        if (tipoVazio) {
            return leitorRepository.findByNomeContainingIgnoreCaseOrderByNomeAsc(nomeBusca);
        }

        if (nomeVazio) {
            return leitorRepository.findByTipoOrderByNomeAsc(tipo);
        }

        return leitorRepository.findByNomeContainingIgnoreCaseAndTipoOrderByNomeAsc(nomeBusca, tipo);

    }

    public Optional<Leitor> buscarPorId(Long id) {
        return leitorRepository.findById(id);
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
