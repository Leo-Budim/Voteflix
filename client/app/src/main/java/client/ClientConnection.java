package client;

import java.io.*;
import java.net.*;

public class ClientConnection {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    public boolean connect(String ip, int port) {
        try {
            socket = new Socket(ip, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            return true;
        } catch (IOException e) {
            System.err.println("Erro ao conectar: " + e.getMessage());
            return false;
        }
    }

    public void sendMessage(String msg) {
        System.out.println("Enviando: " + msg);
        if (out != null) out.println(msg);
    }

    public String readResponse() throws IOException {
        if (in != null) {
            String response = in.readLine();
            System.out.println("Recebido: " + response);
            return response;
        }
        return null;
    }

    public void close() throws IOException {
        if (socket != null) socket.close();
    }

    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }
}
