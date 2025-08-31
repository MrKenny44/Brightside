package org.gui.match;

import org.controller.MatchController;
import org.gui.assets.Gallery;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

public class BoardPanel extends JPanel implements Update
{
	int currentWaveTile;
	int currentRockTile;

	private static final int ANIMATION_DELAY_MS = 500;

	private int currentLoop = 0;
	private final int boardWidth;
	private final int boardHeight;
	private final Update updateMediator;
	private final transient MatchController matchController;
	private final transient Gallery gallery = Gallery.galleryInstance();
	final int tileSize = gallery.scaleWidth(64);
	private final List<Update> children = new ArrayList<>();

	public BoardPanel(
		Update updateMediator,
		MatchController matchController,
		int boardWidth,
		int boardHeight)
	{
		this.updateMediator = updateMediator;
		this.matchController = matchController;
		this.boardWidth = boardWidth;
		this.boardHeight = boardHeight;

		this.setLayout(new GridLayout(boardHeight, boardWidth));
		this.setOpaque(false);
		this.setPreferredSize(new Dimension(boardWidth* tileSize, boardHeight* tileSize));
		this.setBounds(0, 0, boardWidth* tileSize, boardHeight* tileSize);


		initFields();

		currentWaveTile = 0;
		currentRockTile = 0;

		var tileChangeTimer = new Timer(ANIMATION_DELAY_MS, _ -> animateFrame());
		tileChangeTimer.start();
	}

	private void updateTile()
	{
		if (currentLoop >= 0)
		{
			currentWaveTile = (currentWaveTile + 1) % (Gallery.WAVES_COUNT);
			currentRockTile = (currentRockTile + 1) % (Gallery.ROCK_COUNT);
			currentLoop = 0;
		}
		currentLoop ++;
		revalidate();
		repaint();
	}

	private void initFields()
	{
		for(int lane = 1; lane <= boardHeight; lane++)
		{
			for(int progress = 1; progress <= boardWidth; progress++)
			{
				FieldPanel field = new FieldPanel(updateMediator,
					matchController, lane,progress,this);
				this.add(field);
				children.add(field);
			}
		}
	}

	public void animateFrame()
	{
		updateTile();
	}

	@Override
	public void updateNavigationPanel()
	{
		Update.updateNavigationPanelForAll(children);
	}

	@Override
	public void updateBoard()
	{
		Update.updateBoardPanelForAll(children);
	}

	@Override
	public void updateSouthPanel()
	{
		Update.updateSouthPanelForAll(children);
	}

	@Override
	public void updateScoreboard()
	{
		Update.updateScoreboardForAll(children);
	}
}
