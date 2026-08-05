package br.gov.previpaulista.previalmox.service;

import br.gov.previpaulista.previalmox.dto.MovimentacaoForm;
import br.gov.previpaulista.previalmox.entity.ItemSolicitacao;
import br.gov.previpaulista.previalmox.entity.MovimentacaoEstoque;
import br.gov.previpaulista.previalmox.entity.Produto;
import br.gov.previpaulista.previalmox.entity.Setor;
import br.gov.previpaulista.previalmox.entity.Solicitacao;
import br.gov.previpaulista.previalmox.entity.Usuario;
import br.gov.previpaulista.previalmox.enums.StatusSolicitacao;
import br.gov.previpaulista.previalmox.enums.TipoMovimentacao;
import br.gov.previpaulista.previalmox.repository.MovimentacaoEstoqueRepository;
import br.gov.previpaulista.previalmox.repository.ProdutoRepository;
import br.gov.previpaulista.previalmox.repository.SetorRepository;
import br.gov.previpaulista.previalmox.repository.SolicitacaoRepository;
import br.gov.previpaulista.previalmox.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;

@Service
public class MovimentacaoEstoqueService {

    private final ProdutoRepository produtoRepository;
    private final SetorRepository setorRepository;
    private final UsuarioRepository usuarioRepository;
    private final SolicitacaoRepository solicitacaoRepository;
    private final MovimentacaoEstoqueRepository movimentacaoRepository;

    public MovimentacaoEstoqueService(
            ProdutoRepository produtoRepository,
            SetorRepository setorRepository,
            UsuarioRepository usuarioRepository,
            SolicitacaoRepository solicitacaoRepository,
            MovimentacaoEstoqueRepository movimentacaoRepository
    ) {
        this.produtoRepository = produtoRepository;
        this.setorRepository = setorRepository;
        this.usuarioRepository = usuarioRepository;
        this.solicitacaoRepository = solicitacaoRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    @Transactional(readOnly = true)
    public List<Solicitacao> ultimasSolicitacoes() {
        return solicitacaoRepository.findTop100ByOrderByDataSolicitacaoDesc();
    }

    @Transactional(readOnly = true)
    public List<MovimentacaoEstoque> ultimasMovimentacoes() {
        return movimentacaoRepository.findTop50ByOrderByDataHoraDesc();
    }

    @Transactional
    public Solicitacao registrar(MovimentacaoForm form, String username, BindingResult bindingResult) {
        validarQuantidades(form, bindingResult);
        if (bindingResult.hasErrors()) {
            return null;
        }

        Produto produto = produtoRepository.findByIdParaAtualizacao(form.getProdutoId())
                .orElseThrow(() -> new EntityNotFoundException("Produto não encontrado."));
        Setor setor = setorRepository.findById(form.getSetorId())
                .orElseThrow(() -> new EntityNotFoundException("Setor não encontrado."));
        Usuario usuario = usuarioRepository.findByUsernameOrEmail(username, username)
                .orElseThrow(() -> new EntityNotFoundException("Usuário autenticado não encontrado."));

        int quantidadeAnterior = produto.getQuantidadeAtual();
        int quantidadePosterior = quantidadeAnterior - form.getQuantidadeEntregue();

        if (quantidadePosterior < 0) {
            bindingResult.rejectValue("quantidadeEntregue", "estoque.insuficiente",
                    "A quantidade entregue deixaria o produto com estoque negativo.");
            return null;
        }

        Solicitacao solicitacao = new Solicitacao();
        solicitacao.setProtocolo(gerarProtocolo());
        solicitacao.setSetor(setor);
        solicitacao.setUsuarioSolicitante(usuario);
        solicitacao.setUsuarioResponsavelAtendimento(usuario);
        solicitacao.setDataAtendimento(LocalDateTime.now());
        solicitacao.setStatus(definirStatus(form.getQuantidadeSolicitada(), form.getQuantidadeEntregue()));
        solicitacao.setObservacoes(normalizar(form.getObservacao()));

        ItemSolicitacao item = new ItemSolicitacao();
        item.setProduto(produto);
        item.setQuantidadeSolicitada(form.getQuantidadeSolicitada());
        item.setQuantidadeEntregue(form.getQuantidadeEntregue());
        item.setObservacao(normalizar(form.getObservacao()));
        solicitacao.adicionarItem(item);

        Solicitacao solicitacaoSalva = solicitacaoRepository.save(solicitacao);

        if (form.getQuantidadeEntregue() > 0) {
            MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
            movimentacao.setProduto(produto);
            movimentacao.setTipo(TipoMovimentacao.SAIDA);
            movimentacao.setQuantidade(form.getQuantidadeEntregue());
            movimentacao.setQuantidadeAnterior(quantidadeAnterior);
            movimentacao.setQuantidadePosterior(quantidadePosterior);
            movimentacao.setUsuarioResponsavel(usuario);
            movimentacao.setSolicitacao(solicitacaoSalva);
            movimentacao.setMotivo("Entrega ao setor " + setor.getNome());
            movimentacao.setObservacao(normalizar(form.getObservacao()));

            produto.setQuantidadeAtual(quantidadePosterior);
            produtoRepository.save(produto);
            movimentacaoRepository.save(movimentacao);
        }

        return solicitacaoSalva;
    }

    private void validarQuantidades(MovimentacaoForm form, BindingResult bindingResult) {
        if (form.getQuantidadeSolicitada() == null || form.getQuantidadeEntregue() == null) {
            return;
        }

        if (form.getQuantidadeEntregue() > form.getQuantidadeSolicitada()) {
            bindingResult.rejectValue("quantidadeEntregue", "entrega.maior.que.solicitada",
                    "A quantidade entregue não pode ser maior que a solicitada.");
        }
    }

    private StatusSolicitacao definirStatus(int solicitada, int entregue) {
        if (entregue == 0) {
            return StatusSolicitacao.PENDENTE;
        }
        if (entregue < solicitada) {
            return StatusSolicitacao.PARCIALMENTE_ATENDIDA;
        }
        return StatusSolicitacao.ATENDIDA;
    }

    private String gerarProtocolo() {
        return "SOL-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private String normalizar(String valor) {
        return StringUtils.hasText(valor) ? valor.trim() : null;
    }
}
