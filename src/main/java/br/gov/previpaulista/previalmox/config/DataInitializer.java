package br.gov.previpaulista.previalmox.config;

import br.gov.previpaulista.previalmox.entity.Categoria;
import br.gov.previpaulista.previalmox.entity.Perfil;
import br.gov.previpaulista.previalmox.entity.Setor;
import br.gov.previpaulista.previalmox.entity.Usuario;
import br.gov.previpaulista.previalmox.repository.CategoriaRepository;
import br.gov.previpaulista.previalmox.repository.PerfilRepository;
import br.gov.previpaulista.previalmox.repository.SetorRepository;
import br.gov.previpaulista.previalmox.repository.UsuarioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import java.util.Arrays;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final PerfilRepository perfilRepository;
    private final SetorRepository setorRepository;
    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;

    @Value("${app.initial-admin.password:Admin@123456}")
    private String senhaInicialAdmin;

    @Bean
    CommandLineRunner carregarDadosIniciais() {
        return args -> {
            Perfil adminPerfil = criarPerfilSeNaoExistir("ROLE_ADMIN", "Administrador do sistema");
            criarPerfilSeNaoExistir("ROLE_ALMOXARIFADO", "Operador do almoxarifado");
            criarPerfilSeNaoExistir("ROLE_SETOR", "Usuário solicitante vinculado a um setor");

            setorRepository.findByNome("Gabinete da Diretora-Presidente").ifPresent(setor -> {
                if (setorRepository.findByNome("Gabinete da Diretora Presidente").isEmpty()) {
                    setor.setNome("Gabinete da Diretora Presidente");
                    setor.setDescricao("Gabinete da Diretora Presidente");
                    setorRepository.save(setor);
                }
            });

            List.of(
                    "Jurídico",
                    "Folha",
                    "Financeiro",
                    "Gabinete da Diretora Presidente"
            ).forEach(this::criarSetorSeNaoExistir);

            List.of(
                    "Material de escritório",
                    "Material de limpeza",
                    "Informática",
                    "Copa e cozinha",
                    "Arquivo",
                    "Outros"
            ).forEach(this::criarCategoriaSeNaoExistir);

            if (!usuarioRepository.existsByUsername("admin")) {
                if (Arrays.asList(environment.getActiveProfiles()).contains("prod")
                        && (senhaInicialAdmin == null || senhaInicialAdmin.isBlank())) {
                    throw new IllegalStateException("INITIAL_ADMIN_PASSWORD é obrigatório no perfil prod.");
                }
                Usuario admin = new Usuario();
                admin.setUsername("admin");
                admin.setNome("Administrador");
                admin.setEmail("admin@previpaulista.gov.br");
                admin.setSenhaHash(passwordEncoder.encode(senhaInicialAdmin));
                admin.setAtivo(true);
                admin.setAlterarSenhaPrimeiroAcesso(true);
                admin.getPerfis().add(adminPerfil);
                usuarioRepository.save(admin);
            }
        };
    }

    private Perfil criarPerfilSeNaoExistir(String nome, String descricao) {
        return perfilRepository.findByNome(nome).orElseGet(() -> {
            Perfil perfil = new Perfil();
            perfil.setNome(nome);
            perfil.setDescricao(descricao);
            return perfilRepository.save(perfil);
        });
    }

    private void criarSetorSeNaoExistir(String nome) {
        setorRepository.findByNome(nome).orElseGet(() -> {
            Setor setor = new Setor();
            setor.setNome(nome);
            setor.setDescricao(nome);
            return setorRepository.save(setor);
        });
    }

    private void criarCategoriaSeNaoExistir(String nome) {
        categoriaRepository.findByNome(nome).orElseGet(() -> {
            Categoria categoria = new Categoria();
            categoria.setNome(nome);
            categoria.setDescricao(nome);
            return categoriaRepository.save(categoria);
        });
    }
}
