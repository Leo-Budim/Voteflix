package screens;

import javax.swing.*;

import client.ClientConnection;

import java.awt.*;

public class ConnectionScreen extends JFrame {
    private JTextField ipField;
    private JTextField portField;
    private JButton connectButton;
    private JLabel statusLabel;
    private ClientConnection connection;

    public ConnectionScreen() {
        super("Conectar ao Servidor");
        connection = new ClientConnection();

        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel ipLabel = new JLabel("IP do Servidor:");
        ipField = new JTextField("127.0.0.1", 15);
        JLabel portLabel = new JLabel("Porta:");
        portField = new JTextField("8080", 5);
        connectButton = new JButton("Conectar");
        statusLabel = new JLabel(" ");

        gbc.gridx = 0; gbc.gridy = 0; add(ipLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 0; add(ipField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; add(portLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 1; add(portField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; add(connectButton, gbc);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; add(statusLabel, gbc);

        connectButton.addActionListener(e -> tryConnect());

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(300, 180);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void tryConnect() {
        String ip = ipField.getText().trim();
        int port;

        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException ex) {
            statusLabel.setText("Porta invalida!");
            return;
        }

        boolean success = connection.connect(ip, port);

        if (success) {
            statusLabel.setText("Conectado!");
            System.out.println("Conexão bem-sucedida ao servidor " + ip + ":" + port);
            SwingUtilities.invokeLater(() -> {
                new LoginScreen(connection);
                dispose();
            });
        } else {
            statusLabel.setText("Falha na conexão. Verifique o servidor.");
        }
    }
}
