package org.gui.scoreboard;

import org.controller.MatchController;
import org.gui.assets.Gallery;
import org.gui.assets.GameFonts;
import org.gui.match.Update;

import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class Scoreboard extends JPanel implements Update
{
	int border = 15;
	JTable scoreboardTable;
	transient MatchController controller;
	Gallery gallery;
	String[] columnNames = {"Platz", "Spieler"};
	String[][] values;

	public Scoreboard(MatchController controller)
	{
		this.controller = controller;
		this.gallery = Gallery.galleryInstance();
		this.setLayout(new BorderLayout());
		updateScoreboard();
	}

	private void fillScoreboard()
	{
		List<Integer> winners = controller.winners();
		values = new String[winners.size()][columnNames.length];
		int rank = 1;

		DefaultTableModel model = new DefaultTableModel(columnNames, 0)
		{
			@Override
			public boolean isCellEditable(int row, int column)
			{
				return false;
			}

			@Override
			public Class<?> getColumnClass(int columnIndex)
			{
				if (columnIndex == 1)
				{
					return ImageIcon.class;
				}

				return String.class;
			}
		};

		for (int i : winners)
		{
			int index
					= controller.findPlayerIndex(controller.activePlayerByID(i));
			ImageIcon playerIcon = new ImageIcon(gallery.shipAtlas.get(index));
			model.addRow(new Object[]{String.valueOf(rank), playerIcon});
			rank ++;
		}
		// add last place to scoreboard
		if(controller.isGameOver())
		{
			int index
					= controller.findPlayerIndex(controller.allActivePlayerIDs().getFirst());
			ImageIcon playerIcon = new ImageIcon(gallery.shipAtlas.get(index));
			model.addRow(new Object[]{String.valueOf(rank), playerIcon});
		}
		this.scoreboardTable = new JTable(model);
	}

	@Override
	public void updateNavigationPanel()
	{
		// No children to update
	}

	@Override
	public void updateBoard()
	{
		// No children to update
	}

	@Override
	public void updateSouthPanel()
	{
		// No children to update
	}

	@Override
	public void updateScoreboard()
	{
		if(controller.winners().isEmpty())
		{
			this.setVisible(false);
		}
		else
		{
			this.setVisible(true);
			this.setOpaque(false);
			this.removeAll();
			this.fillScoreboard();
			this.setBorder(BorderFactory.createEmptyBorder(border, border, border, border));

			DefaultTableCellRenderer defaultTableCellRenderer = new DefaultTableCellRenderer();
			defaultTableCellRenderer.setHorizontalAlignment(SwingConstants.CENTER);
			scoreboardTable.getColumnModel().getColumn(0).setCellRenderer(defaultTableCellRenderer);
			scoreboardTable.setFont(gallery.getFont(GameFonts.SCOREBOARD_FONT));
			scoreboardTable
				.getTableHeader()
				.setFont(gallery.getFont(GameFonts.SCOREBOARD_HEADER_FONT));

			// Higher lines for images
			this.scoreboardTable.setRowHeight(50);
			scoreboardTable.setOpaque(false);
			scoreboardTable.setBackground(new Color(255, 255, 255, 100));

			JScrollPane jsp = new JScrollPane(scoreboardTable);
			jsp.setOpaque(false);
			jsp.getViewport().setOpaque(false);
			jsp.getViewport().setBackground(new Color(255, 255, 255, 100));
			this.add(jsp, BorderLayout.CENTER);
		}

		revalidate();
		repaint();
	}
}