package br.gov.previpaulista.previalmox.security;

import br.gov.previpaulista.previalmox.entity.Usuario;
import br.gov.previpaulista.previalmox.repository.UsuarioRepository;
import java.util.List;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) {
        Usuario usuario = usuarioRepository.findByUsernameOrEmail(username, username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));

        List<SimpleGrantedAuthority> authorities = usuario.getPerfis().stream()
                .map(perfil -> new SimpleGrantedAuthority(perfil.getNome()))
                .toList();

        return User.builder()
                .username(usuario.getUsername())
                .password(usuario.getSenhaHash())
                .disabled(!usuario.isAtivo())
                .accountLocked(usuario.getBloqueadoAte() != null
                        && usuario.getBloqueadoAte().isAfter(LocalDateTime.now()))
                .authorities(authorities)
                .build();
    }
}
