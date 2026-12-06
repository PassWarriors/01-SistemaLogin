package br.edu.servico;

import br.edu.modelo.Usuario;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class Autenticador {
    private static final int MAX_TENTATIVAS = 3;
    private final Path arquivoUsuarios;
    private int tentativas;
    private Usuario usuarioLogado;

    public Autenticador() { this(Paths.get("usuarios.txt")); }

    public Autenticador(Path arquivoUsuarios) {
        if (arquivoUsuarios == null) throw new IllegalArgumentException("Arquivo de usuários obrigatório.");
        this.arquivoUsuarios = arquivoUsuarios;
    }

    public synchronized boolean validarLogin(String nome, String senha) throws IOException {
        if (limiteAtingido()) return false;
        if (nome == null || nome.trim().isEmpty() || senha == null || senha.isEmpty()) {
            tentativas++;
            return false;
        }
        String hash = gerarHash(senha);
        for (Usuario usuario : carregarUsuarios()) {
            if (usuario.getNome().equals(nome.trim()) && compararSeguro(usuario.getSenhaHash(), hash)) {
                usuarioLogado = usuario;
                tentativas = 0;
                return true;
            }
        }
        tentativas++;
        return false;
    }

    public synchronized boolean limiteAtingido() { return tentativas >= MAX_TENTATIVAS; }
    public synchronized int getTentativas() { return tentativas; }
    public int getMaxTentativas() { return MAX_TENTATIVAS; }
    public synchronized Usuario getUsuarioLogado() { return usuarioLogado; }
    public synchronized void encerrarSessao() { usuarioLogado = null; }

    private List<Usuario> carregarUsuarios() throws IOException {
        if (!Files.exists(arquivoUsuarios)) throw new IOException("Arquivo de usuários não encontrado: " + arquivoUsuarios.toAbsolutePath());
        List<Usuario> usuarios = new ArrayList<>();
        try (BufferedReader leitor = Files.newBufferedReader(arquivoUsuarios, StandardCharsets.UTF_8)) {
            String linha;
            int numero = 0;
            while ((linha = leitor.readLine()) != null) {
                numero++;
                if (linha.trim().isEmpty() || linha.trim().startsWith("#")) continue;
                String[] partes = linha.split(";", -1);
                if (partes.length != 2 || partes[0].trim().isEmpty() || !partes[1].trim().matches("[0-9a-fA-F]{64}")) {
                    throw new IOException("Cadastro inválido na linha " + numero + " do arquivo de usuários.");
                }
                usuarios.add(new Usuario(partes[0], partes[1]));
            }
        }
        return Collections.unmodifiableList(usuarios);
    }

    private static String gerarHash(String senha) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(senha.getBytes(StandardCharsets.UTF_8));
            StringBuilder resultado = new StringBuilder(64);
            for (byte b : bytes) resultado.append(String.format("%02x", b & 0xff));
            return resultado.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 não está disponível nesta instalação Java.", e);
        }
    }

    private static boolean compararSeguro(String esperado, String recebido) {
        return MessageDigest.isEqual(esperado.toLowerCase().getBytes(StandardCharsets.US_ASCII), recebido.getBytes(StandardCharsets.US_ASCII));
    }
}
