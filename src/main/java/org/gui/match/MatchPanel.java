package org.gui.match;

import org.controller.MatchController;
import org.gui.assets.Gallery;
import org.gui.scoreboard.Scoreboard;
import org.gui.windowing.WindowManager;

import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import java.awt.*;

/**
* Repräsentiert die Ansicht der Anwendung, in der eine laufende Partie dargestellt wird.
* Diese Klasse ist Teil des <strong>Composite Patterns</strong>: Wird die Methode
* {@link #updateAll()} aufgerufen, wird dieser Befehl an alle "Kinder", delegiert
* (die ihn wiederum an ihre "Kinder" weitergeben, usw.), sodass alle Komponenten den aktuellen
* Spielstand anzeigen.
*/
public class MatchPanel extends JPanel implements Update
{
	private static final Gallery gallery = Gallery.galleryInstance();
	private final transient MatchController controller;
	private final List<Update> children = new ArrayList<>();

	private static final int UPDATE_FPS = 30;
	private static final int UPDATE_INTERVAL_MS = 1_000 / UPDATE_FPS;

	private boolean showedConnectionWarning = false;

	public MatchPanel(MatchController matchController, WindowManager windowManager)
	{
		this.controller = matchController;

		var navPanel = new NavigationPanel(this, matchController, windowManager);
		var southPanel = new SouthPanel(this, matchController);
		var boardPanel = new BoardPanel(this, matchController);
		var centerPanel = new CenterPanel(matchController, boardPanel);
		var scoreboard = new Scoreboard(matchController);

		setLayout(new BorderLayout());

		add(navPanel, BorderLayout.NORTH);
		add(centerPanel, BorderLayout.CENTER);
		add(southPanel, BorderLayout.SOUTH);
		add(scoreboard, BorderLayout.EAST);

		children.add(navPanel);
		children.add(centerPanel);
		children.add(southPanel);
		children.add(scoreboard);

		updateAll();

		Timer updateTimer = new Timer(UPDATE_INTERVAL_MS, _ -> updateAll());
		updateTimer.start();
	}

	@Override
	protected void paintComponent(Graphics g)
	{
		super.paintComponent(g);
		g.drawImage(gallery.backgrounds.getFirst(), 0, 0, getWidth(), getHeight(), this);
	}

	@Override
	public void updateAll()
	{
		controller.refreshBots();
		controller.refreshRemote();

		if(controller.encounteredConnectionIssue() && !showedConnectionWarning)
		{
			JOptionPane.showMessageDialog(
				this,
				"Die Verbindung wurde unterbrochen.\n"
				+ "Du kannst den letzten Stand sehen, aber nicht mehr weiterspielen.",
				"Fehler",
				JOptionPane.WARNING_MESSAGE
			);
			showedConnectionWarning = true;
		}

		Update.updateAll(children);
	}
}
