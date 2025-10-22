package screens;

import javax.swing.*;

import client.ClientConnection;
import utils.DisconnectHandler;

import java.awt.*;
import java.io.IOException;

public class MainMenuScreen extends JFrame {
    private final ClientConnection connection;
    private final String token;
    private JLabel statusLabel;

    public MainMenuScreen(ClientConnection connection, String token) {
        super("Menu Principal");
        this.connection = connection;
        this.token = token;

        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Bem-vindo ao Voteflix!");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        JButton userInfoButton = new JButton("Minhas Informações");
        JButton moviesButton = new JButton("Filmes (em breve)");
        JButton logoutButton = new JButton("Logout");
        statusLabel = new JLabel(" ");

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; add(titleLabel, gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2; add(userInfoButton, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; add(moviesButton, gbc);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; add(logoutButton, gbc);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; add(statusLabel, gbc);

        userInfoButton.addActionListener(e -> {
            new UserInfoScreen(connection, token);
            dispose();
        });

        moviesButton.addActionListener(e ->
                JOptionPane.showMessageDialog(this, "Funcionalidade em desenvolvimento!")
        );

        logoutButton.addActionListener(e -> logout());

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(350, 300);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Deseja realmente sair?",
                "Confirmar logout",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        String json = String.format("{\"operacao\":\"LOGOUT\",\"token\":\"%s\"}", token);

        try {
            connection.sendMessage(json);
            String response = connection.readResponse();

            if (response == null) {
                statusLabel.setText("Sem resposta do servidor.");
                return;
            }

            if (response.contains("\"status\":\"200\"")) {
                JOptionPane.showMessageDialog(this, "Logout realizado com sucesso!");
            } else if (response.contains("\"status\":\"401\"")) {
                JOptionPane.showMessageDialog(this, "Token invalido ou sessão expirada.");
            } else {
                JOptionPane.showMessageDialog(this, "Erro ao fazer logout: " + response);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(
            this,
            "Conexão com o servidor foi encerrada.",
            "Desconectado",
            JOptionPane.ERROR_MESSAGE
        );
        dispose();
        new ConnectionScreen();
        } finally {
            try {
                connection.close();
            } catch (IOException ex) {
                System.err.println("Erro ao fechar conexão: " + ex.getMessage());
            }
            dispose();
            new ConnectionScreen();
        }
    }
}
