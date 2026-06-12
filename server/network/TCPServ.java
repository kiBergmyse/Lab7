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
    private final int port;
    private Selector selector;
    private final Map<String, Command> commands;
    private final server.CollectionHandler collectionHandler;

    private final ExecutorService readPool = Executors.newFixedThreadPool(10);
    private final ForkJoinPool processPool = new ForkJoinPool();
    private final ForkJoinPool sendPool = new ForkJoinPool();

    private static final Logger logger = LoggerFactory.getLogger(TCPServ.class);

    public TCPServ(int port, Map<String, Command> commands, server.CollectionHandler collectionHandler) {
        this.port = port;
        this.commands = commands;
        this.collectionHandler = collectionHandler;
    }

    public void start() throws Exception {
        initServer();
        logger.info("Сервер запущен на порту {}", port);

        while (!Thread.currentThread().isInterrupted()) {
            if (selector.select() == 0) continue;
            processSelectedKeys();
        }
    }

    private void initServer() throws IOException {
        this.selector = Selector.open();
        ServerSocketChannel serverChannel = ServerSocketChannel.open();
        serverChannel.bind(new InetSocketAddress(port));
        serverChannel.configureBlocking(false);
        serverChannel.register(selector, SelectionKey.OP_ACCEPT);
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
                    key.interestOps(key.interestOps() & ~SelectionKey.OP_READ);
                    processRequest(key);
                }
            } catch (Exception e) {
                logger.error("Ошибка при обработке ключа: ", e);
                closeChannel((SocketChannel) key.channel());
            }
        }
    }

    private void acceptConnection(ServerSocketChannel serverChannel) throws Exception {
        SocketChannel clientChannel = serverChannel.accept();
        clientChannel.configureBlocking(false);
        clientChannel.register(selector, SelectionKey.OP_READ);
        logger.info("Новое подключение: {}", clientChannel.getRemoteAddress());
    }

    private void processRequest(SelectionKey key) {
        SocketChannel clientChannel = (SocketChannel) key.channel();
        readPool.execute(() -> {
            try {
                byte[] data = readBytes(clientChannel);
                if (data == null) {
                    if (clientChannel.isOpen() && key.isValid()) {
                        key.interestOps(key.interestOps() | SelectionKey.OP_READ);
                        selector.wakeup();
                    }
                    return;
                }
                processPool.execute(() -> {
                    try {
                        Request request = deserializeRequest(data);
                        Response response = executeCommand(request);
                        sendPool.execute(() -> {
                            try {
                                sendResponse(clientChannel, response);
                                if (clientChannel.isOpen() && key.isValid()) {
                                    key.interestOps(key.interestOps() | SelectionKey.OP_READ);
                                    selector.wakeup();
                                }
                            } catch (IOException e) {
                                closeChannel(clientChannel);
                            }
                        });
                    } catch (Exception e) {
                        logger.error("Ошибка обработки:", e);
                        closeChannel(clientChannel);
                    }
                });
            } catch (Exception e) {
                logger.error("Ошибка чтения:", e);
                closeChannel(clientChannel);
            }
        });
    }

    private byte[] readBytes(SocketChannel clientChannel) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(16384);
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
            boolean success = server.DatabaseManager.registerUser(login, password);
            return new Response(success ? "Регистрация завершена" : "Этот логин уже занят", success);
        }
        if (commandName.equals("login")) {
            boolean success = server.DatabaseManager.validateUser(login, password);
            return new Response(success ? "Вход выполнен!" : "Неверный логин или пароль", success);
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