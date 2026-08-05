package br.gov.previpaulista.previalmox.controller;

import br.gov.previpaulista.previalmox.dto.UsuarioForm;
import br.gov.previpaulista.previalmox.repository.PerfilRepository;
import br.gov.previpaulista.previalmox.repository.SetorRepository;
import br.gov.previpaulista.previalmox.service.UsuarioService;
import jakarta.validation.Valid;
import java.security.Principal;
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
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final SetorRepository setorRepository;
    private final PerfilRepository perfilRepository;

    public UsuarioController(
            UsuarioService usuarioService,
            SetorRepository setorRepository,
            PerfilRepository perfilRepository
    ) {
        this.usuarioService = usuarioService;
        this.setorRepository = setorRepository;
        this.perfilRepository = perfilRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", usuarioService.listar());
        return "usuarios/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("usuarioForm", new UsuarioForm());
        carregarCombos(model);
        return "usuarios/form";
    }

    @PostMapping
    public String criar(
            @Valid @ModelAttribute UsuarioForm usuarioForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        usuarioService.criar(usuarioForm, bindingResult);
        if (bindingResult.hasErrors()) {
            carregarCombos(model);
            return "usuarios/form";
        }
        redirectAttributes.addFlashAttribute("sucesso", "Usuário cadastrado com sucesso.");
        return "redirect:/usuarios";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("usuarioId", id);
        model.addAttribute("usuarioForm", usuarioService.paraForm(usuarioService.buscar(id)));
        carregarCombos(model);
        return "usuarios/form";
    }

    @PostMapping("/{id}")
    public String atualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute UsuarioForm usuarioForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes,
            Principal principal
    ) {
        usuarioService.atualizar(id, usuarioForm, bindingResult, principal.getName());
        if (bindingResult.hasErrors()) {
            model.addAttribute("usuarioId", id);
            carregarCombos(model);
            return "usuarios/form";
        }
        redirectAttributes.addFlashAttribute("sucesso", "Usuário atualizado com sucesso.");
        return "redirect:/usuarios";
    }

    @PostMapping("/{id}/status")
    public String alternarStatus(@PathVariable Long id, RedirectAttributes redirectAttributes, Principal principal) {
        boolean atualizado = usuarioService.alternarStatus(id, principal.getName());
        if (atualizado) {
            redirectAttributes.addFlashAttribute("sucesso", "Status do usuário atualizado.");
        } else {
            redirectAttributes.addFlashAttribute("aviso", "Você não pode desativar a própria conta.");
        }
        return "redirect:/usuarios";
    }

    private void carregarCombos(Model model) {
        model.addAttribute("setores", setorRepository.findByAtivoTrueOrderByNomeAsc());
        model.addAttribute("perfis", perfilRepository.findAllByOrderByNomeAsc());
    }
}
