package br.unitins.tp1.model;

import java.util.HashSet;
import java.util.Set;

import at.favre.lib.crypto.bcrypt.BCrypt;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "templatify_usuario")
public class Usuario extends DefaultEntity {

    private static final int CUSTO_BCRYPT = 12;

    @Column(nullable = false, unique = true, length = 100)
    private String login;

    @Column(length = 120)
    private String nome;

    @Column(length = 150)
    private String email;

    @Column(length = 20)
    private String telefone;

    @Column(length = 11)
    private String cpf;

    @Column(nullable = false)
    private String senha;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "templatify_usuario_perfil", joinColumns = @JoinColumn(name = "id_usuario"),
            uniqueConstraints = @UniqueConstraint(columnNames = { "id_usuario", "perfil" }))
    @Enumerated(EnumType.STRING)
    @Column(name = "perfil", nullable = false)
    private Set<Perfil> perfis = new HashSet<>();

    @ManyToOne
    @JoinColumn(name = "id_criador", unique = true)
    private Criador criador;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @ColumnDefault("'ATIVA'")
    private StatusConta status = StatusConta.ATIVA;

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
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

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public Set<Perfil> getPerfis() {
        return perfis;
    }

    public void setPerfis(Set<Perfil> perfis) {
        this.perfis = perfis;
    }

    public Criador getCriador() {
        return criador;
    }

    public void setCriador(Criador criador) {
        this.criador = criador;
    }

    public StatusConta getStatus() {
        return status;
    }

    public void setStatus(StatusConta status) {
        this.status = status;
    }

    public static String gerarHash(String senha) {
        return BCrypt.withDefaults().hashToString(CUSTO_BCRYPT, senha.toCharArray());
    }

    public static boolean validarSenha(String senha, String hash) {
        return BCrypt.verifyer().verify(senha.toCharArray(), hash).verified;
    }
}
