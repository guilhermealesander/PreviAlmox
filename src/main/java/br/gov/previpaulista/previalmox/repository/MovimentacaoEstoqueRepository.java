package br.gov.previpaulista.previalmox.repository;

import br.gov.previpaulista.previalmox.entity.MovimentacaoEstoque;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimentacaoEstoqueRepository extends JpaRepository<MovimentacaoEstoque, Long> {

    @EntityGraph(attributePaths = {"produto", "usuarioResponsavel", "fornecedor"})
    List<MovimentacaoEstoque> findTop50ByOrderByDataHoraDesc();

    long countByProdutoId(Long produtoId);

    long count();
}
