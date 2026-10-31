package br.escola.bibliotec.controller.web;

import br.escola.bibliotec.exception.RegraNegocioException;
import br.escola.bibliotec.model.Leitor;
import br.escola.bibliotec.model.TipoLeitor;
import br.escola.bibliotec.service.LeitorService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/leitores")
public class LeitorController {
    private final LeitorService leitorService;

    public LeitorController(LeitorService leitorService) {
        this.leitorService = leitorService;
    }

    @GetMapping
    public String listar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) TipoLeitor tipo,
            Model model) {

        List<Leitor> leitores = leitorService.buscar(nome, tipo);

        model.addAttribute("nome", nome);
        model.addAttribute("tipos", tipos());
        model.addAttribute("tipo", tipo);
        model.addAttribute("quantidade", leitorService.emprestimosAtivos(leitores));

        model.addAttribute("leitores", leitores);

        return "leitores/lista";
    }

    @ModelAttribute("tipos")
    public TipoLeitor[] tipos() {
        return TipoLeitor.values();
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("leitor", new Leitor());
        return "leitores/form";
    }

    @PostMapping
    public String salvar(@Valid @ModelAttribute("leitor") Leitor leitor,
                         BindingResult resultado,
                         RedirectAttributes redirectAttributes) {
        if (leitorService.matriculaJaExiste(leitor)) {
            resultado.rejectValue("matricula", "matricula.duplicada",
                    "Já existe um leitor com esta matrícula");
        }
        String mensagem = leitor.getId() == null ? "Leitor salvo com sucesso!" : "Leitor editado com sucesso!";
        if (resultado.hasErrors()) {
            return "leitores/form";
        }
        leitorService.salvar(leitor);
        redirectAttributes.addFlashAttribute("mensagem", mensagem);
        return "redirect:/leitores";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Optional<Leitor> leitor = leitorService.buscarPorId(id);

        if (leitor.isEmpty()) {
            return "redirect:/leitores";
        }

        model.addAttribute("leitor", leitor.get());
        return "leitores/form";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id,
                          RedirectAttributes redirectAttributes) {
        try {
            leitorService.excluir(id);
            redirectAttributes.addFlashAttribute("mensagem", "Leitor excluído com sucesso!");
            return "redirect:/leitores";
        } catch (RegraNegocioException ex) {
            redirectAttributes.addFlashAttribute("erro", ex.getMessage());
            return "redirect:/leitores";
        }
    }
}
