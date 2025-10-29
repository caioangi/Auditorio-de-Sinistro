package com.seguradora.auditoria.dto.auth;

import com.seguradora.auditoria.entity.enums.PerfilUsuario;

public class LoginResponse {

    private String token;
    private String type = "Bearer";
    private Long id;
    private String username;
    private String nome;
    private String email;
    private PerfilUsuario perfil;

    // Constructors
    public LoginResponse() {}

    public LoginResponse(String token, Long id, String username, String nome, String email, PerfilUsuario perfil) {
        this.token = token;
        this.id = id;
        this.username = username;
        this.nome = nome;
        this.email = email;
        this.perfil = perfil;
    }

    // Getters and Setters
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public PerfilUsuario getPerfil() {
        return perfil;
    }

    public void setPerfil(PerfilUsuario perfil) {
        this.perfil = perfil;
    }
}