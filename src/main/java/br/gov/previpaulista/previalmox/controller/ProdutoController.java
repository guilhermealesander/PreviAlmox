package br.gov.previpaulista.previalmox.controller;

import br.gov.previpaulista.previalmox.dto.ProdutoForm;
import br.gov.previpaulista.previalmox.entity.Produto;
import br.gov.previpaulista.previalmox.enums.UnidadeMedida;
import br.gov.previpaulista.previalmox.repository.CategoriaRepository;
import br.gov.previpaulista.previalmox.service.ProdutoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoService produtoService;
    private final CategoriaRepository categoriaRepository;

    public ProdutoController(ProdutoService produtoService, CategoriaRepository categoriaRepository) {
        this.produtoService = produtoService;
        this.categoriaRepository = categoriaRepository;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String termo, Model model) {
        model.addAttribute("produtos", produtoService.listar(termo));
        model.addAttribute("termo", termo);
        return "produtos/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("produtoForm", new ProdutoForm());
        carregarCombos(model);
        return "produtos/form";
    }

    @PostMapping
    public String criar(
            @Valid @ModelAttribute ProdutoForm produtoForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        Produto produto = produtoService.criar(produtoForm, bindingResult);
        if (bindingResult.hasErrors()) {
            carregarCombos(model);
            return "produtos/form";
        }
        redirectAttributes.addFlashAttribute("sucesso", "Produto cadastrado com sucesso.");
        return "redirect:/produtos/" + produto.getId() + "/editar";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("produtoId", id);
        model.addAttribute("produtoForm", produtoService.paraForm(produtoService.buscar(id)));
        carregarCombos(model);
        return "produtos/form";
    }

    @PostMapping("/{id}")
    public String atualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute ProdutoForm produtoForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        produtoService.atualizar(id, produtoForm, bindingResult);
        if (bindingResult.hasErrors()) {
            model.addAttribute("produtoId", id);
            carregarCombos(model);
            return "produtos/form";
        }
        redirectAttributes.addFlashAttribute("sucesso", "Produto atualizado com sucesso.");
        return "redirect:/produtos";
    }

    @PostMapping("/{id}/status")
    public String alternarStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        produtoService.alternarStatus(id);
        redirectAttributes.addFlashAttribute("sucesso", "Status do produto atualizado.");
        return "redirect:/produtos";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        boolean removido = produtoService.excluir(id);
        if (removido) {
            redirectAttributes.addFlashAttribute("sucesso", "Produto excluído com sucesso.");
        } else {
            redirectAttributes.addFlashAttribute("aviso",
                    "Produto possui histórico. Ele foi removido da lista e preservado apenas nos relatórios.");
        }
        return "redirect:/produtos";
    }

    private void carregarCombos(Model model) {
        model.addAttribute("categorias", categoriaRepository.findAll());
        model.addAttribute("unidades", UnidadeMedida.values());
    }
}
