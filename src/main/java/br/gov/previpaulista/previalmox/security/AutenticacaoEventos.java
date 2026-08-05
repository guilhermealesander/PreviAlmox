package br.gov.previpaulista.previalmox.security;

import br.gov.previpaulista.previalmox.repository.UsuarioRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class AutenticacaoEventos {
    private static final int MAX_TENTATIVAS = 5;
    private final UsuarioRepository usuarioRepository;

    @EventListener
    @Transactional
    public void sucesso(AuthenticationSuccessEvent event) {
        usuarioRepository.findByUsernameOrEmail(event.getAuthentication().getName(), event.getAuthentication().getName())
                .ifPresent(usuario -> {
                    usuario.setTentativasLoginInvalidas(0);
                    usuario.setBloqueadoAte(null);
                    usuario.setUltimoAcesso(LocalDateTime.now());
                    usuarioRepository.save(usuario);
                });
    }

    @EventListener
    @Transactional
    public void falha(AuthenticationFailureBadCredentialsEvent event) {
        String identificador = String.valueOf(event.getAuthentication().getPrincipal());
        usuarioRepository.findByUsernameOrEmail(identificador, identificador).ifPresent(usuario -> {
            int tentativas = usuario.getTentativasLoginInvalidas() + 1;
            usuario.setTentativasLoginInvalidas(tentativas);
            if (tentativas >= MAX_TENTATIVAS) {
                usuario.setBloqueadoAte(LocalDateTime.now().plusMinutes(15));
                usuario.setTentativasLoginInvalidas(0);
            }
            usuarioRepository.save(usuario);
        });
    }
}
