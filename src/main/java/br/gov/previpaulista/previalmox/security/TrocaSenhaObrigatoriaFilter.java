package br.gov.previpaulista.previalmox.security;

import br.gov.previpaulista.previalmox.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@RequiredArgsConstructor
public class TrocaSenhaObrigatoriaFilter extends OncePerRequestFilter {
    private final UsuarioRepository usuarioRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String path = request.getRequestURI().substring(request.getContextPath().length());
        boolean rotaPermitida = path.equals("/minha-senha") || path.equals("/logout")
                || path.startsWith("/css/") || path.startsWith("/js/") || path.startsWith("/images/")
                || path.startsWith("/actuator/");

        if (!rotaPermitida && auth != null && auth.isAuthenticated()
                && !(auth instanceof AnonymousAuthenticationToken)
                && usuarioRepository.findByUsername(auth.getName())
                    .map(usuario -> usuario.isAlterarSenhaPrimeiroAcesso())
                    .orElse(false)) {
            response.sendRedirect(request.getContextPath() + "/minha-senha");
            return;
        }
        chain.doFilter(request, response);
    }
}
