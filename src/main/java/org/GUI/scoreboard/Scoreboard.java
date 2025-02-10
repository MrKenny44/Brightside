package org.GUI.scoreboard;

import org.GUI.Gallery;
import org.controller.MatchController;

import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.*;
import javax.swing.JTable;
import java.awt.*;
import java.util.List;

public class Scoreboard extends JPanel
{
    int border = 15;
    JTable scoreboard;
    MatchController controller;
    Gallery gallery;
    String[] columnNames = {"Platz", "Spieler"};
    String[][] values;

    public Scoreboard(MatchController controller, Gallery gallery)
    {
        this.controller = controller;
        this.gallery = gallery;
        this.setLayout(new BorderLayout());
        update();
    }

    private void fillScoreboard()
    {
        List<Integer> winners = controller.getWinners();
        values = new String[winners.size()][columnNames.length];
        int rank = 1;

        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 1) {
                    return ImageIcon.class;
                }
                return String.class;
            }
        };

        for(int i: winners)
        {
            ImageIcon playerIcon = new ImageIcon(gallery.shipAtlas.get(i));
            model.addRow(new Object[]{String.valueOf(rank), playerIcon});
        }

        this.scoreboard = new JTable(model);
        DefaultTableCellRenderer dtcr = new DefaultTableCellRenderer();
        dtcr.setHorizontalAlignment(JLabel.CENTER);
        scoreboard.getColumnModel().getColumn(0).setCellRenderer(dtcr);
        scoreboard.setFont(Gallery.scoreboardFont);
        scoreboard.getTableHeader().setFont(Gallery.scoreboardHeaderFont);
    }

    public void update()
    {
        this.removeAll();
        this.fillScoreboard();
        this.setBorder(BorderFactory.createEmptyBorder(border,border,border,border));

        // Höhere Zeilen für Bilder
        this.scoreboard.setRowHeight(50);
        // Bilder in der Tabelle anzeigen
        scoreboard.getColumnModel().getColumn(1).setCellRenderer(new ImageRenderer());

        JScrollPane jsp = new JScrollPane(scoreboard);
        this.add(jsp, BorderLayout.CENTER);
        this.revalidate();
        this.repaint();
    }

    static class ImageRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            if (value instanceof ImageIcon) {
                JLabel label = new JLabel((ImageIcon) value);
                label.setHorizontalAlignment(JLabel.CENTER);
                return label;
            }
            return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        }
    }
}
