package org.gui.menu;

import org.controller.MatchController;
import org.gui.assets.Gallery;
import org.gui.assets.GameFonts;
import org.gui.assets.Layout;
import org.gui.windowing.WindowManager;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.player.HumanPlayer;
import org.online.HostMatch;
import org.online.Lobby;
import org.online.rawnetwork.FaultyConnection;
import org.saveload.AutoSave;

import javax.swing.*;
import java.awt.Dimension;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.BorderLayout;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import static org.gui.assets.GameFonts.MENU_FONT;

public class MenuLobby extends JPanel
{
	transient WindowManager windowManager;

	private static final int MAX_LANE_SIZE = Setup.MAXIMUM_BOARD_LANE;

	private JPanel settingsContainer;
	private final transient Gallery gallery = Gallery.galleryInstance();
	private static final int UPDATE_FPS = 30;
	private static final int UPDATE_INTERVAL_MS = 1_000 / UPDATE_FPS;

	private final List<JPanel> activePlayerPanels = new ArrayList<>();
	private final Dimension containerDimension
		= new Dimension(gallery.scaleWidth(1200), gallery.scaleHeight(1000));
	private transient Lobby lobby;
	private final Timer updateTimer = new Timer(UPDATE_INTERVAL_MS,
		_ -> updateActivePlayerPanels());
	private JPanel inputPanel;

	public MenuLobby(WindowManager windowManager, Setup unfinishedSetup, int totalHumanPlayerCount)
	{
		this.windowManager = windowManager;
		this.setOpaque(false);

		try
		{
			lobby = new Lobby(totalHumanPlayerCount - 1, unfinishedSetup);
			System.out.println(lobby.port());
			updateTimer.start();
		}
		catch(FaultyConnection _)
		{
			JOptionPane.showMessageDialog(
				this,
				"Es können keine Verbindungen aufgebaut werden.",
				"fehler",
				JOptionPane.WARNING_MESSAGE);
		}


		this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

		Layout.addEmptyCellsVertical(this, 1);
		//Menü-Panel Platzierung
		Layout.packagePanelHorizontally(this, settingsContent(),
			2, 2);
		Layout.addEmptyCellsVertical(this, 1);

	}

	void setUpSettingsContainer()
	{
		settingsContainer = new JPanel();
		settingsContainer.setLayout(new BorderLayout(20,20));
		settingsContainer.setBackground(Gallery.TRANSPARENT_GREY);
		settingsContainer.setPreferredSize(containerDimension);
		settingsContainer.setMaximumSize(containerDimension);
	}

	JPanel settingsContent()
	{
	  	JPanel boardSettingsPanel;
	  	JPanel cpuScrollerContentPanel;
		JPanel containerForAlignment = new JPanel(new FlowLayout(FlowLayout.CENTER));
		containerForAlignment.setOpaque(false);

		// Haupt Container
		setUpSettingsContainer();

		// North East South West
		setUpNorthEastSouthWest();

		// Center: Player-Lobby
		boardSettingsPanel = new JPanel();
		boardSettingsPanel.setOpaque(false);
		boardSettingsPanel.setLayout(new FlowLayout(FlowLayout.LEFT));

		// Spieler Container mit Scrollbar
		cpuScrollerContentPanel = new JPanel();
		cpuScrollerContentPanel.setLayout(new GridLayout(MAX_LANE_SIZE,1));

		boardSettingsPanel.add(configureConnectedPlayersPanel());

		settingsContainer.add(boardSettingsPanel, BorderLayout.CENTER);
		containerForAlignment.add(settingsContainer);
		return containerForAlignment;
	}

	void setUpNorthEastSouthWest()
	{
		// North: Titel
		JPanel title = configureTitle();
		settingsContainer.add(title, BorderLayout.NORTH);

		Component leftRightBorder = Box.createRigidArea(
			new Dimension(gallery.scaleWidth(20), 0));

		Component rightLeftBorder = Box.createRigidArea(
			new Dimension(gallery.scaleWidth(20), 0));

		// West, East: Spacing
		settingsContainer.add(leftRightBorder, BorderLayout.EAST);
		settingsContainer.add(rightLeftBorder, BorderLayout.WEST);

		// South: Zurück + Starten Button
		JPanel buttonPanel = configureButtons();
		settingsContainer.add(buttonPanel, BorderLayout.SOUTH);
	}

