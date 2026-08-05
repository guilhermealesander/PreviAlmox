package br.gov.previpaulista.previalmox.controller;

import br.gov.previpaulista.previalmox.dto.AlterarSenhaForm;
import br.gov.previpaulista.previalmox.service.UsuarioService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {
    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/minha-senha")
    public String minhaSenha(Model model) {
        if (!model.containsAttribute("alterarSenhaForm")) {
            model.addAttribute("alterarSenhaForm", new AlterarSenhaForm());
        }
        return "auth/alterar-senha";
    }

    @PostMapping("/minha-senha")
    public String alterarSenha(@Valid @ModelAttribute AlterarSenhaForm alterarSenhaForm,
                               BindingResult bindingResult, Principal principal,
                               RedirectAttributes redirectAttributes) {
        if (!bindingResult.hasErrors()) {
            usuarioService.alterarPropriaSenha(principal.getName(), alterarSenhaForm, bindingResult);
        }
        if (bindingResult.hasErrors()) {
            return "auth/alterar-senha";
        }
        redirectAttributes.addFlashAttribute("sucesso", "Senha alterada com sucesso.");
        return "redirect:/";
    }
}
