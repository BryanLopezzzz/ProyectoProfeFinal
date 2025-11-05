package org.example.hotelgui.servicios;

import java.io.*;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ClientHandler extends Thread {
    private final Socket socket;
    private final HotelChatServer server;
    private PrintWriter out;
    private BufferedReader in;

    private String nombreUsuario = "Desconocido";

    private static final Logger LOGGER = Logger.getLogger("HotelChatServer");

    public ClientHandler(Socket socket, HotelChatServer server) {
        this.socket = socket;
        this.server = server;
    }

    public void send(String msg) {
        if (out != null) out.println(msg);
    }

    @Override
    public void run() {
        try {
            in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            out.println("Bienvenido al chat del Hotel! Envía tu nombre como primer mensaje.");

            // Primer mensaje = nombre del usuario
            String line = in.readLine();
            if (line != null && !line.isBlank()) {
                nombreUsuario = line.trim();
                server.broadcast("[Sistema] " + nombreUsuario + " se unió al chat.");
            }

            // Resto de mensajes = chat normal
            while ((line = in.readLine()) != null) {
                server.broadcast(nombreUsuario + ": " + line);
            }
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Conexión finalizada: " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
            server.remove(this);
        }
    }
}
