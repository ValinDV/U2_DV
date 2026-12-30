package view;

import javax.swing.*;

public final class Window extends JFrame {

    private final Panel panel;

    public Window(int width, int height) {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setTitle("KPGR1 uloha2");

        panel = new Panel(width, height);
        add(panel);
        pack();

        panel.setFocusable(true);
        setVisible(true);
        panel.requestFocusInWindow();
    }

    public Panel getPanel() {
        return panel;
    }
}
