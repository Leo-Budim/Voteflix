package screens;

import javax.swing.*;

import client.ClientConnection;
import utils.DisconnectHandler;

import java.awt.*;
import java.io.IOException;

public class UserInfoScreen extends JFrame {
    private final ClientConnection connection;
    private final String token;
    private JLabel userLabel;
    private JLabel statusLabel;
    private JPasswordField newPasswordField;
    private JButton changePasswordButton;
    private JButton deleteAccountButton;

    public UserInfoScreen(ClientConnection connection, String token) {
        super("Minhas Informações");
        this.connection = connection;
        this.token = token;

        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        userLabel = new JLabel("Carregando informações...");
        JLabel passLabel = new JLabel("Nova senha:");
        newPasswordField = new JPasswordField(15);
        changePasswordButton = new JButton("Alterar senha");
        deleteAccountButton = new JButton("Excluir conta");
        JButton backButton = new JButton("Voltar");
        statusLabel = new JLabel(" ");

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; add(userLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; add(passLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 1; add(newPasswordField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; add(changePasswordButton, gbc);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; add(deleteAccountButton, gbc);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; add(backButton, gbc);
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; add(statusLabel, gbc);

        changePasswordButton.addActionListener(e -> changePassword());
        deleteAccountButton.addActionListener(e -> deleteAccount());
        backButton.addActionListener(e -> {
            new MainMenuScreen(connection, token);
            dispose();
        });

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(350, 300);
        setLocationRelativeTo(null);
        setVisible(true);

        loadUserInfo();
    }

    private void loadUserInfo() {
        String json = String.format("{\"operacao\":\"LISTAR_PROPRIO_USUARIO\",\"token\":\"%s\"}", token);

        connection.sendMessage(json);
        try {
            String response = connection.readResponse();
            if (response == null) {
                statusLabel.setText("Sem resposta do servidor.");
                return;
            }

            if (response.contains("\"status\":\"200\"")) {
                String nome = extractNome(response);
                userLabel.setText("Usuario: " + nome);
                statusLabel.setText(" ");
            } else if (response.contains("\"status\":\"401\"")) {
                statusLabel.setText("Token invalido.");
            } else if (response.contains("\"status\":\"404\"")) {
                statusLabel.setText("Usuario não encontrado.");
            } else if (response.contains("\"status\":\"422\"")) {
                statusLabel.setText("Requisição invalida.");
            } else {
                statusLabel.setText("Erro desconhecido: " + response);
            }

        } catch (IOException e) {
            statusLabel.setText("Erro ao comunicar com servidor.");
        }
    }

    private void changePassword() {
        String newPassword = new String(newPasswordField.getPassword()).trim();

        if (newPassword.isEmpty() ) {
            statusLabel.setText("Informe uma nova senha!");
            return;
        } else if (newPassword.length() < 3 || newPassword.length() > 20) {
            statusLabel.setText("A senha deve ter entre 3 e 20 caracteres.");
            return;
        }

        String json = String.format("{\"operacao\": \"EDITAR_PROPRIO_USUARIO\", \"usuario\": {\"senha\":\"%s\"}, \"token\": \"%s\"}", newPassword, token);

        connection.sendMessage(json);
        try {
            String response = connection.readResponse();
            if (response == null) {
                statusLabel.setText("Sem resposta do servidor.");
                return;
            }

            if (response.contains("\"status\":\"200\"")) {
                JOptionPane.showMessageDialog(this, "Senha alterada com sucesso!");
                newPasswordField.setText("");
                statusLabel.setText(" ");
            } else if (response.contains("\"status\":\"405\"")) {
                statusLabel.setText("A senha deve ter entre 3 e 20 caracteres.");
            } else if (response.contains("\"status\":\"401\"")) {
                statusLabel.setText("Token invalido. Faça login novamente.");
            } else if (response.contains("\"status\":\"500\"")) {
                statusLabel.setText("Erro interno no servidor. Tente novamente.");
            } else {
                statusLabel.setText("Erro inesperado: " + response);
            }
        } catch (IOException e) {
            statusLabel.setText("Erro ao comunicar com servidor.");
        }
    }

    private void deleteAccount() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Tem certeza que deseja excluir sua conta? Essa ação não podera ser desfeita.",
                "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String json = String.format("{\"operacao\":\"EXCLUIR_PROPRIO_USUARIO\",\"token\":\"%s\"}", token);

        connection.sendMessage(json);
        try {
            String response = connection.readResponse();
            if (response == null) {
                statusLabel.setText("Sem resposta do servidor.");
                return;
            }

            if (response.contains("\"status\":\"200\"")) {
                JOptionPane.showMessageDialog(this, "Conta excluída com sucesso!");
                connection.close();
                dispose();
                new ConnectionScreen();
            } else if (response.contains("\"status\":\"401\"")) {
                statusLabel.setText("Token invalido. Faça login novamente.");
            } else if (response.contains("\"status\":\"500\"")) {
                statusLabel.setText("Erro no servidor ao excluir conta.");
            } else {
                statusLabel.setText("Erro inesperado: " + response);
            }
        } catch (IOException e) {
            statusLabel.setText("Erro ao comunicar com servidor.");
        }
    }

    private String extractNome(String response) {
        try {
            int start = response.indexOf("\"usuario\":\"") + 11;
            if (start == 10) return null;
            int end = response.indexOf("\"", start);
            return response.substring(start, end);
        } catch (Exception e) {
            return "Desconhecido";
        }
    }
}
