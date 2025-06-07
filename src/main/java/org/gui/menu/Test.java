package org.gui.menu;


import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Test extends JPanel implements ActionListener {

    private final String text = "Hello World   "; // Extra Leerzeichen für Lücke
    private int xOffset = 0;
    private int textWidth;
    private final Timer timer;
    private final Font font = new Font("SansSerif", Font.PLAIN, 40); // größere Schrift

    public Test() {
        setPreferredSize(new Dimension(1000, 80)); // <- Deine gewünschte Breite
        setFont(font);
        setForeground(Color.BLACK);
        setBackground(Color.WHITE);

        timer = new Timer(20, this); // schnell = flüssiger
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setFont(font);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        FontMetrics fm = g2.getFontMetrics();
        textWidth = fm.stringWidth(text);
        int y = (getHeight() + fm.getAscent()) / 2 - 2;

        int panelWidth = getWidth();

        // Erstes Vorkommen (Originaltext)
        g2.drawString(text, xOffset, y);

        // Zweites Vorkommen (läuft hinterher)
        //g2.drawString(text, xOffset - textWidth, y);

        // Optional drittes, falls Lücke bei sehr großer Breite
        if (textWidth < panelWidth) {
            g2.drawString(text, xOffset + textWidth, y);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        xOffset += 2; // Geschwindigkeit

        // Reset sobald der Text komplett rechts draußen ist
        if (xOffset >= textWidth) {
            xOffset = 0;
        }

        repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Marquee Effekt");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(new Test());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}





//*/
