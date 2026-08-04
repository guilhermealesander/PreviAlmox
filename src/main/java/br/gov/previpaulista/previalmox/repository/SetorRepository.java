package br.gov.previpaulista.previalmox.repository;

import br.gov.previpaulista.previalmox.entity.Setor;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SetorRepository extends JpaRepository<Setor, Long> {

    Optional<Setor> findByNome(String nome);

    boolean existsByNome(String nome);

    boolean existsByNomeAndIdNot(String nome, Long id);

    List<Setor> findAllByOrderByNomeAsc();

    List<Setor> findByAtivoTrueOrderByNomeAsc();
}
