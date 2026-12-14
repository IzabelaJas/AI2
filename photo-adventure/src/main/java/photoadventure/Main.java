package photoadventure;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PhotoFrame().setVisible(true));
    }
}
