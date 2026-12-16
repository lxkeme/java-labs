package scotlandyard;

import scotlandyard.ui.MainFrame;

import javax.swing.SwingUtilities;

/** Точка входа: открывает окно игры. */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
