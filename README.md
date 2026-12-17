# Chat Local em Java (Sockets TCP + Swing)

Aplicação de chat multiusuário em tempo real desenvolvida em **Java puro**, utilizando comunicação cliente-servidor via **Sockets TCP**, programação concorrente com **Threads** e interface gráfica desktop em **Java Swing**.

## Funcionalidades
- **Servidor multithread:** suporta múltiplos usuários conectados simultaneamente na mesma sala.
- **Interface gráfica (Swing):** janelas independentes com rolagem automática e envio via `Enter`.
- **Conexão flexível:** suporte a testes locais (`localhost`) ou entre computadores na mesma rede via IP.
- **Notificações de sala:** avisos automáticos quando um usuário entra ou sai (`/sair`).

## Tecnologias Utilizadas
- Java (JDK 17+)
- `java.net` (`ServerSocket`, `Socket`)
- `java.io` (`BufferedReader`, `PrintWriter`)
- `java.util.concurrent` (`CopyOnWriteArrayList`)
- `javax.swing` (Interface Gráfica)

## Como Executar

### 1. Inicie o Servidor
Compile e execute a classe `ChatServer` primeiro (ela ficará escutando na porta `8080`):
```bash
javac src/main/java/*.java -d out
java -cp out ChatServer
```
*(No NetBeans: clique com o botão direito em `ChatServer.java` > **Run File**).*

### 2. Inicie os Clientes
Com o servidor ativo, execute `ChatClientGUI` quantas vezes quiser para simular diferentes usuários:
```bash
java -cp out ChatClientGUI
```
*(No NetBeans: clique com o botão direito em `ChatClientGUI.java` > **Run File**).*

## Próximas Melhorias Planejadas
- [ ] Lista lateral de usuários online em tempo real
- [ ] Mensagens privadas (`/dm @usuario`)
- [ ] Criptografia com `SSLSocket`
