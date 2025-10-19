package org.gui.match;

import org.controller.MatchController;
import org.gui.assets.Gallery;
import org.gui.assets.GameFonts;
import org.model.board.stats.BoardStatistics;
import org.model.board.stats.PlayerStatistics;
import org.model.player.Player;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Map;

import static org.gui.match.StatisticColumn.*;

public class StatisticsPanel extends JPanel
{
	private final MatchController controller;

	private final String[] columnNames = StatisticColumn.allTitles();

	private static final Gallery gallery = Gallery.galleryInstance();


	public StatisticsPanel(MatchController controller)
	{
		this.controller = controller;
		this.setLayout(new BorderLayout());
		this.setOpaque(false);
		this.setMaximumSize(new Dimension(gallery.scaleWidth(200), gallery.scaleHeight(200)));
		this.setBorder(null);

		DefaultTableModel model = new DefaultTableModel(statistics(), columnNames)
		{
			@Override
			public boolean isCellEditable(int row, int column)
			{
				return false;
			}
		};
		JTable table = new JTable(model);
		table.setOpaque(false);
		table.setFillsViewportHeight(true);
		table.setRowHeight(gallery.scaleHeight(50));
		table.setBorder(null);
		table.setShowGrid(false);

		DefaultTableCellRenderer center = new DefaultTableCellRenderer();
		center.setHorizontalAlignment(SwingConstants.CENTER);
		center.setBackground(Gallery.TRANSPARENT_GREY);

		for (int i = 0; i < table.getColumnCount(); i++)
		{
			table.getColumnModel().getColumn(i).setCellRenderer(center);
			table.getColumnModel().getColumn(i)
				.setPreferredWidth((gallery.scaleWidth(50)));
		}

		((DefaultTableCellRenderer)table.getDefaultRenderer(Object.class)).setOpaque(false);
		JTableHeader header = table.getTableHeader();
		header.setOpaque(false);

		JScrollPane scrollPane = new JScrollPane(table);
		scrollPane.setOpaque(false);
		scrollPane.getViewport().setOpaque(false);
		scrollPane.setBorder(null);
		scrollPane.setViewportBorder(null);

		JPanel eastPadding = new JPanel();
		eastPadding.setPreferredSize(new Dimension(gallery.scaleWidth(10), 0));
		eastPadding.setOpaque(false);

		JPanel westPadding = new JPanel();
		westPadding.setPreferredSize(new Dimension(gallery.scaleWidth(10), 0));
		westPadding.setOpaque(false);

		this.add(eastPadding, BorderLayout.EAST);
		this.add(westPadding, BorderLayout.WEST);
		this.add(winnerText(), BorderLayout.NORTH);
		this.add(scrollPane, BorderLayout.CENTER);
	}

	private JLabel winnerText()
	{
		JLabel winnerText = new JLabel("Game Over");
		winnerText.setHorizontalAlignment(SwingConstants.CENTER);
		winnerText.setVerticalAlignment(SwingConstants.CENTER);
		winnerText.setFont(gallery.getFont(GameFonts.GAME_OVER_FONT));
		winnerText.setForeground(Color.BLACK);
		return winnerText;
	}

	private Object[][] statistics()
	{
		int playerCount = controller.totalPlayerCount();
		int numberOfCols = columnNames.length;
		Object[][] stats = new Object[playerCount][numberOfCols];
		if(controller.boardStatistics().isPresent())
		{
			int i = 0;

			BoardStatistics boardStatistics = controller.boardStatistics().get();
			for(Player player : boardStatistics.players())
			{
				int id = player.getPlayerID();
				PlayerStatistics playerStats = boardStatistics.playerStats(id);
				Object[] stat = new Object[numberOfCols];
				stat[PLACE.ordinal()] = playerStats.place();
				stat[NAME.ordinal()] = boardStatistics.findPlayerName(id)
					+ " (ID " + id + ")";
				stat[TURNS.ordinal()] = playerStats.turnsPlayed();
				stat[TARGET.ordinal()] = playerStats.targetedByShips()
					+ playerStats.mineCollisions();
				stat[HITS.ordinal()] = playerStats.hitsOnShips()
					+ playerStats.damageMines();
				stat[ROCKS.ordinal()] = playerStats.destroyedRocks();
				stat[MINES.ordinal()] = playerStats.destroyedMines();
				stat[CARDS.ordinal()] = playerStats.cardsPlayed();
				stat[COLLISIONS.ordinal()] = playerStats.rockCollisions()
					+ playerStats.mineCollisions();
				stat[PATH_WALKED.ordinal()] = playerStats.pathWalked();
				stats[i] = stat;
				i++;
			}
			Arrays.sort(stats, Comparator.comparingInt(o -> (Integer) o[PLACE.ordinal()]));
		}
		return stats;
	}

}
