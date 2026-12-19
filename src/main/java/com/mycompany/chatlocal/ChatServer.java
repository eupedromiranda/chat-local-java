package com.mycompany.chatlocal;

import java.io.*;
import java.net.*;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CopyOnWriteArrayList;

public class ChatServer {
    private static final List<PrintWriter> clientes = new CopyOnWriteArrayList<>();
    private static String tokenEsperado;

    public static void main(String[] args) throws Exception {
        int porta = 8080;
        String chaveSala;

        if (args.length > 0 && !args[0].isBlank()) {
            chaveSala = args[0].trim();
        } else {
            System.out.print("Digite a senha da sala (ou Enter para padrao): ");
            Scanner scanner = new Scanner(System.in);
            String digitada = scanner.nextLine();
            chaveSala = (digitada != null && !digitada.isBlank()) ? digitada.trim() : "chave-padrao-local";
        }

        tokenEsperado = CryptoUtil.tokenAutenticacao(chaveSala);

        System.out.println("Sala privada iniciada na porta " + porta + " (sem log de mensagens).");

        try (ServerSocket serverSocket = new ServerSocket(porta)) {
            while (true) {
                Socket socket = serverSocket.accept();
                new Thread(new ClientHandler(socket)).start();
            }
        } catch (IOException e) {
            System.err.println("Falha ao iniciar servidor.");
        }
    }

    private static void broadcast(String payload, PrintWriter remetente) {
        for (PrintWriter cliente : clientes) {
            if (cliente != remetente) {
                cliente.println(payload);
            }
        }
    }

    private static class ClientHandler implements Runnable {
        private final Socket socket;
        private PrintWriter out;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (
                BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), "UTF-8")
                );
                PrintWriter writer = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true
                )
            ) {
                // Linha 1: AUTH|<token>
                // Linha 2: apelido
                String authLine = in.readLine();
                String apelido = in.readLine();

                if (authLine == null || !authLine.startsWith("AUTH|")) {
                    return;
                }
                String tokenRecebido = authLine.substring("AUTH|".length()).trim();
                if (!tokenEsperado.equals(tokenRecebido)) {
                    writer.println("ERR|CHAVE_INVALIDA");
                    return;
                }

                writer.println("OK");
                this.out = writer;
                clientes.add(out);

                String nomeLimpo = (apelido != null && !apelido.isBlank()) ? apelido.trim() : "Membro";
                broadcast("SYSTEM|" + nomeLimpo + " entrou na sala.", out);

                String linha;
                while ((linha = in.readLine()) != null) {
                    if (linha.equals("CMD|SAIR")) {
                        break;
                    }
                    if (linha.startsWith("MSG|")) {
                        broadcast(linha, out);
                    }
                }

                broadcast("SYSTEM|" + nomeLimpo + " saiu da sala.", out);
            } catch (IOException ignored) {
            } finally {
                if (out != null) {
                    clientes.remove(out);
                }
                try {
                    socket.close();
                } catch (IOException ignored) {
                }
            }
        }
    }
}
