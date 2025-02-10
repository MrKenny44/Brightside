package org.GUI.scoreboard;

import org.controller.MatchController;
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
    String[] columnNames = {"Spieler", "Platz"};
    String[][] values;

    public Scoreboard(MatchController controller)
    {
        this.controller = controller;
        this.setLayout(new BorderLayout());
        update();
    }

    private void fillScoreboard()
    {
        List<Integer> players = controller.getWinners();
        values = new String[players.size()][columnNames.length];
        int row  = 0;
        int rank = 1;
        for(int i: players)
        {
            values[row][0] = ""+i;
            values[row][1] = "" +rank;
            rank ++;
            row ++;
        }

        DefaultTableModel model = new DefaultTableModel(values, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Alle Zellen sind nicht editierbar
            }
        };

        this.scoreboard = new JTable(model);
        System.out.println(scoreboard.getColumnName(1));
    }

    public void update()
    {
        this.removeAll();
        this.fillScoreboard();
        this.setBorder(BorderFactory.createEmptyBorder(border,border,border,border));
        JScrollPane jsp = new JScrollPane(scoreboard);
        this.add(jsp, BorderLayout.CENTER);
        this.revalidate();
        this.repaint();
    }
}
