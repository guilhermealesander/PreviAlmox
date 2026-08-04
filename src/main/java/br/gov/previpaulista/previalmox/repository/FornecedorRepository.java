package br.gov.previpaulista.previalmox.repository;

import br.gov.previpaulista.previalmox.entity.Fornecedor;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FornecedorRepository extends JpaRepository<Fornecedor, Long> {

    List<Fornecedor> findAllByOrderByNomeAsc();
}
