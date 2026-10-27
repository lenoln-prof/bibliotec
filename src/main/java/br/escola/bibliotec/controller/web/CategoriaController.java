package br.escola.bibliotec.controller.web;

import br.escola.bibliotec.model.Categoria;
import br.escola.bibliotec.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("categorias", categoriaService.listarTodas());
        return "categorias/lista";
    }

    @GetMapping("/nova")
    public String nova(Model model) {
        model.addAttribute("categoria", new Categoria());
        return "categorias/form";
    }

    @PostMapping
    public String salvar(@Valid @ModelAttribute("categoria") Categoria categoria,
                         BindingResult resultado,
                         RedirectAttributes redirectAttributes) {
        if (categoriaService.nomeJaExiste(categoria)){
            resultado.rejectValue("nome", "nome.duplicado", "Categoria já existe.");
            return "categorias/form";
        }
        if (resultado.hasErrors()) {
            return "categorias/form";
        }

        var mensagem = categoria.getId() == null ? "Categoria salva com sucesso!" : "Categoria atualizada com sucesso!";

        categoriaService.salvar(categoria);
        redirectAttributes.addFlashAttribute("mensagem", mensagem);
        return "redirect:/categorias";
    }


    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Optional<Categoria> categoria = categoriaService.buscarPorId(id);
        if (categoria.isEmpty()) {
            return "redirect:/categorias";
        }
        model.addAttribute("categoria", categoria.get());
        return "categorias/form";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id,
                          RedirectAttributes redirectAttributes){
        if (categoriaService.possuiLivros(id)) {
            redirectAttributes.addFlashAttribute("erro", "Não é possível excluir: existem livros nesta categoria.");
            return  "redirect:/categorias";
        }
        categoriaService.excluir(id);
        redirectAttributes.addFlashAttribute("mensagem", "Categoria excluída com sucesso!");
        return  "redirect:/categorias";
    }

}
