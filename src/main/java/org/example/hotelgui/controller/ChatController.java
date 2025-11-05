package org.example.hotelgui.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.hotelgui.servicios.ChatClient;

public class ChatController {
    @FXML private TextArea txtArea;
    @FXML private TextField txtInput;
    @FXML private TextField txtNombre;
    @FXML private Button btnConectar;

    private ChatClient client;

    @FXML
    public void onConnect() {
        try {
            client = new ChatClient();
            client.connect("localhost", 6000, txtNombre.getText(),
                    msg -> Platform.runLater(() -> txtArea.appendText(msg + "\n")));
            btnConectar.setDisable(true);
        } catch (Exception e) {
            txtArea.appendText("Error al conectar: " + e.getMessage() + "\n");
        }
    }

    @FXML
    public void onSend() {
        String msg = txtInput.getText().trim();
        if (msg.isEmpty()) return;
        client.sendMessage(msg);
        txtInput.clear();
    }
}
