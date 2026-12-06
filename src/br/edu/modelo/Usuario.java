package br.edu.modelo;

import java.util.Objects;

public final class Usuario {
    private final String nome;
    private final String senhaHash;

    public Usuario(String nome, String senhaHash) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do usuário é obrigatório.");
        }
        if (senhaHash == null || senhaHash.trim().isEmpty()) {
            throw new IllegalArgumentException("O hash da senha é obrigatório.");
        }
        this.nome = nome.trim();
        this.senhaHash = senhaHash.trim();
    }

    public String getNome() { return nome; }
    public String getSenhaHash() { return senhaHash; }

    @Override public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Usuario)) return false;
        Usuario outro = (Usuario) obj;
        return nome.equals(outro.nome);
    }

    @Override public int hashCode() { return Objects.hash(nome); }
}
