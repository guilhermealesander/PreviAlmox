package br.gov.previpaulista.previalmox.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

public class UsuarioForm {

    @NotBlank(message = "Informe o usuário.")
    private String username;

    @NotBlank(message = "Informe o nome.")
    private String nome;

    @Email(message = "Informe um e-mail válido.")
    @NotBlank(message = "Informe o e-mail.")
    private String email;

    private String senha;

    private Long setorId;

    private List<Long> perfilIds = new ArrayList<>();

    private boolean ativo = true;

    private boolean alterarSenhaPrimeiroAcesso = true;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public Long getSetorId() {
        return setorId;
    }

    public void setSetorId(Long setorId) {
        this.setorId = setorId;
    }

    public List<Long> getPerfilIds() {
        return perfilIds;
    }

    public void setPerfilIds(List<Long> perfilIds) {
        this.perfilIds = perfilIds;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public boolean isAlterarSenhaPrimeiroAcesso() {
        return alterarSenhaPrimeiroAcesso;
    }

    public void setAlterarSenhaPrimeiroAcesso(boolean alterarSenhaPrimeiroAcesso) {
        this.alterarSenhaPrimeiroAcesso = alterarSenhaPrimeiroAcesso;
    }
}
