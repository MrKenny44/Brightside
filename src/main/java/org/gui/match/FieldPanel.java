package org.gui.match;

import org.controller.MatchProxy;
import org.model.board.Coordinate;
import org.model.entities.Entity;
import org.model.entities.Mine;
import org.model.entities.Rock;
import org.model.entities.Ship;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.List;

public class FieldPanel extends JPanel
{

	private transient BufferedImage imgEntity = null;
	private transient Entity entity = null;

	private final BoardPanel boardPanel;

	private final int lane;
	private final int progress;

	private transient BufferedImage markerImage;
	private boolean showsShipOfCurrentPlayer = false;
	private final MatchPanel matchPanel;


	public FieldPanel(MatchPanel matchPanel, int lane, int progress, BoardPanel board)
	{
		this.matchPanel = matchPanel;
		this.lane = lane;
		this.progress = progress;
		this.boardPanel = board;

		this.markerImage = matchPanel.gallery.markerAtlas.getFirst();

		updateField();
		this.setPreferredSize(new Dimension(board.tileSize, board.tileSize));
		this.setMinimumSize(new Dimension(board.tileSize, board.tileSize));
		this.setMaximumSize(new Dimension(board.tileSize, board.tileSize));
		this.setOpaque(false);
		this.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mousePressed(MouseEvent e)
			{
				super.mousePressed(e);
				matchPanel.setTarget(new Coordinate(lane, progress));
                matchPanel.executeMoveIfReady();
			}

			@Override
			public void mouseEntered(MouseEvent e)
			{
				markerImage = matchPanel.gallery.markerAtlas.get(1);
				repaint();
			}

			@Override
			public void mouseExited(MouseEvent e)
			{
				updateField();
				repaint();
			}
		});
	}


	public void updateField()
	{

		Coordinate c = new Coordinate(lane, progress);
		this.imgEntity = getEntityImg(matchPanel.board().get(c));

		List<Coordinate> possibleTargets = matchPanel.possibleTargets();
		List<Coordinate> hoverTargets = matchPanel.hoverTargets();

		if ((possibleTargets != null && possibleTargets.contains(c))
				|| (hoverTargets != null && hoverTargets.contains(c)))
		{
			markerImage = matchPanel.gallery.markerAtlas.get(2);
			this.setCursor(new Cursor(Cursor.HAND_CURSOR));
		}
		else
		{
			markerImage = matchPanel.gallery.markerAtlas.getFirst();
			this.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
		}
	}

	private BufferedImage getEntityImg(Entity entity)
	{
		MatchProxy controller = matchPanel.controller();
		this.entity = entity;
		switch (entity)
		{
			case Ship ship ->
			{
				int playerIndex
						= controller.findPlayerIndex((controller.findPlayerByID(ship.playerID())));
				showsShipOfCurrentPlayer
						= ( playerIndex == controller.findPlayerIndex(controller.currentPlayer()) );
				return matchPanel.gallery.shipAtlas.get(playerIndex);
			}
			case Rock _ ->
			{
				return matchPanel.gallery.rockAtlas.get(boardPanel.currentRockTile);
			}
			case Mine _ ->
			{
				return matchPanel.gallery.mineAtlas.getFirst();
			}
			case null, default ->
			{
				return null;
			}
		}
	}

	@Override
	public void paintComponent(Graphics g)
	{
		super.paintComponent(g);

		g.drawImage(matchPanel.gallery.waveAtlas.get(boardPanel.currentWaveTile),
				0,0,boardPanel.tileSize, boardPanel.tileSize, null);

		g.drawImage(markerImage,0,0,boardPanel.tileSize, boardPanel.tileSize, null);

		if (this.entity instanceof Ship)
		{
			if(showsShipOfCurrentPlayer)
			{
				g.drawImage(
						matchPanel.gallery.shipHighlight,
						0,0,
						boardPanel.tileSize,
						boardPanel.tileSize,
						null);
			}
		}
		else if(this.entity instanceof Rock)
		{
			this.imgEntity = matchPanel.gallery.rockAtlas.get(boardPanel.currentRockTile);
		}

		g.drawImage(this.imgEntity, 0,0,boardPanel.tileSize, boardPanel.tileSize, null);
	}
}
