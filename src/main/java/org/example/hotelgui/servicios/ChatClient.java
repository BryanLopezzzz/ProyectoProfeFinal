package org.example.hotelgui.servicios;

import java.io.*;
import java.net.Socket;
import java.util.function.Consumer;

public class ChatClient {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    /**
     * Se conecta al servidor y envía el nombre como primer mensaje.
     */
    public void connect(String host, int port, String nombre, Consumer<String> onMsg) throws IOException {
        socket = new Socket(host, port);
        out = new PrintWriter(socket.getOutputStream(), true);
        in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        // Escucha mensajes del servidor
        new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) onMsg.accept(line);
            } catch (IOException e) {
                onMsg.accept("[Sistema] Desconectado del servidor.");
            }
        }).start();

        // Primer mensaje: nombre del usuario (sin protocolo)
        out.println(nombre);
    }

    /**
     * Envía un mensaje de chat tal cual, sin comandos especiales.
     */
    public void sendMessage(String text) {
        if (out != null) out.println(text);
    }

    public void close() throws IOException {
        if (socket != null) socket.close();
    }
}
