# Chat Local em Java (Sockets TCP + Swing + AES/GCM)

Aplicação de chat multiusuário em tempo real desenvolvida em **Java puro**, utilizando comunicação cliente-servidor via **Sockets TCP**, programação concorrente com **Threads**, interface gráfica desktop em **Java Swing** e criptografia com APIs nativas do Java (`JCA`/`JCE`), sem dependências externas no `pom.xml`.

## Funcionalidades
- **Servidor multithread:** suporta múltiplos usuários conectados simultaneamente na mesma sala (`8080`).
- **Sala protegida por senha:** o `ChatServer` solicita a senha da sala no terminal ao iniciar e valida os clientes na entrada.
- **Criptografia nas mensagens:** derivação de chave com `PBKDF2` e cifragem com `AES/GCM` (`CryptoUtil`), sem gravação de histórico/log de mensagens no servidor.
- **Interface gráfica (Swing):** janelas independentes com rolagem automática e envio via `Enter`.
- **Uso em rede local:** funciona entre máquinas na mesma rede local (ou `localhost` para testes locais), respeitando os limites de rede local/NAT.
- **Notificações de sala:** avisos automáticos quando um usuário entra ou sai (`/sair`).

## Estrutura do Projeto
- `pom.xml`
- `README.md`
- `src/main/java/com/mycompany/chatlocal/Chatlocal.java`
- `src/main/java/com/mycompany/chatlocal/ChatServer.java`
- `src/main/java/com/mycompany/chatlocal/ChatClientGUI.java`
- `src/main/java/com/mycompany/chatlocal/CryptoUtil.java`

## Tecnologias Utilizadas
- Java (JDK 17+) e Maven (`pom.xml`)
- `java.net` (`ServerSocket`, `Socket`)
- `java.io` (`BufferedReader`, `PrintWriter`)
- `java.util.concurrent` (`CopyOnWriteArrayList`)
- `java.security` e `javax.crypto` (`PBKDF2`, `AES/GCM`)
- `javax.swing` (Interface Gráfica)

## Como Compilar e Executar

### 1. Compilar com Maven
Na raiz do repositório:
```bash
mvn compile
```

### 2. Inicie o Servidor (`ChatServer`)
Execute a classe principal do servidor pelo terminal (ele pedirá a senha da sala e ficará escutando na porta `8080`):
```bash
mvn exec:java -Dexec.mainClass="com.mycompany.chatlocal.ChatServer"
```
*(Ou via `java -cp target/classes com.mycompany.chatlocal.ChatServer` após compilar).*

### 3. Inicie os Clientes (`ChatClientGUI`)
Com o servidor rodando, abra quantas instâncias do cliente quiser para testar múltiplos usuários:
```bash
mvn exec:java -Dexec.mainClass="com.mycompany.chatlocal.ChatClientGUI"
```
*(No NetBeans: configure `com.mycompany.chatlocal.ChatClientGUI` como Main Class do projeto para rodar com **F6**, ou execute `ChatClientGUI.java` diretamente).*

## Próximas Melhorias Planejadas
- [ ] Permitir informar IP/host e porta diretamente na interface do `ChatClientGUI`
- [ ] Lista lateral de usuários online em tempo real
- [ ] Mensagens privadas (`/dm @usuario`)
- [ ] Criptografia de transporte com `SSLSocket` / `SSLServerSocket` ou túnel para uso remoto além da rede local
