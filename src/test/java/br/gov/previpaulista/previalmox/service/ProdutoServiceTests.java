package br.gov.previpaulista.previalmox.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import br.gov.previpaulista.previalmox.dto.ProdutoForm;
import br.gov.previpaulista.previalmox.entity.Categoria;
import br.gov.previpaulista.previalmox.entity.Produto;
import br.gov.previpaulista.previalmox.enums.UnidadeMedida;
import br.gov.previpaulista.previalmox.repository.CategoriaRepository;
import br.gov.previpaulista.previalmox.repository.ItemSolicitacaoRepository;
import br.gov.previpaulista.previalmox.repository.MovimentacaoEstoqueRepository;
import br.gov.previpaulista.previalmox.repository.ProdutoRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.validation.BindingResult;

class ProdutoServiceTests {
    private ProdutoRepository produtoRepository;
    private CategoriaRepository categoriaRepository;
    private ProdutoService service;

    @BeforeEach
    void configurar() {
        produtoRepository = mock(ProdutoRepository.class);
        categoriaRepository = mock(CategoriaRepository.class);
        service = new ProdutoService(produtoRepository, categoriaRepository,
                mock(ItemSolicitacaoRepository.class), mock(MovimentacaoEstoqueRepository.class));
        when(produtoRepository.save(any(Produto.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(produtoRepository.existsByCodigoInterno(any())).thenReturn(false);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(new Categoria()));
    }

    @Test
    void deveGerarCodigoAutomaticamenteAoCriar() {
        Produto produto = service.criar(formularioValido(), bindingResultSemErros());
        assertThat(produto.getCodigoInterno()).matches("PRD-[A-F0-9]{8}");
    }

    @Test
    void devePreservarCodigoAoEditarMesmoSeFormularioForManipulado() {
        Produto existente = new Produto();
        existente.setCodigoInterno("PRD-ORIGINAL");
        when(produtoRepository.findById(10L)).thenReturn(Optional.of(existente));
        ProdutoForm form = formularioValido();
        form.setCodigoInterno("CODIGO-MANIPULADO");

        Produto atualizado = service.atualizar(10L, form, bindingResultSemErros());
        assertThat(atualizado.getCodigoInterno()).isEqualTo("PRD-ORIGINAL");
    }

    private ProdutoForm formularioValido() {
        ProdutoForm form = new ProdutoForm();
        form.setNome("Papel A4");
        form.setCategoriaId(1L);
        form.setUnidadeMedida(UnidadeMedida.UNIDADE);
        form.setQuantidadeAtual(10);
        form.setEstoqueMinimo(2);
        return form;
    }

    private BindingResult bindingResultSemErros() {
        BindingResult result = mock(BindingResult.class);
        when(result.hasErrors()).thenReturn(false);
        return result;
    }
}
