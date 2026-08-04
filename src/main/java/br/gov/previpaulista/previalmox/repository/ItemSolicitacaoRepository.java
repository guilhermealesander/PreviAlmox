package br.gov.previpaulista.previalmox.repository;

import br.gov.previpaulista.previalmox.entity.ItemSolicitacao;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ItemSolicitacaoRepository extends JpaRepository<ItemSolicitacao, Long> {

    long countByProdutoId(Long produtoId);

    @Query("""
            select i.produto.id, coalesce(sum(i.quantidadeSolicitada), 0), coalesce(sum(i.quantidadeEntregue), 0)
            from ItemSolicitacao i
            group by i.produto.id
            """)
    List<Object[]> totaisPorProduto();

    @Query("""
            select i.solicitacao.setor.nome, coalesce(sum(i.quantidadeSolicitada), 0), coalesce(sum(i.quantidadeEntregue), 0)
            from ItemSolicitacao i
            group by i.solicitacao.setor.nome
            order by i.solicitacao.setor.nome
            """)
    List<Object[]> totaisPorSetor();
}
