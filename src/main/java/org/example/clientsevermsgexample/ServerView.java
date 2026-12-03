
package org.example.clientsevermsgexample;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ServerView {

    @FXML
    private Button button_send;

    @FXML
    private TextField tf_message;

    @FXML
    private VBox vbox_messages;

    @FXML
    private ScrollPane sp_main;

    private ServerSocket serverSocket;
    private Socket clientSocket;
    private DataInputStream input;
    private DataOutputStream output;

    @FXML
    public void initialize() {
        button_send.setOnAction(event -> sendMessage());

        new Thread(this::startServer).start();
    }

    private void startServer() {
        try {
            serverSocket = new ServerSocket(6666);
            addMessage("Server started on port 6666");

            clientSocket = serverSocket.accept();

            input = new DataInputStream(clientSocket.getInputStream());
            output = new DataOutputStream(clientSocket.getOutputStream());

            addMessage("Client connected!");

            while (true) {
                String message = input.readUTF();
                addMessage("Client: " + message);
            }

        } catch (IOException e) {
            addMessage("Connection closed: " + e.getMessage());
        }
    }

    private void sendMessage() {
        try {
            String message = tf_message.getText().trim();

            if (!message.isEmpty() && output != null) {
                output.writeUTF(message);
                output.flush();

                addMessage("Server: " + message);
                tf_message.clear();
            }

        } catch (IOException e) {
            addMessage("Send error: " + e.getMessage());
        }
    }

    private void addMessage(String message) {
        Platform.runLater(() -> {
            vbox_messages.getChildren().add(
                    new javafx.scene.control.Label(message)
            );

            sp_main.setVvalue(1.0);
        });
    }
}
