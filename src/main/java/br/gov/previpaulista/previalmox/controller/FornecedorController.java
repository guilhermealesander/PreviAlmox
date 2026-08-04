package br.gov.previpaulista.previalmox.controller;

import br.gov.previpaulista.previalmox.dto.FornecedorForm;
import br.gov.previpaulista.previalmox.service.FornecedorService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/fornecedores")
public class FornecedorController {

    private final FornecedorService fornecedorService;

    public FornecedorController(FornecedorService fornecedorService) {
        this.fornecedorService = fornecedorService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("fornecedores", fornecedorService.listar());
        return "fornecedores/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("fornecedorForm", new FornecedorForm());
        return "fornecedores/form";
    }

    @PostMapping
    public String criar(
            @Valid @ModelAttribute FornecedorForm fornecedorForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return "fornecedores/form";
        }
        fornecedorService.salvar(fornecedorForm);
        redirectAttributes.addFlashAttribute("sucesso", "Fornecedor cadastrado com sucesso.");
        return "redirect:/fornecedores";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("fornecedorId", id);
        model.addAttribute("fornecedorForm", fornecedorService.paraForm(fornecedorService.buscar(id)));
        return "fornecedores/form";
    }

    @PostMapping("/{id}")
    public String atualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute FornecedorForm fornecedorForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("fornecedorId", id);
            return "fornecedores/form";
        }
        fornecedorService.atualizar(id, fornecedorForm);
        redirectAttributes.addFlashAttribute("sucesso", "Fornecedor atualizado com sucesso.");
        return "redirect:/fornecedores";
    }

    @PostMapping("/{id}/status")
    public String alternarStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        fornecedorService.alternarStatus(id);
        redirectAttributes.addFlashAttribute("sucesso", "Status do fornecedor atualizado.");
        return "redirect:/fornecedores";
    }
}
