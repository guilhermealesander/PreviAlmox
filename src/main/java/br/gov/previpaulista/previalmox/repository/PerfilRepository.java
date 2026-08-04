package br.gov.previpaulista.previalmox.repository;

import br.gov.previpaulista.previalmox.entity.Perfil;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PerfilRepository extends JpaRepository<Perfil, Long> {

    Optional<Perfil> findByNome(String nome);

    List<Perfil> findAllByOrderByNomeAsc();
}
