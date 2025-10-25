package UI;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        System.out.println("客户端启动...");
        SwingUtilities.invokeLater(() -> {
            new ChatLoginFrame().setVisible(true);
        });
    }
}
