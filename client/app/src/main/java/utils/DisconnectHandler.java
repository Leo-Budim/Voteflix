package utils;

import client.ClientConnection;
import screens.ConnectionScreen;

import javax.swing.*;
import java.io.IOException;

public class DisconnectHandler {

    public static void attach(ClientConnection connection, JFrame parentFrame) {
        Thread monitor = new Thread(() -> {
            while (true) {
                try {
                    // Se a conexão estiver fechada ou ocorrer erro ao ler, tratamos
                    if (!connection.isConnected()) {
                        showDisconnected(parentFrame, connection);
                        break;
                    }

                    // Tenta ler sem bloquear (pode ajustar dependendo do seu protocolo)
                    String response = connection.readResponse();
                    if (response == null) {
                        // Servidor fechou conexão
                        showDisconnected(parentFrame, connection);
                        break;
                    }

                    // Pequena pausa para não sobrecarregar CPU
                    Thread.sleep(1000);

                } catch (IOException | InterruptedException e) {
                    showDisconnected(parentFrame, connection);
                    break;
                }
            }
        });

        monitor.setDaemon(true); // Thread termina quando a aplicação fecha
        monitor.start();
    }

    private static void showDisconnected(JFrame parentFrame, ClientConnection connection) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(
                    parentFrame,
                    "Conexão com o servidor foi encerrada.",
                    "Desconectado",
                    JOptionPane.ERROR_MESSAGE
            );
            try {
                connection.close();
            } catch (IOException ex) {
                System.err.println("Erro ao fechar conexão: " + ex.getMessage());
            }
            parentFrame.dispose();
            new ConnectionScreen();
        });
    }
}
