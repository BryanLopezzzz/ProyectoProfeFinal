package org.example.hotelgui.servicios;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.*;

public class HotelChatServer {
    private final int port;
    private final Set<ClientHandler> clients = Collections.synchronizedSet(new HashSet<>());
    private static final Logger LOGGER = Logger.getLogger(HotelChatServer.class.getName());

    public HotelChatServer(int port) {
        this.port = port;
        configureLogger();
    }

    public void configureLogger()
    {
        try {
            LOGGER.setUseParentHandlers(false);
            var fileHandler = new FileHandler("server.log", true);
            fileHandler.setFormatter(new SimpleFormatter());
            LOGGER.addHandler(fileHandler);
            LOGGER.setLevel(Level.INFO);
        }
        catch (IOException ex) {
            System.err.println("No se ha podido generar la bitácora del servidor");
        }
    }

    public void start()
    {
        LOGGER.info("Iniciando el servidor en el puerto: " + port);
        try(ServerSocket serverSocket = new ServerSocket(port))
        {
            while(true)
            {
                Socket socket = serverSocket.accept();
                ClientHandler clientHandler = new ClientHandler(socket, this);
                clients.add(clientHandler);
                clientHandler.start();
                LOGGER.info("Conexión aceptada desde: " + socket.getRemoteSocketAddress());
            }
        }
        catch(IOException ex)
        {
            LOGGER.info("Error en el servidor: " + ex.getMessage());
        }
    }

    //METODO DE COMUNICACIÓN ENTRE EL SERVIDOR Y LOS CLIENTES
    public void broadcast(String msg) {
        synchronized (clients) {
            for (ClientHandler ch : clients) ch.send(msg);
        }
    }

    void remove(ClientHandler clientHandler)
    {
        clients.remove(clientHandler);
        LOGGER.info("Cliente eliminado de la conexión: " + clientHandler.getName());
    }

    public static void main(String[] args)
    {
        new HotelChatServer(6000).start();
    }

}
