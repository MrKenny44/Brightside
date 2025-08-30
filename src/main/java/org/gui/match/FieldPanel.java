package org.gui.match;

import org.controller.MatchController;
import org.gui.assets.Gallery;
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

	private final transient MatchController matchController;
	private final transient Gallery gallery = Gallery.galleryInstance();
	private transient BufferedImage markerImage;
	private boolean showsShipOfCurrentPlayer = false;
	private final MatchPanel matchPanel;


	public FieldPanel(MatchPanel matchPanel, MatchController matchController,
					  int lane, int progress, BoardPanel board)
	{
		this.matchPanel = matchPanel;
		this.matchController = matchController;
		this.lane = lane;
		this.progress = progress;
		this.boardPanel = board;

		this.markerImage = gallery.markerAtlas.getFirst();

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
				var target = new Coordinate(lane, progress);
				matchController.chooseTargetAndExecuteMoveIfReady(target);
				matchPanel.updateAll();
			}

			@Override
			public void mouseEntered(MouseEvent e)
			{
				markerImage = gallery.markerAtlas.get(1);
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
		Coordinate coordinate = new Coordinate(lane, progress);
		this.imgEntity = getEntityImg(matchController.board().get(coordinate));

		List<Coordinate> possibleTargets = matchController.possibleTargets();

		if(possibleTargets.isEmpty())
		{
			possibleTargets = matchController.hoveredPossibleTargets();
		}

		if(possibleTargets.contains(coordinate))
		{
			markerImage = gallery.markerAtlas.get(2);
			this.setCursor(new Cursor(Cursor.HAND_CURSOR));
		}
		else
		{
			markerImage = gallery.markerAtlas.getFirst();
			this.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
		}
	}

	private BufferedImage getEntityImg(Entity entity)
	{
		this.entity = entity;
		switch (entity)
		{
			case Ship(int playerID) ->
			{
				int playerIndex = matchController
					.findPlayerIndex((matchController.activePlayerByID(playerID)));
				showsShipOfCurrentPlayer = ( playerIndex == matchController
					.findPlayerIndex(matchController.currentPlayer()));

				return gallery.shipAtlas.get(playerIndex);
			}
			case Rock _ ->
			{
				return gallery.rockAtlas.get(boardPanel.currentRockTile);
			}
			case Mine _ ->
			{
				return gallery.mineAtlas.getFirst();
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

		g.drawImage(gallery.waveAtlas.get(boardPanel.currentWaveTile),
				0,0,boardPanel.tileSize, boardPanel.tileSize, null);

		g.drawImage(markerImage,0,0,boardPanel.tileSize, boardPanel.tileSize, null);

		if (this.entity instanceof Ship)
		{
			if(showsShipOfCurrentPlayer)
			{
				g.drawImage(
						gallery.shipHighlight,
						0,0,
						boardPanel.tileSize,
						boardPanel.tileSize,
						null);
			}
		}
		else if(this.entity instanceof Rock)
		{
			this.imgEntity = gallery.rockAtlas.get(boardPanel.currentRockTile);
		}

		g.drawImage(this.imgEntity, 0,0,boardPanel.tileSize, boardPanel.tileSize, null);
	}
}
