package br.escola.bibliotec.service;

import br.escola.bibliotec.exception.RegraNegocioException;
import br.escola.bibliotec.model.Emprestimo;
import br.escola.bibliotec.model.Livro;
import br.escola.bibliotec.repository.EmprestimoRepository;
import br.escola.bibliotec.repository.LivroRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LivroService {

    private final LivroRepository livroRepository;
    private final EmprestimoRepository emprestimoRepository;

    public LivroService(LivroRepository livroRepository, EmprestimoRepository emprestimoRepository) {
        this.livroRepository = livroRepository;
        this.emprestimoRepository = emprestimoRepository;
    }

    public List<Livro> listarTodos() {
        return livroRepository.findAllByOrderByTituloAsc();
    }

    public List<Livro> listarDisponiveis() {
        return livroRepository.findByQuantidadeDisponivelIsGreaterThan(0);
    }

    public void salvar(Livro livro) {
        livro.setTitulo(livro.getTitulo().trim());
        livro.setAutor(livro.getAutor().trim());

        if (livro.getId() == null) {
            livro.setQuantidadeDisponivel(livro.getQuantidadeTotal());
        } else {
            Livro atual = livroRepository.findById(livro.getId()).orElseThrow();
            int emprestados = atual.getQuantidadeTotal() - atual.getQuantidadeDisponivel();
            livro.setQuantidadeDisponivel(livro.getQuantidadeTotal() - emprestados);
        }
        livroRepository.save(livro);
    }

    public Optional<Livro> buscarPorId(Long id) {
        return livroRepository.findById(id);
    }

    public void excluir(Long id) {
        if (emprestimoRepository.existsByLivroId(id)) {
            throw new RegraNegocioException("Livro com empréstimos não pode ser excluído");
        }
        livroRepository.deleteById(id);
    }

    public List<Livro> buscar(String titulo, Long categoriaId) {
        if (categoriaId != null) {
            return livroRepository.findByCategoriaIdOrderByTituloAsc(categoriaId);
        }

        if ((titulo == null || titulo.isBlank())) {
            return listarTodos();
        }

        return livroRepository.findByTituloContainingIgnoreCaseOrderByTituloAsc(titulo.trim());
    }

    public boolean isbnJaExiste(Livro livro) {
        String isbn = livro.getIsbn();
        if (isbn == null || isbn.isBlank()) {
            return false;
        }
        return livroRepository.findByIsbn(isbn)
                .filter(existente -> !existente.getId().equals(livro.getId()))
                .isPresent();
    }

}