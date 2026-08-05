package br.gov.previpaulista.previalmox.repository;

import br.gov.previpaulista.previalmox.entity.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    @EntityGraph(attributePaths = {"setor", "perfis"})
    Optional<Usuario> findById(Long id);

    @EntityGraph(attributePaths = {"setor", "perfis"})
    Optional<Usuario> findByUsernameOrEmail(String username, String email);

    @EntityGraph(attributePaths = {"setor", "perfis"})
    Optional<Usuario> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByUsernameAndIdNot(String username, Long id);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    @EntityGraph(attributePaths = {"setor", "perfis"})
    List<Usuario> findAllByOrderByNomeAsc();
}
