package client.network;

import common.interaction.Request;
import common.interaction.Response;
import java.io.*;
import java.net.Socket;

public class TCPClient {
    private String host;
    private int port;

    public TCPClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public Response sendRequest(Request request) {
        int attempts = 5;
        int timeout = 2000;

        for (int i = 1; i <= attempts; i++) {
            try (Socket socket = new Socket(host, port);
                OutputStream os = socket.getOutputStream();
                InputStream is = socket.getInputStream()) {
                socket.setSoTimeout(5000);

                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ObjectOutputStream oos = new ObjectOutputStream(baos);
                oos.writeObject(request);
                oos.flush();
                
                os.write(baos.toByteArray());
                os.flush();

                ObjectInputStream ois = new ObjectInputStream(is);
                return (Response) ois.readObject();

            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Попытка " + i + " из " + attempts + ": Сервер недоступен. " + e.getMessage());
                if (i < attempts) {
                    try { Thread.sleep(timeout); } catch (InterruptedException ignored) {}
                }
            }
        }
        return new Response("Сервер недоступен после " + attempts + " попыток.", false);
    }
}