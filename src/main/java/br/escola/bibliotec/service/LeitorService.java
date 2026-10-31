package br.escola.bibliotec.service;

import br.escola.bibliotec.exception.RegraNegocioException;
import br.escola.bibliotec.model.Leitor;
import br.escola.bibliotec.model.StatusEmprestimo;
import br.escola.bibliotec.model.TipoLeitor;
import br.escola.bibliotec.repository.EmprestimoRepository;
import br.escola.bibliotec.repository.LeitorRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class LeitorService {

    private final LeitorRepository leitorRepository;
    private final EmprestimoRepository emprestimoRepository;

    public LeitorService(LeitorRepository leitorRepository, EmprestimoRepository emprestimoRepository) {
        this.leitorRepository = leitorRepository;
        this.emprestimoRepository = emprestimoRepository;
    }

    public List<Leitor> listarTodos() {
        return leitorRepository.findAllByOrderByNomeAsc();
    }

    public void salvar(Leitor leitor) {
        leitor.setNome(leitor.getNome().trim());
        leitor.setMatricula(leitor.getMatricula().trim());

        leitorRepository.save(leitor);
    }

    public void excluir(Long id) {
        if (emprestimoRepository.existsByLeitorId(id)) {
            throw new RegraNegocioException("Leitor com empréstimos não pode ser excluído");
        }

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

    public Map<Long, Long> emprestimosAtivos(List<Leitor> leitores) {
        Map<Long, Long> ativos = new HashMap<>();
        for (Leitor leitor : leitores) {
            ativos.put(leitor.getId(), emprestimoRepository.countByLeitorIdAndStatus(leitor.getId(), StatusEmprestimo.ATIVO));
        }

        return ativos;
    }
}
