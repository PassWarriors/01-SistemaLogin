package br.edu.visao;

import br.edu.modelo.Usuario;
import br.edu.servico.Autenticador;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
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

/** Interface de login Swing construída com layouts padrão do WindowBuilder. */
public class TelaLogin extends JFrame {
    private final Autenticador autenticador;
    private final JPanel painelPrincipal = new JPanel(new BorderLayout());
    private final JPanel painelCartao = new JPanel(new BorderLayout(0, 18));
    private final JPanel painelCampos = new JPanel(new GridLayout(5, 1, 0, 7));
    private final JLabel marca = new JLabel("PASSWARRIORS", SwingConstants.CENTER);
    private final JLabel titulo = new JLabel("Bem-vindo", SwingConstants.CENTER);
    private final JLabel subtitulo = new JLabel("Entre com suas credenciais para continuar", SwingConstants.CENTER);
    private final JLabel rotuloUsuario = new JLabel("Usuário");
    private final JTextField campoUsuario = new JTextField();
    private final JLabel rotuloSenha = new JLabel("Senha");
    private final JPasswordField campoSenha = new JPasswordField();
    private final JLabel mensagem = new JLabel(" ", SwingConstants.CENTER);
    private final JButton botaoEntrar = new JButton("Entrar");

    public TelaLogin() { this(new Autenticador()); }

    public TelaLogin(Autenticador autenticador) {
        super("PassWarriors | Acesso");
        this.autenticador = autenticador;
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(520, 570));
        setSize(520, 570);
        setLocationRelativeTo(null);

        painelPrincipal.setBackground(new Color(0x3F, 0x26, 0x4D));
        painelPrincipal.setBorder(BorderFactory.createEmptyBorder(35, 45, 35, 45));
        painelCartao.setBackground(Color.WHITE);
        painelCartao.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JPanel painelCabecalho = new JPanel(new GridLayout(3, 1, 0, 7));
        painelCabecalho.setOpaque(false);
        marca.setForeground(new Color(0xDB, 0x46, 0x48));
        marca.setFont(new Font("SansSerif", Font.BOLD, 13));
        titulo.setForeground(new Color(0x3F, 0x26, 0x4D));
        titulo.setFont(new Font("SansSerif", Font.BOLD, 27));
        subtitulo.setForeground(new Color(0x5D, 0x27, 0x47));
        painelCabecalho.add(marca);
        painelCabecalho.add(titulo);
        painelCabecalho.add(subtitulo);
        painelCartao.add(painelCabecalho, BorderLayout.NORTH);

        painelCampos.setOpaque(false);
        painelCampos.add(rotuloUsuario);
        painelCampos.add(campoUsuario);
        painelCampos.add(rotuloSenha);
        painelCampos.add(campoSenha);
        painelCampos.add(mensagem);
        rotuloUsuario.setForeground(new Color(0x5D, 0x27, 0x47));
        rotuloSenha.setForeground(new Color(0x5D, 0x27, 0x47));
        rotuloUsuario.setFont(new Font("SansSerif", Font.BOLD, 13));
        rotuloSenha.setFont(new Font("SansSerif", Font.BOLD, 13));
        campoUsuario.setFont(new Font("SansSerif", Font.PLAIN, 14));
        campoSenha.setFont(new Font("SansSerif", Font.PLAIN, 14));
        campoUsuario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x9F, 0x36, 0x47)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        campoSenha.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x9F, 0x36, 0x47)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        mensagem.setForeground(new Color(0x9F, 0x36, 0x47));
        painelCartao.add(painelCampos, BorderLayout.CENTER);

        JPanel painelAcao = new JPanel(new BorderLayout());
        painelAcao.setOpaque(false);
        botaoEntrar.setText("Entrar");
        botaoEntrar.setBackground(new Color(0xDB, 0x46, 0x48));
        botaoEntrar.setForeground(Color.WHITE);
        botaoEntrar.setFont(new Font("SansSerif", Font.BOLD, 14));
        botaoEntrar.setFocusPainted(false);
        botaoEntrar.setPreferredSize(new Dimension(180, 44));
        painelAcao.add(botaoEntrar, BorderLayout.CENTER);
        painelCartao.add(painelAcao, BorderLayout.SOUTH);

        painelPrincipal.add(painelCartao, BorderLayout.CENTER);
        setContentPane(painelPrincipal);

        botaoEntrar.addActionListener(evento -> autenticar());
        campoSenha.addActionListener(evento -> autenticar());
        campoUsuario.addActionListener(evento -> campoSenha.requestFocusInWindow());
    }

    private void autenticar() {
        String nome = campoUsuario.getText().trim();
        char[] senha = campoSenha.getPassword();
        if (nome.isEmpty() || senha.length == 0) {
            mensagem.setText("Informe usuário e senha.");
            java.util.Arrays.fill(senha, '\0');
            return;
        }
        botaoEntrar.setEnabled(false);
        try {
            if (autenticador.validarLogin(nome, new String(senha))) {
                abrirSelecao(autenticador.getUsuarioLogado());
            } else if (autenticador.limiteAtingido()) {
                mensagem.setText("Limite de tentativas atingido. Acesso bloqueado.");
                campoUsuario.setEnabled(false);
                campoSenha.setEnabled(false);
            } else {
                mensagem.setText("Credenciais incorretas. Tentativa " + autenticador.getTentativas()
                        + " de " + autenticador.getMaxTentativas() + ".");
                campoSenha.setText("");
                campoSenha.requestFocusInWindow();
            }
        } catch (IOException erro) {
            mensagem.setText("Não foi possível carregar os usuários.");
            JOptionPane.showMessageDialog(this, erro.getMessage(), "Erro de acesso", JOptionPane.ERROR_MESSAGE);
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
        SwingUtilities.invokeLater(() -> {
            setVisible(true);
            campoUsuario.requestFocusInWindow();
        });
    }
}
