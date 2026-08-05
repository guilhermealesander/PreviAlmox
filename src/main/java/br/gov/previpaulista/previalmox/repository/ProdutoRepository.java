package br.gov.previpaulista.previalmox.repository;

import br.gov.previpaulista.previalmox.entity.Produto;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.repository.query.Param;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    Optional<Produto> findByCodigoInterno(String codigoInterno);

    @EntityGraph(attributePaths = "categoria")
    Optional<Produto> findById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Produto p where p.id = :id")
    Optional<Produto> findByIdParaAtualizacao(@Param("id") Long id);

    boolean existsByCodigoInterno(String codigoInterno);

    boolean existsByCodigoInternoAndIdNot(String codigoInterno, Long id);

    @EntityGraph(attributePaths = "categoria")
    @Query("""
            select p
            from Produto p
            where p.ativo = true
              and (
                    lower(p.nome) like lower(concat('%', :termo, '%'))
                 or lower(p.codigoInterno) like lower(concat('%', :termo, '%'))
              )
            order by p.nome
            """)
    List<Produto> buscarPorTermo(@Param("termo") String termo);

    @EntityGraph(attributePaths = "categoria")
    List<Produto> findAllByOrderByNomeAsc();

    @EntityGraph(attributePaths = "categoria")
    List<Produto> findByAtivoTrueOrderByNomeAsc();

    @EntityGraph(attributePaths = "categoria")
    @Query("""
            select p
            from Produto p
            where p.ativo = true and p.quantidadeAtual <= p.estoqueMinimo
            order by p.nome
            """)
    List<Produto> findProdutosComEstoqueBaixo();

    long countByAtivoTrue();

    @Query("select coalesce(sum(p.quantidadeAtual), 0) from Produto p where p.ativo = true")
    long somarQuantidadeAtual();
}
