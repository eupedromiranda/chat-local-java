package com.mycompany.chatlocal;

import javax.crypto.spec.SecretKeySpec;
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.*;
import java.net.*;

public class ChatClientGUI extends JFrame {
    private JTextArea areaChat;
    private JTextField campoMensagem;
    private JButton botaoEnviar;
    private PrintWriter out;
    private Socket socket;
    private String apelido;
    private SecretKeySpec chaveAes;

    public ChatClientGUI() {
        apelido = JOptionPane.showInputDialog(this, "Digite seu apelido:", "Entrar na Sala", JOptionPane.PLAIN_MESSAGE);
        if (apelido == null || apelido.isBlank()) {
            System.exit(0);
        }

        JPasswordField campoChave = new JPasswordField();
        int opt = JOptionPane.showConfirmDialog(
            this, campoChave, "Chave da sala:", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        String chaveSala = (opt == JOptionPane.OK_OPTION) ? new String(campoChave.getPassword()) : "";
        if (chaveSala.isBlank()) {
            System.exit(0);
        }

        try {
            this.chaveAes = CryptoUtil.derivarChave(chaveSala);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao preparar chave.", "Erro", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        setTitle("Sala Local - " + apelido.trim());
        setSize(450, 500);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));

        areaChat = new JTextArea();
        areaChat.setEditable(false);
        areaChat.setLineWrap(true);
        areaChat.setWrapStyleWord(true);
        areaChat.setFont(new Font("SansSerif", Font.PLAIN, 14));
        add(new JScrollPane(areaChat), BorderLayout.CENTER);

        JPanel painelInferior = new JPanel(new BorderLayout(5, 5));
        painelInferior.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        campoMensagem = new JTextField();
        campoMensagem.setFont(new Font("SansSerif", Font.PLAIN, 14));
        botaoEnviar = new JButton("Enviar");

        painelInferior.add(campoMensagem, BorderLayout.CENTER);
        painelInferior.add(botaoEnviar, BorderLayout.EAST);
        add(painelInferior, BorderLayout.SOUTH);

        botaoEnviar.addActionListener(e -> enviarMensagem());
        campoMensagem.addActionListener(e -> enviarMensagem());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                encerrarELimpar();
            }
        });

        conectarServidor("localhost", 8080, chaveSala);
    }

    private void conectarServidor(String host, int porta, String chaveSala) {
        try {
            socket = new Socket(host, porta);
            out = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true
            );
            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), "UTF-8")
            );

            out.println("AUTH|" + CryptoUtil.tokenAutenticacao(chaveSala));
            out.println(apelido.trim());

            String resposta = in.readLine();
            if (!"OK".equals(resposta)) {
                JOptionPane.showMessageDialog(this, "Chave da sala inválida.", "Acesso negado", JOptionPane.WARNING_MESSAGE);
                encerrarELimpar();
            }

            areaChat.append("Conectado à sala.\n");

            Thread leitor = new Thread(() -> {
                try {
                    String linha;
                    while ((linha = in.readLine()) != null) {
                        if (linha.startsWith("SYSTEM|")) {
                            String aviso = linha.substring("SYSTEM|".length());
                            SwingUtilities.invokeLater(() -> areaChat.append(aviso + "\n"));
                        } else if (linha.startsWith("MSG|")) {
                            String cifrada = linha.substring("MSG|".length());
                            try {
                                String textoDecifrado = CryptoUtil.decifrar(cifrada, chaveAes);
                                SwingUtilities.invokeLater(() -> areaChat.append(textoDecifrado + "\n"));
                            } catch (Exception ex) {
                                SwingUtilities.invokeLater(() -> areaChat.append("[Mensagem ilegível/inválida]\n"));
                            }
                        }
                    }
                } catch (IOException e) {
                    SwingUtilities.invokeLater(() -> areaChat.append("Conexão encerrada.\n"));
                }
            });
            leitor.setDaemon(true);
            leitor.start();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Não foi possível conectar ao servidor.", "Erro", JOptionPane.ERROR_MESSAGE);
            encerrarELimpar();
        }
    }

    private void enviarMensagem() {
        String texto = campoMensagem.getText().trim();
        if (texto.isEmpty() || out == null) {
            return;
        }

        if (texto.equalsIgnoreCase("/sair")) {
            encerrarELimpar();
            return;
        }

        try {
            String formatada = "[" + apelido.trim() + "]: " + texto;
            String cifrada = CryptoUtil.cifrar(formatada, chaveAes);
            out.println("MSG|" + cifrada);
            areaChat.append("[Você]: " + texto + "\n");
            campoMensagem.setText("");
        } catch (Exception e) {
            areaChat.append("[Falha ao cifrar mensagem]\n");
        }
    }

    private void encerrarELimpar() {
        try {
            if (out != null) {
                out.println("CMD|SAIR");
            }
        } catch (Exception ignored) {
        }
        if (areaChat != null) {
            areaChat.setText("");
        }
        if (campoMensagem != null) {
            campoMensagem.setText("");
        }
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException ignored) {
        }
        dispose();
        System.exit(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ChatClientGUI().setVisible(true));
    }
}
