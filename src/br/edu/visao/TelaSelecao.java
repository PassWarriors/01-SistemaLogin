package br.edu.visao;

import br.edu.modelo.Usuario;
import br.edu.servico.Autenticador;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;


public class TelaSelecao extends JFrame {
    private final Usuario usuario;
    private final Autenticador autenticador;
    private final JLabel titulo = new JLabel("", SwingConstants.CENTER);
    private final JLabel instrucao = new JLabel("Escolha um programa para continuar", SwingConstants.CENTER);
    private final JButton botaoAgenda = new JButton("Agenda de Contatos");
    private final JButton botaoPassGuardian = new JButton("PassGuardian");
    private final JButton botaoSair = new JButton("Sair da conta");

    public TelaSelecao(Usuario usuario, Autenticador autenticador) {
        super("PassWarriors | Programas");
        this.usuario = usuario;
        this.autenticador = autenticador;
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(650, 420);
        setLocationRelativeTo(null);
        JPanel principal = new JPanel(new BorderLayout(16, 24));
        principal.setBackground(new Color(0x3F, 0x26, 0x4D));
        principal.setBorder(BorderFactory.createEmptyBorder(32, 38, 28, 38));

        titulo.setText("Olá, " + usuario.getNome() + "!");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 27));
        instrucao.setForeground(new Color(0xFB, 0x95, 0x53));
        instrucao.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JPanel cabecalho = new JPanel(new GridLayout(2, 1, 0, 8));
        cabecalho.setOpaque(false);
        cabecalho.add(titulo);
        cabecalho.add(instrucao);
        principal.add(cabecalho, BorderLayout.NORTH);

        JPanel programas = new JPanel(new GridLayout(1, 2, 18, 0));
        programas.setOpaque(false);
        configurarBotaoPrograma(botaoAgenda);
        configurarBotaoPrograma(botaoPassGuardian);
        programas.add(botaoAgenda);
        programas.add(botaoPassGuardian);
        principal.add(programas, BorderLayout.CENTER);

        JPanel rodape = new JPanel();
        rodape.setOpaque(false);
        rodape.add(botaoSair);
        principal.add(rodape, BorderLayout.SOUTH);
        setContentPane(principal);

        botaoAgenda.addActionListener(e -> avisarProgramaFuturo("Agenda de Contatos"));
        botaoPassGuardian.addActionListener(e -> avisarProgramaFuturo("PassGuardian"));
        botaoSair.addActionListener(e -> voltarAoLogin());
    }

    private void configurarBotaoPrograma(JButton botao) {
        botao.setBackground(Color.WHITE);
        botao.setForeground(new Color(0x5D, 0x27, 0x47));
        botao.setBorder(BorderFactory.createLineBorder(new Color(0xDB, 0x46, 0x48), 2));
        botao.setFont(new Font("SansSerif", Font.BOLD, 17));
        botao.setFocusPainted(false);
    }

    private void avisarProgramaFuturo(String nomePrograma) {
        JOptionPane.showMessageDialog(this,
                nomePrograma + " será implementado futuramente.",
                "Em desenvolvimento", JOptionPane.INFORMATION_MESSAGE);
    }

    private void voltarAoLogin() {
        autenticador.encerrarSessao();
        dispose();
        new TelaLogin(autenticador).iniciar();
    }
}
