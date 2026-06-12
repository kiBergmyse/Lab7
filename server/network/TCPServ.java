package server.network;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import common.interaction.Request;
import common.interaction.Response;
import server.commands.Command;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;

public class TCPServ {
    private static final int BUFFER_SIZE = 16384;
    private static final Logger logger = LoggerFactory.getLogger(TCPServ.class);

    private final int port;
    private Selector selector;
    private final Map<String, Command> commands;
    private final server.CollectionHandler collectionHandler;

    private final ExecutorService readPool = Executors.newFixedThreadPool(10);
    private final ForkJoinPool processPool = new ForkJoinPool();
    private final ForkJoinPool sendPool = new ForkJoinPool();

    public TCPServ(int port, Map<String, Command> commands, server.CollectionHandler collectionHandler) {
        this.port = port;
        this.commands = commands;
        this.collectionHandler = collectionHandler;
    }

    public void start() throws Exception {
        initServer();
        logger.info("Сервер запущен на порту {}", port);
        mainLoop();
    }

    private void initServer() throws IOException {
        this.selector = Selector.open();
        ServerSocketChannel serverChannel = ServerSocketChannel.open();
        serverChannel.bind(new InetSocketAddress(port));
        serverChannel.configureBlocking(false);
        serverChannel.register(selector, SelectionKey.OP_ACCEPT);
    }

    private void mainLoop() throws IOException {
        while (!Thread.currentThread().isInterrupted()) {
            if (selector.select() == 0) continue;
            processSelectedKeys();
        }
    }

    private void processSelectedKeys() {
        Iterator<SelectionKey> keys = selector.selectedKeys().iterator();
        while (keys.hasNext()) {
            SelectionKey key = keys.next();
            keys.remove();
            if (!key.isValid()) continue;

            try {
                if (key.isAcceptable()) {
                    acceptConnection((ServerSocketChannel) key.channel());
                } else if (key.isReadable()) {
                    handleReadableKey(key);
                }
            } catch (Exception e) {
                logger.error("Ошибка при обработке ключа: ", e);
                closeChannel((SocketChannel) key.channel());
            }
        }
    }

    private void handleReadableKey(SelectionKey key) {
        key.interestOps(key.interestOps() & ~SelectionKey.OP_READ);
        processRequest(key);
    }

    private void acceptConnection(ServerSocketChannel serverChannel) throws Exception {
        SocketChannel clientChannel = serverChannel.accept();
        clientChannel.configureBlocking(false);
        clientChannel.register(selector, SelectionKey.OP_READ);
        logger.info("Новое подключение: {}", clientChannel.getRemoteAddress());
    }

    private void processRequest(SelectionKey key) {
        SocketChannel clientChannel = (SocketChannel) key.channel();
        readPool.execute(() -> readAndHandle(key, clientChannel));
    }

    private void readAndHandle(SelectionKey key, SocketChannel clientChannel) {
        try {
            byte[] data = readBytes(clientChannel);
            if (data == null) {
                restoreReadInterest(key, clientChannel);
                return;
            }
            processPool.execute(() -> processDataAndRespond(key, clientChannel, data));
        } catch (Exception e) {
            logger.error("Ошибка чтения:", e);
            closeChannel(clientChannel);
        }
    }

    private void restoreReadInterest(SelectionKey key, SocketChannel clientChannel) {
        if (clientChannel.isOpen() && key.isValid()) {
            key.interestOps(key.interestOps() | SelectionKey.OP_READ);
            selector.wakeup();
        }
    }

    private void processDataAndRespond(SelectionKey key, SocketChannel clientChannel, byte[] data) {
        try {
            Request request = deserializeRequest(data);
            Response response = executeCommand(request);
            sendPool.execute(() -> sendAndRestoreRead(key, clientChannel, response));
        } catch (Exception e) {
            logger.error("Ошибка обработки:", e);
            closeChannel(clientChannel);
        }
    }

    private void sendAndRestoreRead(SelectionKey key, SocketChannel clientChannel, Response response) {
        try {
            sendResponse(clientChannel, response);
            if (clientChannel.isOpen() && key.isValid()) {
                key.interestOps(key.interestOps() | SelectionKey.OP_READ);
                selector.wakeup();
            }
        } catch (IOException e) {
            closeChannel(clientChannel);
        }
    }

    private byte[] readBytes(SocketChannel clientChannel) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(BUFFER_SIZE);
        int bytesRead = clientChannel.read(buffer);

        if (bytesRead == -1) {
            logger.info("Клиент {} отключился", clientChannel.getRemoteAddress());
            closeChannel(clientChannel);
            return null;
        }
        if (bytesRead == 0) {
            return null;
        }

        buffer.flip();
        byte[] data = new byte[buffer.remaining()];
        buffer.get(data);
        return data;
    }

    private Request deserializeRequest(byte[] data) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(data))) {
            return (Request) ois.readObject();
        }
    }

    private Response executeCommand(Request request) {
        String login = request.getLogin();
        String password = request.getPassword();
        String commandName = request.getCommandName();

        if (login == null || password == null) {
            return new Response("Ошибка: Отсутствуют учетные данные", false);
        }
        if (commandName.equals("register")) {
            return handleRegistration(login, password);
        }
        if (commandName.equals("login")) {
            return handleLogin(login, password);
        }
        if (!server.DatabaseManager.validateUser(login, password)) {
            return new Response("Неверный логин или пароль", false);
        }

        collectionHandler.addToHistory(commandName);
        Command command = commands.get(commandName);
        if (command == null) {
            return new Response("Команда не найдена: " + commandName, false);
        }
        return command.execute(request);
    }

    private Response handleRegistration(String login, String password) {
        boolean success = server.DatabaseManager.registerUser(login, password);
        return new Response(success ? "Регистрация завершена" : "Этот логин уже занят", success);
    }

    private Response handleLogin(String login, String password) {
        boolean success = server.DatabaseManager.validateUser(login, password);
        return new Response(success ? "Вход выполнен!" : "Неверный логин или пароль", success);
    }

    private void sendResponse(SocketChannel clientChannel, Response response) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(response);
        oos.flush();

        ByteBuffer buffer = ByteBuffer.wrap(baos.toByteArray());
        while (buffer.hasRemaining()) {
            clientChannel.write(buffer);
        }
    }

    private void closeChannel(SocketChannel channel) {
        try {
            if (channel != null && channel.isOpen()) channel.close();
        } catch (IOException ignored) {}
    }
}