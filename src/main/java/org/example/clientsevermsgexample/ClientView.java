
package org.example.clientsevermsgexample;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class ClientView {

    @FXML
    private Button button_send;

    @FXML
    private TextField tf_message;

    @FXML
    private VBox vbox_messages;

    @FXML
    private ScrollPane sp_main;

    private Socket socket;
    private DataInputStream input;
    private DataOutputStream output;

    @FXML
    public void initialize() {
        button_send.setOnAction(event -> sendMessage());

        new Thread(this::connectToServer).start();
    }

    private void connectToServer() {
        try {
            socket = new Socket("localhost", 6666);

            input = new DataInputStream(socket.getInputStream());
            output = new DataOutputStream(socket.getOutputStream());

            addMessage("Connected to server!");

            while (true) {
                String message = input.readUTF();
                addMessage("Server: " + message);
            }

        } catch (IOException e) {
            addMessage("Connection error: " + e.getMessage());
        }
    }

    private void sendMessage() {
        try {
            String message = tf_message.getText().trim();

            if (!message.isEmpty() && output != null) {
                output.writeUTF(message);
                output.flush();

                addMessage("You: " + message);
                tf_message.clear();
            }

        } catch (IOException e) {
            addMessage("Send error: " + e.getMessage());
        }
    }

    private void addMessage(String message) {
        Platform.runLater(() -> {
            vbox_messages.getChildren().add(new Label(message));
            sp_main.setVvalue(1.0);
        });
    }
}
