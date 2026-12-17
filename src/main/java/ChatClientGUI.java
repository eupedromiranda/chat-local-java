import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

public class ChatClientGUI extends JFrame {
    private JTextArea areaChat;
    private JTextField campoMensagem;
    private JButton botaoEnviar;
    private PrintWriter out;
    private Socket socket;
    private String apelido;

    public ChatClientGUI() {
        // 1. Pede o apelido em uma caixinha antes de abrir o chat
        apelido = JOptionPane.showInputDialog(this, "Digite seu apelido:", "Entrar no Chat", JOptionPane.PLAIN_MESSAGE);
        if (apelido == null || apelido.isBlank()) {
            System.exit(0);
        }

        // 2. Configura a janela principal
        setTitle("Chat Local - " + apelido);
        setSize(450, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));

        // Área central onde aparecem as mensagens
        areaChat = new JTextArea();
        areaChat.setEditable(false);
        areaChat.setLineWrap(true);
        areaChat.setWrapStyleWord(true);
        areaChat.setFont(new Font("SansSerif", Font.PLAIN, 14));
        add(new JScrollPane(areaChat), BorderLayout.CENTER);

        // Painel inferior com campo de digitação e botão
        JPanel painelInferior = new JPanel(new BorderLayout(5, 5));
        painelInferior.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        campoMensagem = new JTextField();
        campoMensagem.setFont(new Font("SansSerif", Font.PLAIN, 14));
        botaoEnviar = new JButton("Enviar");

        painelInferior.add(campoMensagem, BorderLayout.CENTER);
        painelInferior.add(botaoEnviar, BorderLayout.EAST);
        add(painelInferior, BorderLayout.SOUTH);

        // 3. Ações de envio (clicar no botão ou apertar Enter)
        botaoEnviar.addActionListener(e -> enviarMensagem());
        campoMensagem.addActionListener(e -> enviarMensagem());

        // 4. Conecta no servidor em segundo plano
        conectarServidor("localhost", 8080);
    }

    private void conectarServidor(String host, int porta) {
        try {
            socket = new Socket(host, porta);
            out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // Envia o apelido como primeira mensagem (protocolo do seu servidor)
            out.println(apelido);
            areaChat.append("Conectado ao servidor como " + apelido + "!\n");

            // Thread para escutar mensagens sem travar a janela
            Thread leitor = new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        String mensagemFinal = msg;
                        // Atualiza a interface gráfica de forma segura
                        SwingUtilities.invokeLater(() -> areaChat.append(mensagemFinal + "\n"));
                    }
                } catch (IOException e) {
                    SwingUtilities.invokeLater(() -> areaChat.append("Conexão encerrada pelo servidor.\n"));
                }
            });
            leitor.setDaemon(true);
            leitor.start();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Não foi possível conectar ao servidor.\nVerifique se o ChatServer está rodando!", "Erro de Conexão", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private void enviarMensagem() {
        String texto = campoMensagem.getText().trim();
        if (!texto.isEmpty() && out != null) {
            out.println(texto);
            // Mostra a sua própria mensagem na sua tela (já que o servidor só faz broadcast para os outros)
            areaChat.append("[Você]: " + texto + "\n");
            campoMensagem.setText("");

            if (texto.equalsIgnoreCase("/sair")) {
                System.exit(0);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ChatClientGUI().setVisible(true));
    }
}
