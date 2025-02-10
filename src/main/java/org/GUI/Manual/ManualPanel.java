package org.GUI.Manual;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.image.BufferedImage;

public class ManualPanel extends JPanel
{
    private final static int border = 15;
    private final static Font manualFont = new Font(Font.DIALOG, Font.PLAIN, 20);

    public ManualPanel(String title, String text, BufferedImage... pics){
        this.setBorder(BorderFactory.createEmptyBorder(border,border,border,border));
        this.setBackground(Color.LIGHT_GRAY);
        this.setPreferredSize(new Dimension(1200, 500));

        JPanel innerPanel = new JPanel();
        innerPanel.setLayout(new BorderLayout());
        innerPanel.setBorder(new LineBorder(Color.DARK_GRAY, 5));

        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(manualFont);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(border,border,border,border));
        titlePanel.add(titleLabel);
        titlePanel.setFont(manualFont);
        innerPanel.add(titlePanel, BorderLayout.NORTH);


        JPanel picturePanel = new JPanel();
        picturePanel.setLayout(new GridLayout(1, 4));

        for(BufferedImage pic : pics)
        {
            pic = scaleImage(pic);
            JLabel picLabel = new JLabel();
            picLabel.setIcon(new ImageIcon(pic));
            picLabel.setBorder(BorderFactory.createEmptyBorder(border,border,border,border));
            picturePanel.add(picLabel);
        }
        picturePanel.revalidate();
        picturePanel.repaint();

        innerPanel.add(picturePanel, BorderLayout.CENTER);

        JTextArea textArea = new JTextArea();
        textArea.setText(text);
        textArea.setEditable(false);
        textArea.setFont(manualFont);
        innerPanel.add(textArea, BorderLayout.SOUTH);
        this.add(innerPanel);
    }

    private BufferedImage scaleImage (BufferedImage bufferedImage)
    {
        int scaleFactor = 3;
        int width = bufferedImage.getWidth();
        int height = bufferedImage.getHeight();

        if (width <= 32 && height <= 32)
        {

            BufferedImage resizedImage = new BufferedImage(width * scaleFactor, height * scaleFactor, bufferedImage.getType());
            Graphics2D g2d = resizedImage.createGraphics();

            // Hochwertige Skalierung aktivieren
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

            // Bild zeichnen und skalieren
            g2d.drawImage(bufferedImage, 0, 0, width * scaleFactor, height * scaleFactor, null);
            g2d.dispose();

            return resizedImage;
        }
        return bufferedImage;
    }
}
