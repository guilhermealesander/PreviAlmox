package br.gov.previpaulista.previalmox.repository;

import br.gov.previpaulista.previalmox.entity.Solicitacao;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SolicitacaoRepository extends JpaRepository<Solicitacao, Long> {

    @EntityGraph(attributePaths = {"setor", "usuarioSolicitante", "usuarioResponsavelAtendimento", "itens", "itens.produto"})
    List<Solicitacao> findTop100ByOrderByDataSolicitacaoDesc();
}
