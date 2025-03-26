package org.GUI.match;

import org.GUI.util.Gallery;
import org.GUI.util.GameFonts;
import org.controller.MatchController;
import org.model.match.Loadout;
import org.tiles.TileSheet;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;

public class SouthPanel extends JPanel
{
    private static final double SCALAR = 0.55;
    private static final int CARD_WIDTH = (int) (TileSheet.CARD_WIDTH * SCALAR);
    private static final int CARD_HEIGHT =(int) (TileSheet.CARD_HEIGHT * SCALAR);
    private static final int HORIZONTAL_BOARDER_DRAW_PILES = 100;
    private static final int VERTICAL_BOARDER_DRAW_PILES = 0;
    private static final int DRAW_PANEL_WIDTH = 400;
    private static final int DRAW_PANEL_HEIGHT = 250;

    private final CardsPanel cardsPanel;
    private final Gallery gallery = Gallery.galleryInstance();
    private final JLabel drawPileNumber = new JLabel();
    private final JLabel discardPileNumber = new JLabel();
    private final BufferedImage cardBack = Gallery.loadPicture("/cards/CardBack.png");
    private final MatchController controller;

    public SouthPanel(MatchPanel matchPanel, MatchController controller)
    {
        this.controller = controller;
        this.setLayout(new BorderLayout());
        this.setOpaque(false);
        this.cardsPanel = new CardsPanel(matchPanel);

        setupPiles();

        JPanel right = new JPanel();
        right.setBackground(Color.WHITE);
        this.add(cardsPanel, BorderLayout.CENTER);
        this.add(configPile("Deck", drawPileNumber), BorderLayout.EAST);
        this.add(configPile("Ablagestapel", discardPileNumber), BorderLayout.WEST);
        updatePiles();
    }

    private JPanel configPile(String text, JLabel label)
    {
        JPanel pile = pilePanel(text);
        JPanel innerPanel = new JPanel();
        innerPanel.setOpaque(false);
        JPanel drawPile = new JPanel(){
            @Override
            public void paintComponent(Graphics g)
            {
                g.drawImage(cardBack,0, 0,
                        gallery.scaleWidth(CARD_WIDTH),
                        gallery.scaleHeight(CARD_HEIGHT),
                        null);
            }
        };
        drawPile.setPreferredSize(new Dimension(
                gallery.scaleWidth(CARD_WIDTH),
                gallery.scaleHeight(CARD_HEIGHT)
        ));

        drawPile.setBorder(new EmptyBorder(
                gallery.scaleHeight(VERTICAL_BOARDER_DRAW_PILES),
                gallery.scaleWidth(HORIZONTAL_BOARDER_DRAW_PILES),
                gallery.scaleHeight(VERTICAL_BOARDER_DRAW_PILES),
                gallery.scaleWidth(HORIZONTAL_BOARDER_DRAW_PILES)
        ));
        drawPile.setBackground(Color.GRAY);
        drawPile.add(label);
        innerPanel.add(drawPile);
        pile.add(innerPanel, BorderLayout.CENTER);
        return pile;
    }

    private JPanel pilePanel(String text)
    {
        JPanel pile = new JPanel();
        pile.setLayout(new BorderLayout());
        pile.setOpaque(false);
        pile.setPreferredSize(new Dimension(
                gallery.scaleWidth(DRAW_PANEL_WIDTH),
                gallery.scaleHeight(DRAW_PANEL_HEIGHT)
        ));
        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        JLabel textLabel = new JLabel(text);
        textLabel.setFont(gallery.getFont(GameFonts.SCOREBOARD_HEADER_FONT));
        textLabel.setForeground(Color.BLACK);
        textLabel.setHorizontalAlignment(JLabel.CENTER);
        textPanel.add(textLabel);
        pile.add(textPanel, BorderLayout.NORTH);
        return pile;
    }

    private void setupPiles()
    {
        int border = gallery.scaleWidth(5);
        drawPileNumber.setBorder(new EmptyBorder(border,border,border,border));
        discardPileNumber.setBorder(new EmptyBorder(border,border,border,border));
        drawPileNumber.setForeground(Color.WHITE);
        discardPileNumber.setForeground(Color.WHITE);
        drawPileNumber.setFont(gallery.getFont(GameFonts.MANUAL_FONT));
        discardPileNumber.setFont(gallery.getFont(GameFonts.MANUAL_FONT));
    }

    private void updatePiles()
    {
        Loadout loadout = controller.getCurrentPlayer().getLoadout();
        int drawPileSize = loadout.getDrawPile().size();
        int discardPileSize = loadout.getDiscardPile().size();

        drawPileNumber.setText(""+drawPileSize);
        discardPileNumber.setText(""+discardPileSize);
        this.revalidate();
        this.repaint();
    }

    public void updateSouthPanel()
    {
        this.cardsPanel.updateCards();
        updatePiles();
    }
}


