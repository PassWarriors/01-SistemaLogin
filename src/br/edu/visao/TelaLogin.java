package br.edu.visao;

import br.edu.modelo.Usuario;
import br.edu.servico.Autenticador;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/** Tela inicial Swing. Layout construído em Java para continuar editável no Eclipse. */
public class TelaLogin extends JFrame {
    private static final Color FUNDO = new Color(16, 24, 40);
    private static final Color PAINEL = new Color(255, 255, 255);
    private static final Color DESTAQUE = new Color(37, 99, 235);
    private final Autenticador autenticador;
    private final JTextField campoUsuario = new JTextField(22);
    private final JPasswordField campoSenha = new JPasswordField(22);
    private final JLabel mensagem = new JLabel(" " , SwingConstants.CENTER);
    private final JButton botaoEntrar = new JButton("Entrar");

    public TelaLogin() { this(new Autenticador()); }

    public TelaLogin(Autenticador autenticador) {
        super("PassWarriors | Acesso");
        this.autenticador = autenticador;
        montarInterface();
    }

    private void montarInterface() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(520, 570));
        setSize(520, 570);
        setLocationRelativeTo(null);

        JPanel fundo = new JPanel(new GridBagLayout());
        fundo.setBackground(FUNDO);
        JPanel cartao = new JPanel(new GridBagLayout());
        cartao.setBackground(PAINEL);
        cartao.setBorder(BorderFactory.createEmptyBorder(34, 42, 34, 42));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 8, 0);
        JLabel marca = new JLabel("PASSWARRIORS", SwingConstants.CENTER);
        marca.setForeground(DESTAQUE); marca.setFont(new Font("SansSerif", Font.BOLD, 13));
        cartao.add(marca, c);
        c.gridy++; c.insets = new Insets(0, 0, 7, 0);
        JLabel titulo = new JLabel("Bem-vindo", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 28)); titulo.setForeground(new Color(24, 35, 52));
        cartao.add(titulo, c);
        c.gridy++; c.insets = new Insets(0, 0, 27, 0);
        JLabel subtitulo = new JLabel("Entre com suas credenciais para continuar", SwingConstants.CENTER);
        subtitulo.setForeground(new Color(100, 116, 139)); cartao.add(subtitulo, c);

        c.gridwidth = 1; c.gridy++; c.gridx = 0; c.weightx = 1; c.insets = new Insets(0, 0, 8, 8);
        cartao.add(rotulo("Usuário"), c);
        c.gridx = 0; c.gridy++; c.gridwidth = 2; c.insets = new Insets(0, 0, 18, 0);
        configurarCampo(campoUsuario); cartao.add(campoUsuario, c);
        c.gridy++; c.gridwidth = 1; c.insets = new Insets(0, 0, 8, 8);
        cartao.add(rotulo("Senha"), c);
        c.gridy++; c.gridwidth = 2; c.insets = new Insets(0, 0, 8, 0);
        configurarCampo(campoSenha); cartao.add(campoSenha, c);
        c.gridy++; c.insets = new Insets(0, 0, 14, 0);
        mensagem.setForeground(new Color(185, 28, 28)); mensagem.setFont(new Font("SansSerif", Font.PLAIN, 12));
        cartao.add(mensagem, c);
        c.gridy++; c.insets = new Insets(0, 0, 14, 0);
        botaoEntrar.setBackground(DESTAQUE); botaoEntrar.setForeground(Color.WHITE);
        botaoEntrar.setFocusPainted(false); botaoEntrar.setFont(new Font("SansSerif", Font.BOLD, 14));
        botaoEntrar.setPreferredSize(new Dimension(200, 44));
        cartao.add(botaoEntrar, c);

        fundo.add(cartao);
        add(fundo, BorderLayout.CENTER);
        botaoEntrar.addActionListener(e -> autenticar());
        campoSenha.addActionListener(e -> autenticar());
        campoUsuario.addActionListener(e -> campoSenha.requestFocusInWindow());
    }

    private JLabel rotulo(String texto) {
        JLabel label = new JLabel(texto); label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(new Color(51, 65, 85)); return label;
    }

    private void configurarCampo(JTextField campo) {
        campo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
    }

    private void autenticar() {
        String nome = campoUsuario.getText().trim();
        char[] senha = campoSenha.getPassword();
        if (nome.isEmpty() || senha.length == 0) {
            mensagem.setText("Informe usuário e senha.");
            return;
        }
        botaoEntrar.setEnabled(false);
        try {
            if (autenticador.validarLogin(nome, new String(senha))) {
                mensagem.setForeground(new Color(21, 128, 61));
                mensagem.setText("Acesso autorizado.");
                abrirSelecao(autenticador.getUsuarioLogado());
            } else if (autenticador.limiteAtingido()) {
                mensagem.setText("Limite de tentativas atingido. Acesso bloqueado.");
                campoUsuario.setEnabled(false); campoSenha.setEnabled(false);
            } else {
                mensagem.setText("Usuário ou senha incorretos. Tentativa " + autenticador.getTentativas()
                        + " de " + autenticador.getMaxTentativas() + ".");
                campoSenha.setText(""); campoSenha.requestFocusInWindow();
            }
        } catch (IOException ex) {
            mensagem.setText("Não foi possível ler usuarios.txt.");
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Falha ao carregar usuários", JOptionPane.ERROR_MESSAGE);
        } finally {
            java.util.Arrays.fill(senha, '\0');
            if (!autenticador.limiteAtingido()) botaoEntrar.setEnabled(true);
        }
    }

    private void abrirSelecao(Usuario usuario) {
        dispose();
        new TelaSelecao(usuario, autenticador).setVisible(true);
    }

    public void iniciar() {
        SwingUtilities.invokeLater(() -> { setVisible(true); campoUsuario.requestFocusInWindow(); });
    }
}