	JPanel configureTitle()
	{
		JPanel title = new JPanel();
		title.setLayout(new FlowLayout(FlowLayout.CENTER));
		title.setOpaque(true);
		JLabel titleLabel = new JLabel("Server-Lobby für Spieler (Port: %s)"
			.formatted(lobby.port()));
		titleLabel.setFont(gallery.getFont(GameFonts.MENU_FONT));
		title.add(titleLabel);
		return title;
	}

	private JPanel configureButtons()
	{
		JPanel buttonPanel = new JPanel();
		buttonPanel.setLayout(new GridLayout(3, 1));
		buttonPanel.setOpaque(false);

		JButton localButton = Layout.configureButton("Spiel starten",
			_ -> startMatch(),
			gallery.scaleWidth(400), gallery.scaleHeight(55),
			gallery.getFont(MENU_FONT));
		buttonPanel.add(localButton);

		Layout.addEmptyCellsVertical(buttonPanel, 1);

		JButton backButton = Layout.configureButton("Abbrechen",
			_ -> cancelLobby(),
			gallery.scaleWidth(400), gallery.scaleHeight(55),
			gallery.getFont(MENU_FONT));
		buttonPanel.add(backButton);

		return buttonPanel;
	}

	private JPanel configureConnectedPlayersPanel()
	{
		inputPanel = new JPanel();
		inputPanel.setPreferredSize(containerDimension);
		inputPanel.setLayout(new FlowLayout(FlowLayout.CENTER,10,10));
		inputPanel.setOpaque(true);

		return inputPanel;
	}

	private void updateActivePlayerPanels()
	{

		lobby.refreshRemote();

		var players = lobby.allPlayers();

		activePlayerPanels.clear();
		for(var player : players)
		{
			String name = player.name();

			activePlayerPanels.add(playerPanel(name));
		}

		inputPanel.removeAll();
		for(var playerPanel : activePlayerPanels)
		{
			inputPanel.add(playerPanel);
		}

		inputPanel.revalidate();
	}

	private JPanel playerPanel(String playerName)
	{
		JPanel readyPlayerPanel = new JPanel();
		readyPlayerPanel.setPreferredSize(new Dimension(gallery.scaleWidth(150),
			gallery.scaleHeight(100)));
		readyPlayerPanel.setOpaque(true);
		readyPlayerPanel.setLayout(new BoxLayout(readyPlayerPanel, BoxLayout.Y_AXIS));

		JLabel playerNameLabel = new JLabel(playerName);
		playerNameLabel.setFont(gallery.getFont(MENU_FONT));
		playerNameLabel.setForeground(Color.BLACK);
		readyPlayerPanel.add(playerNameLabel);
		readyPlayerPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK));
		return readyPlayerPanel;
	}

	private void startMatch()
	{
		if(lobby.numberOfConnectedClients() < 1)
		{
			JOptionPane.showMessageDialog(
				this,
				"Es sind noch keine anderen Spieler verbunden.",
				"Fehler",
				JOptionPane.WARNING_MESSAGE);
			return;
		}
		else if(!lobby.allPlayersAreConnected())
		{
			int choice = JOptionPane.showConfirmDialog(
				this,
				"Es sind noch nicht alle Spieler verbunden. "
					+ "\nMöchtest du trotzdem fortfahren?",
				"Spieler fehlen",
				JOptionPane.YES_NO_OPTION,
				JOptionPane.QUESTION_MESSAGE
			);
			if(choice != JOptionPane.OK_OPTION)
			{
				return;
			}
		}
		updateTimer.stop();
		var hostMatch = lobby.finishedMatch();
		try
		{
			lobby.close();
		}
		catch(FaultyConnection _)
		{
		}

		windowManager.startNewMatch(new MatchController(hostMatch, new AutoSave()));
	}

	private void cancelLobby()
	{
		updateTimer.stop();
		try
		{
			lobby.close();
		}
		catch(FaultyConnection _)
		{
		}

		windowManager.showMenu(MenuType.MAIN);
	}
}
