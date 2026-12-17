import java.io.*;
import java.net.*;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ChatServer {
    // Lista thread-safe para guardar a saída de todos os clientes conectados
    private static final List<PrintWriter> clientes = new CopyOnWriteArrayList<>();

    public static void main(String[] args) {
        int porta = 8080;
        System.out.println("Servidor de chat rodando na porta " + porta + "...");

        try (ServerSocket serverSocket = new ServerSocket(porta)) {
            while (true) {
                Socket socket = serverSocket.accept();
                // Dispara uma nova thread para cada cliente conectado
                new Thread(new ClientHandler(socket)).start();
            }
        } catch (IOException e) {
            System.err.println("Erro no servidor: " + e.getMessage());
        }
    }

    private static void broadcast(String mensagem, PrintWriter remetente) {
        for (PrintWriter cliente : clientes) {
            if (cliente != remetente) {
                cliente.println(mensagem);
            }
        }
    }

    private static class ClientHandler implements Runnable {
        private final Socket socket;
        private PrintWriter out;
        private String nome = "Anônimo";

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)
            ) {
                this.out = writer;
                clientes.add(out);

                // A primeira linha enviada pelo cliente será o nome dele
                String primeiroInput = in.readLine();
                if (primeiroInput != null && !primeiroInput.isBlank()) {
                    this.nome = primeiroInput.trim();
                }

                System.out.println(">> " + nome + " entrou no chat.");
                broadcast(">> " + nome + " entrou na sala.", out);

                String mensagem;
                while ((mensagem = in.readLine()) != null) {
                    if (mensagem.equalsIgnoreCase("/sair")) {
                        break;
                    }
                    String formatada = "[" + nome + "]: " + mensagem;
                    System.out.println(formatada);
                    broadcast(formatada, out);
                }
            } catch (IOException e) {
                System.out.println("Conexão perdida com " + nome);
            } finally {
                if (out != null) {
                    clientes.remove(out);
                }
                broadcast("<< " + nome + " saiu da sala.", out);
                System.out.println("<< " + nome + " desconectou.");
                try {
                    socket.close();
                } catch (IOException ignored) {}
            }
        }
    }
}
