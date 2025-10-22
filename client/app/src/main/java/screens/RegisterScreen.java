package screens;

import javax.swing.*;

import client.ClientConnection;
import utils.DisconnectHandler;

import java.awt.*;
import java.io.IOException;

public class RegisterScreen extends JFrame {
    private JTextField userField;
    private JPasswordField passField;
    private JButton registerButton;
    private JButton backButton; // botão de voltar
    private JLabel statusLabel;
    private ClientConnection connection;

    public RegisterScreen(ClientConnection connection) {
        super("Criar nova conta");
        this.connection = connection;
        DisconnectHandler.attach(connection, this);

        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel userLabel = new JLabel("Usuario:");
        userField = new JTextField(15);
        JLabel passLabel = new JLabel("Senha:");
        passField = new JPasswordField(15);
        registerButton = new JButton("Registrar");
        backButton = new JButton("Voltar"); // inicializa o botão
        statusLabel = new JLabel(" ");

        gbc.gridx = 0; gbc.gridy = 0; add(userLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 0; add(userField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; add(passLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 1; add(passField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; add(registerButton, gbc);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; add(backButton, gbc); // adiciona o botão
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; add(statusLabel, gbc);

        registerButton.addActionListener(e -> tryRegister());

        // ActionListener do botão voltar
        backButton.addActionListener(e -> {
            new LoginScreen(connection);
            dispose();
        });

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(320, 220);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void tryRegister() {
        String user = userField.getText().trim();
        String pass = new String(passField.getPassword());

        if (user.length() < 3 || pass.length() < 3 || user.length() > 20 || pass.length() > 20) {
            statusLabel.setText("Usuario e senha devem ter entre 3 e 20 caracteres.");
            return;
        }

        String json = String.format("{\"operacao\":\"CRIAR_USUARIO\",\"usuario\":{\"nome\":\"%s\",\"senha\":\"%s\"}}", user, pass);

        connection.sendMessage(json);
        try {
            String response = connection.readResponse();
            if (response == null) {
                statusLabel.setText("Sem resposta do servidor.");
                return;
            }

            if (response.contains("\"status\":\"201\"")) {
                JOptionPane.showMessageDialog(this, "Conta criada com sucesso!");
                new LoginScreen(connection);
                dispose();
            } else if (response.contains("\"status\":\"409\"")) {
                statusLabel.setText("Nome de usuario ja existe.");
            } else {
                statusLabel.setText("Erro: " + response);
            }
        } catch (IOException e) {
            statusLabel.setText("Erro ao ler resposta.");
        }
    }
}
