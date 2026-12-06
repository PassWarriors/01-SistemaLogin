package br.edu.visao;

import br.edu.modelo.Usuario;
import br.edu.servico.Autenticador;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Seletor dos programas disponíveis após autenticação. */
public class TelaSelecao extends JFrame {
    private final Usuario usuario;
    private final Autenticador autenticador;

    public TelaSelecao(Usuario usuario, Autenticador autenticador) {
        super("PassWarriors | Programas");
        this.usuario = usuario;
        this.autenticador = autenticador;
        montarInterface();
    }

    private void montarInterface() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(650, 430); setMinimumSize(new Dimension(560, 390)); setLocationRelativeTo(null);
        JPanel base = new JPanel(new BorderLayout(0, 22));
        base.setBackground(new Color(16, 24, 40)); base.setBorder(BorderFactory.createEmptyBorder(30, 42, 34, 42));
        JLabel titulo = new JLabel("Olá, " + usuario.getNome() + "!", SwingConstants.CENTER);
        titulo.setForeground(Color.WHITE); titulo.setFont(new Font("SansSerif", Font.BOLD, 27));
        JLabel apoio = new JLabel("Escolha o programa que deseja acessar", SwingConstants.CENTER);
        apoio.setForeground(new Color(203, 213, 225)); apoio.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JPanel cabecalho = new JPanel(new GridLayout(2, 1, 0, 8)); cabecalho.setOpaque(false);
        cabecalho.add(titulo); cabecalho.add(apoio); base.add(cabecalho, BorderLayout.NORTH);

        JPanel opcoes = new JPanel(new GridLayout(1, 2, 18, 0)); opcoes.setOpaque(false);
        opcoes.add(criarBotao("Agenda de Contatos", "Gerencie seus contatos", () -> abrirEmDesenvolvimento("Agenda de Contatos")));
        opcoes.add(criarBotao("PassGuardian", "Acesse o programa do grupo", () -> abrirEmDesenvolvimento("PassGuardian")));
        base.add(opcoes, BorderLayout.CENTER);
        JButton sair = new JButton("Sair da conta"); sair.addActionListener(e -> voltarLogin());
        JPanel rodape = new JPanel(); rodape.setOpaque(false); rodape.add(sair); base.add(rodape, BorderLayout.SOUTH);
        add(base);
    }

    private JButton criarBotao(String titulo, String descricao, Runnable acao) {
        JButton botao = new JButton("<html><center><div style='font-size:18px'><b>" + titulo
                + "</b></div><br><div style='font-size:12px'>" + descricao + "</div></center></html>");
        botao.setBackground(Color.WHITE); botao.setForeground(new Color(30, 41, 59));
        botao.setFocusPainted(false); botao.setFont(new Font("SansSerif", Font.PLAIN, 15));
        botao.addActionListener(e -> acao.run()); return botao;
    }

    private void abrirEmDesenvolvimento(String programa) {
        JOptionPane.showMessageDialog(this, programa + " ainda não está integrado ao projeto.",
                "Programa não disponível", JOptionPane.INFORMATION_MESSAGE);
    }

    private void voltarLogin() {
        autenticador.encerrarSessao(); dispose(); new TelaLogin(autenticador).iniciar();
    }
}
