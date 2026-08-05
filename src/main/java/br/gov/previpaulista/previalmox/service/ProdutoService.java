package br.gov.previpaulista.previalmox.service;

import br.gov.previpaulista.previalmox.dto.ProdutoForm;
import br.gov.previpaulista.previalmox.entity.Categoria;
import br.gov.previpaulista.previalmox.entity.Produto;
import br.gov.previpaulista.previalmox.repository.CategoriaRepository;
import br.gov.previpaulista.previalmox.repository.ItemSolicitacaoRepository;
import br.gov.previpaulista.previalmox.repository.MovimentacaoEstoqueRepository;
import br.gov.previpaulista.previalmox.repository.ProdutoRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ItemSolicitacaoRepository itemSolicitacaoRepository;
    private final MovimentacaoEstoqueRepository movimentacaoRepository;

    public ProdutoService(
            ProdutoRepository produtoRepository,
            CategoriaRepository categoriaRepository,
            ItemSolicitacaoRepository itemSolicitacaoRepository,
            MovimentacaoEstoqueRepository movimentacaoRepository
    ) {
        this.produtoRepository = produtoRepository;
        this.categoriaRepository = categoriaRepository;
        this.itemSolicitacaoRepository = itemSolicitacaoRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    @Transactional(readOnly = true)
    public List<Produto> listar(String termo) {
        if (StringUtils.hasText(termo)) {
            return produtoRepository.buscarPorTermo(termo.trim());
        }
        return produtoRepository.findByAtivoTrueOrderByNomeAsc();
    }

    @Transactional(readOnly = true)
    public Produto buscar(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Produto não encontrado."));
    }

    @Transactional
    public Produto criar(ProdutoForm form, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return null;
        }

        Produto produto = new Produto();
        copiarFormParaProduto(form, produto);
        produto.setCodigoInterno(gerarCodigoInterno());
        return produtoRepository.save(produto);
    }

    @Transactional
    public Produto atualizar(Long id, ProdutoForm form, BindingResult bindingResult) {
        Produto produto = buscar(id);
        if (bindingResult.hasErrors()) {
            return produto;
        }

        copiarFormParaProduto(form, produto);
        return produtoRepository.save(produto);
    }

    @Transactional
    public void alternarStatus(Long id) {
        Produto produto = buscar(id);
        produto.setAtivo(!produto.isAtivo());
        produtoRepository.save(produto);
    }

    @Transactional
    public boolean excluir(Long id) {
        Produto produto = buscar(id);
        boolean possuiHistorico = itemSolicitacaoRepository.countByProdutoId(id) > 0
                || movimentacaoRepository.countByProdutoId(id) > 0;

        if (possuiHistorico) {
            produto.setAtivo(false);
            produtoRepository.save(produto);
            return false;
        }

        produtoRepository.delete(produto);
        return true;
    }

    @Transactional(readOnly = true)
    public ProdutoForm paraForm(Produto produto) {
        ProdutoForm form = new ProdutoForm();
        form.setCodigoInterno(produto.getCodigoInterno());
        form.setNome(produto.getNome());
        form.setDescricao(produto.getDescricao());
        form.setCategoriaId(produto.getCategoria().getId());
        form.setUnidadeMedida(produto.getUnidadeMedida());
        form.setQuantidadeAtual(produto.getQuantidadeAtual());
        form.setEstoqueMinimo(produto.getEstoqueMinimo());
        form.setLocalizacaoAlmoxarifado(produto.getLocalizacaoAlmoxarifado());
        form.setAtivo(produto.isAtivo());
        form.setObservacoes(produto.getObservacoes());
        return form;
    }

    private void copiarFormParaProduto(ProdutoForm form, Produto produto) {
        Categoria categoria = categoriaRepository.findById(form.getCategoriaId())
                .orElseThrow(() -> new EntityNotFoundException("Categoria não encontrada."));

        produto.setNome(form.getNome().trim());
        produto.setDescricao(normalizar(form.getDescricao()));
        produto.setCategoria(categoria);
        produto.setUnidadeMedida(form.getUnidadeMedida());
        produto.setQuantidadeAtual(form.getQuantidadeAtual() == null ? 0 : form.getQuantidadeAtual());
        produto.setEstoqueMinimo(form.getEstoqueMinimo() == null ? 0 : form.getEstoqueMinimo());
        produto.setLocalizacaoAlmoxarifado(normalizar(form.getLocalizacaoAlmoxarifado()));
        produto.setAtivo(form.isAtivo());
        produto.setObservacoes(normalizar(form.getObservacoes()));
    }

    private String gerarCodigoInterno() {
        String codigo;
        do {
            codigo = "PRD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (produtoRepository.existsByCodigoInterno(codigo));
        return codigo;
    }

    private String normalizar(String valor) {
        return StringUtils.hasText(valor) ? valor.trim() : null;
    }
}
