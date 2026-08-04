package br.gov.previpaulista.previalmox.controller;

import br.gov.previpaulista.previalmox.dto.SetorForm;
import br.gov.previpaulista.previalmox.service.SetorService;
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
@RequestMapping("/setores")
public class SetorController {

    private final SetorService setorService;

    public SetorController(SetorService setorService) {
        this.setorService = setorService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("setores", setorService.listar());
        return "setores/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("setorForm", new SetorForm());
        return "setores/form";
    }

    @PostMapping
    public String criar(
            @Valid @ModelAttribute SetorForm setorForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        setorService.criar(setorForm, bindingResult);
        if (bindingResult.hasErrors()) {
            return "setores/form";
        }
        redirectAttributes.addFlashAttribute("sucesso", "Setor cadastrado com sucesso.");
        return "redirect:/setores";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("setorId", id);
        model.addAttribute("setorForm", setorService.paraForm(setorService.buscar(id)));
        return "setores/form";
    }

    @PostMapping("/{id}")
    public String atualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute SetorForm setorForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        setorService.atualizar(id, setorForm, bindingResult);
        if (bindingResult.hasErrors()) {
            model.addAttribute("setorId", id);
            return "setores/form";
        }
        redirectAttributes.addFlashAttribute("sucesso", "Setor atualizado com sucesso.");
        return "redirect:/setores";
    }

    @PostMapping("/{id}/status")
    public String alternarStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        setorService.alternarStatus(id);
        redirectAttributes.addFlashAttribute("sucesso", "Status do setor atualizado.");
        return "redirect:/setores";
    }
}
