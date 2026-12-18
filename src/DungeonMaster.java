import javax.swing.*;
import java.awt.*;

/**
 * Launcher for Dungeon Master: Emberfall.
 * Opens a single window that holds the hand-drawn Swing game surface.
 */
public class DungeonMaster {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GamePanel panel = new GamePanel();
            JFrame frame = new JFrame("Dungeon Master: Emberfall");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(panel);
            frame.pack();
            frame.setMinimumSize(new Dimension(1024, 640));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            panel.start();
        });
    }
}
