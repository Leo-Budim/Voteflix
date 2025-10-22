package screens;

import javax.swing.*;

import client.ClientConnection;
import utils.DisconnectHandler;

import java.awt.*;
import java.awt.event.*;
import java.io.IOException;

public class LoginScreen extends JFrame {
    private JTextField userField;
    private JPasswordField passField;
    private JButton loginButton;
    private JLabel statusLabel;
    private JLabel registerLink;
    private ClientConnection connection;

    public LoginScreen(ClientConnection connection) {
        super("Login");
        this.connection = connection;

        
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel userLabel = new JLabel("Usuario:");
        userField = new JTextField(15);
        JLabel passLabel = new JLabel("Senha:");
        passField = new JPasswordField(15);
        loginButton = new JButton("Entrar");
        statusLabel = new JLabel(" ");

        registerLink = new JLabel("<HTML><U>Criar nova conta</U></HTML>");
        registerLink.setForeground(Color.BLUE);
        registerLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        registerLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new RegisterScreen(connection);
                dispose();
            }
        });

        gbc.gridx = 0; gbc.gridy = 0; add(userLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 0; add(userField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; add(passLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 1; add(passField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; add(loginButton, gbc);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; add(registerLink, gbc);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; add(statusLabel, gbc);

        loginButton.addActionListener(e -> tryLogin());

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(320, 220);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void tryLogin() {
        String user = userField.getText().trim();
        String pass = new String(passField.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            statusLabel.setText("Preencha todos os campos!");
            return;
        }

        String json = String.format("{\"operacao\":\"LOGIN\",\"usuario\":\"%s\",\"senha\":\"%s\"}", user, pass);

        connection.sendMessage(json);
        try {
            String response = connection.readResponse();
            if (response == null) {
                statusLabel.setText("Sem resposta do servidor.");
                return;
            }

            if (response.contains("\"status\":\"200\"")) {
                // Extrai o token do JSON
                String token = extractToken(response);
                if (token != null) {
                    statusLabel.setText("Login realizado com sucesso!");
                    new MainMenuScreen(connection, token);
                    dispose();
                } else {
                    statusLabel.setText("Erro: token não encontrado.");
                }
            } else if (response.contains("\"status\":\"403\"")) {
                statusLabel.setText("Usuario ou senha incorretos.");
            } else if (response.contains("\"status\":\"422\"")) {
                statusLabel.setText("Usuario ou senha incorretos.");
            } else {
                statusLabel.setText("Erro: " + response);
            }
        } catch (IOException e) {
            statusLabel.setText("Erro ao ler resposta.");
        }
    }

    private String extractToken(String response) {
        try {
            int start = response.indexOf("\"token\":\"") + 9;
            if (start == 8) return null;
            int end = response.indexOf("\"", start);
            return response.substring(start, end);
        } catch (Exception e) {
            return null;
        }
    }

}
