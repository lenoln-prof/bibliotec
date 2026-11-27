package br.escola.bibliotec.service;

import br.escola.bibliotec.model.Categoria;
import br.escola.bibliotec.repository.CategoriaRepository;
import br.escola.bibliotec.repository.LivroRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final LivroRepository livroRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, LivroRepository livroRepository) {
        this.categoriaRepository = categoriaRepository;
        this.livroRepository = livroRepository;
    }

    public List<Categoria> listarTodas() {
        return categoriaRepository.findAllByOrderByNomeAsc();
    }

    public void salvar(Categoria categoria) {
        categoria.setNome(categoria.getNome().trim());
        categoriaRepository.save(categoria);
    }

    public Optional<Categoria> buscarPorId(Long id) {
        return categoriaRepository.findById(id);
    }

    public void excluir(Long id) {
        categoriaRepository.deleteById(id);
    }

    public boolean nomeJaExiste(Categoria categoria) {
        var nome = categoria.getNome();
        if (nome == null || nome.trim().isEmpty()) {
            return false;
        }

        return categoriaRepository.findByNomeIgnoreCase(nome).filter(
                existe -> !existe.getId().equals(categoria.getId())
                ).isPresent();
    }

    public boolean possuiLivros(Long id){
        System.out.println(id);

        return livroRepository.existsByCategoriaId(id);
    }
}
