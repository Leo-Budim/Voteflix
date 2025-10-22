package client;

import screens.ConnectionScreen;

public class App {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(ConnectionScreen::new);
    }
}
