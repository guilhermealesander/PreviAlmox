package br.gov.previpaulista.previalmox.service;

import br.gov.previpaulista.previalmox.dto.UsuarioForm;
import br.gov.previpaulista.previalmox.dto.AlterarSenhaForm;
import br.gov.previpaulista.previalmox.entity.Perfil;
import br.gov.previpaulista.previalmox.entity.Setor;
import br.gov.previpaulista.previalmox.entity.Usuario;
import br.gov.previpaulista.previalmox.repository.PerfilRepository;
import br.gov.previpaulista.previalmox.repository.SetorRepository;
import br.gov.previpaulista.previalmox.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.HashSet;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final SetorRepository setorRepository;
    private final PerfilRepository perfilRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            SetorRepository setorRepository,
            PerfilRepository perfilRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.setorRepository = setorRepository;
        this.perfilRepository = perfilRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarioRepository.findAllByOrderByNomeAsc();
    }

    @Transactional(readOnly = true)
    public Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado."));
    }

    @Transactional
    public Usuario criar(UsuarioForm form, BindingResult bindingResult) {
        validar(null, form, bindingResult, true);
        if (bindingResult.hasErrors()) {
            return null;
        }

        Usuario usuario = new Usuario();
        copiar(form, usuario);
        usuario.setSenhaHash(passwordEncoder.encode(form.getSenha()));
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario atualizar(Long id, UsuarioForm form, BindingResult bindingResult, String operador) {
        validar(id, form, bindingResult, false);
        Usuario usuario = buscar(id);
        if (usuario.getUsername().equals(operador)) {
            boolean continuaraAdmin = perfilRepository.findAllById(form.getPerfilIds()).stream()
                    .anyMatch(perfil -> "ROLE_ADMIN".equals(perfil.getNome()));
            if (!form.isAtivo()) {
                bindingResult.reject("usuario.proprio.inativo", "Você não pode desativar a própria conta.");
            }
            if (!continuaraAdmin) {
                bindingResult.reject("usuario.proprio.perfil", "Você não pode remover seu próprio perfil administrativo.");
            }
        }
        if (bindingResult.hasErrors()) {
            return usuario;
        }

        copiar(form, usuario);
        if (StringUtils.hasText(form.getSenha())) {
            usuario.setSenhaHash(passwordEncoder.encode(form.getSenha()));
        }
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public boolean alternarStatus(Long id, String operador) {
        Usuario usuario = buscar(id);
        if (usuario.getUsername().equals(operador)) {
            return false;
        }
        usuario.setAtivo(!usuario.isAtivo());
        usuarioRepository.save(usuario);
        return true;
    }

    @Transactional
    public boolean alterarPropriaSenha(String username, AlterarSenhaForm form, BindingResult bindingResult) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado."));
        if (!passwordEncoder.matches(form.getSenhaAtual(), usuario.getSenhaHash())) {
            bindingResult.rejectValue("senhaAtual", "senha.invalida", "A senha atual está incorreta.");
        }
        if (!form.getNovaSenha().equals(form.getConfirmacaoSenha())) {
            bindingResult.rejectValue("confirmacaoSenha", "senha.confirmacao", "As senhas não coincidem.");
        }
        if (passwordEncoder.matches(form.getNovaSenha(), usuario.getSenhaHash())) {
            bindingResult.rejectValue("novaSenha", "senha.repetida", "A nova senha deve ser diferente da atual.");
        }
        if (bindingResult.hasErrors()) {
            return false;
        }
        usuario.setSenhaHash(passwordEncoder.encode(form.getNovaSenha()));
        usuario.setAlterarSenhaPrimeiroAcesso(false);
        usuario.setTentativasLoginInvalidas(0);
        usuario.setBloqueadoAte(null);
        usuarioRepository.save(usuario);
        return true;
    }

    @Transactional(readOnly = true)
    public UsuarioForm paraForm(Usuario usuario) {
        UsuarioForm form = new UsuarioForm();
        form.setUsername(usuario.getUsername());
        form.setNome(usuario.getNome());
        form.setEmail(usuario.getEmail());
        form.setSetorId(usuario.getSetor() == null ? null : usuario.getSetor().getId());
        form.setPerfilIds(usuario.getPerfis().stream().map(Perfil::getId).toList());
        form.setAtivo(usuario.isAtivo());
        form.setAlterarSenhaPrimeiroAcesso(usuario.isAlterarSenhaPrimeiroAcesso());
        return form;
    }

    private void validar(Long id, UsuarioForm form, BindingResult bindingResult, boolean senhaObrigatoria) {
        if (senhaObrigatoria && !StringUtils.hasText(form.getSenha())) {
            bindingResult.rejectValue("senha", "senha.obrigatoria", "Informe a senha inicial.");
        }

        if (StringUtils.hasText(form.getSenha()) && (form.getSenha().length() < 12 || form.getSenha().length() > 72)) {
            bindingResult.rejectValue("senha", "senha.tamanho", "A senha deve ter entre 12 e 72 caracteres.");
        }

        if (StringUtils.hasText(form.getUsername())) {
            String username = form.getUsername().trim();
            boolean usernameExiste = id == null
                    ? usuarioRepository.existsByUsername(username)
                    : usuarioRepository.existsByUsernameAndIdNot(username, id);
            if (usernameExiste) {
                bindingResult.rejectValue("username", "username.duplicado", "Já existe usuário com este login.");
            }
        }

        if (StringUtils.hasText(form.getEmail())) {
            String email = form.getEmail().trim();
            boolean emailExiste = id == null
                    ? usuarioRepository.existsByEmail(email)
                    : usuarioRepository.existsByEmailAndIdNot(email, id);
            if (emailExiste) {
                bindingResult.rejectValue("email", "email.duplicado", "Já existe usuário com este e-mail.");
            }
        }

        if (form.getPerfilIds() == null || form.getPerfilIds().isEmpty()) {
            bindingResult.rejectValue("perfilIds", "perfil.obrigatorio", "Selecione pelo menos um perfil.");
        }
    }

    private void copiar(UsuarioForm form, Usuario usuario) {
        usuario.setUsername(form.getUsername().trim());
        usuario.setNome(form.getNome().trim());
        usuario.setEmail(form.getEmail().trim());
        usuario.setAtivo(form.isAtivo());
        usuario.setAlterarSenhaPrimeiroAcesso(form.isAlterarSenhaPrimeiroAcesso());
        usuario.setSetor(buscarSetor(form.getSetorId()));
        usuario.setPerfis(new HashSet<>(perfilRepository.findAllById(form.getPerfilIds())));
    }

    private Setor buscarSetor(Long setorId) {
        if (setorId == null) {
            return null;
        }
        return setorRepository.findById(setorId)
                .orElseThrow(() -> new EntityNotFoundException("Setor não encontrado."));
    }
}
