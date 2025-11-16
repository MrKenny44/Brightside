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
	public static final int SCOREBOARD_WIDTH = 300;
	public static final int SCOREBOARD_HEIGHT = 100;
	private static final int BORDER = 15;
	private static final String[] COLUMN_NAMES = {"Platz", "Spieler"};

	private JTable scoreboardTable;
	private final transient MatchController controller;
	private final transient Gallery gallery;

	public Scoreboard(MatchController controller)
	{
		this.controller = controller;
		this.gallery = Gallery.galleryInstance();
		this.setLayout(new BorderLayout());

		setPreferredSize(
			new Dimension(
				gallery.scaleWidth(SCOREBOARD_WIDTH),
				gallery.scaleHeight(SCOREBOARD_HEIGHT)));

		updateScoreboard();
	}

	private void fillScoreboard()
	{
		List<Integer> winners = controller.winners();

		int rank = 1;

		DefaultTableModel model = new DefaultTableModel(COLUMN_NAMES, 0)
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
					= controller.positionInStartingOrder(controller.activePlayerByID(i));
			ImageIcon playerIcon = new ImageIcon(gallery.shipAtlas.get(index));
			model.addRow(new Object[]{String.valueOf(rank), playerIcon});
			rank ++;
		}
		// add last place to scoreboard
		if(controller.isMatchOver())
		{
			int index
				= controller.positionInStartingOrder(controller.allActivePlayerIDs().getFirst());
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
			this.setBorder(BorderFactory.createEmptyBorder(BORDER, BORDER, BORDER, BORDER));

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