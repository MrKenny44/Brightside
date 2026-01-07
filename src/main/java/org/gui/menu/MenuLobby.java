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

	private final int hostPlayerID;
	private static final int MAX_LANE_SIZE = Setup.MAXIMUM_BOARD_LANE;

	private JPanel settingsContainer;
	private final transient Gallery gallery = Gallery.galleryInstance();
	private static final int UPDATE_FPS = 30;
	private static final int UPDATE_INTERVAL_MS = 1_000 / UPDATE_FPS;

	private final List<JPanel> activePlayerPanels = new ArrayList<>();
	private final Dimension containerDimension
		= new Dimension(gallery.scaleWidth(1200), gallery.scaleHeight(1000));
	private final Component leftRightBorder
		= Box.createRigidArea(new Dimension(gallery.scaleWidth(20), 0));
	private transient Lobby lobby;
	private int currentlyActivePlayers = 0;
	private final transient Setup unfinishedSetup;
	private final Timer updateTimer = new Timer(UPDATE_INTERVAL_MS,
		_ -> updateActivePlayerPanels());
	private JPanel inputPanel;

	public MenuLobby(WindowManager windowManager, Setup unfinishedSetup, int totalPlayerCount)
	{
		this.windowManager = windowManager;
		this.setOpaque(false);
		this.unfinishedSetup = unfinishedSetup;

		hostPlayerID = unfinishedSetup.nextPlayerID();
		var host = new HumanPlayer(hostPlayerID, "Host");

		try
		{
			lobby = new Lobby(totalPlayerCount - 1, hostPlayerID + 1)
				.putHostWithoutConnection(host);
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

		// Center: Spieleinstellungen
		boardSettingsPanel = new JPanel();
		boardSettingsPanel.setOpaque(false);
		boardSettingsPanel.setLayout(new FlowLayout(FlowLayout.LEFT));

		// Spieler Container mit Scrollbar
		cpuScrollerContentPanel = new JPanel();
		cpuScrollerContentPanel.setLayout(new GridLayout(MAX_LANE_SIZE,1));

		// Lane + Progress
		JPanel laneSpinnerPanel = configureConnectedPlayersPanel();
		boardSettingsPanel.add(laneSpinnerPanel);

		settingsContainer.add(boardSettingsPanel, BorderLayout.CENTER);
		containerForAlignment.add(settingsContainer);
		return containerForAlignment;
	}

	void setUpSettingsContainer()
	{
		settingsContainer = new JPanel();
		settingsContainer.setLayout(new BorderLayout());
		settingsContainer.setBackground(Gallery.TRANSPARENT_GREY);
		settingsContainer.setPreferredSize(containerDimension);
		settingsContainer.setMaximumSize(containerDimension);
	}

	void setUpNorthEastSouthWest()
	{
		// North: Titel
		JPanel title = configureTitle();
		settingsContainer.add(title, BorderLayout.NORTH);

		// West, East: Spacing
		settingsContainer.add(leftRightBorder, BorderLayout.EAST);
		settingsContainer.add(leftRightBorder, BorderLayout.WEST);

		// South: Zurück + Starten Button
		JPanel buttonPanel = configureButtons();
		settingsContainer.add(buttonPanel, BorderLayout.SOUTH);
	}

	JPanel configureTitle()
	{
		JPanel title = new JPanel();
		title.setLayout(new FlowLayout(FlowLayout.CENTER));
		title.setOpaque(true);
		JLabel titleLabel = new JLabel("Server-Lobby (Port: %s)".formatted(lobby.port()));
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
		inputPanel.setOpaque(false);

		return inputPanel;
	}

	private void updateActivePlayerPanels()
	{

		lobby.refreshRemote();

		var players = lobby.playersConnected().keySet();
		if(currentlyActivePlayers >= players.size())
		{
			return;
		}

		currentlyActivePlayers = players.size();
		activePlayerPanels.clear();
		for(var player : players)
		{
			String id = Integer.toString(player.playerID());
			String name = player.name();

			activePlayerPanels.add(playerPanel(id, name));
		}

		inputPanel.removeAll();
		for(var playerPanel : activePlayerPanels)
		{
			inputPanel.add(playerPanel);
		}

		inputPanel.revalidate();
		inputPanel.repaint();
	}

	private JPanel playerPanel(String playerID, String playerName)
	{
		JPanel readyPlayerPanel = new JPanel();
		readyPlayerPanel.setPreferredSize(new Dimension(gallery.scaleWidth(350),
			gallery.scaleHeight(150)));
		readyPlayerPanel.setOpaque(true);
		readyPlayerPanel.setLayout(new BoxLayout(readyPlayerPanel, BoxLayout.Y_AXIS));

		JLabel playerIdLabel = new JLabel(playerID);
		playerIdLabel.setFont(gallery.getFont(MENU_FONT));
		playerIdLabel.setForeground(Color.BLACK);

		JLabel playerNameLabel = new JLabel(playerName);
		playerNameLabel.setFont(gallery.getFont(MENU_FONT));
		playerNameLabel.setForeground(Color.BLACK);

		readyPlayerPanel.add(playerIdLabel);
		readyPlayerPanel.add(playerNameLabel);
		readyPlayerPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK));
		return readyPlayerPanel;
	}

	private void startMatch()
	{
		updateTimer.stop();
		List<HumanPlayer> players = new ArrayList<>(lobby.playersConnected().keySet());

		Match match = unfinishedSetup.withHumanPlayers(players).build();
		HostMatch hostMatch = new HostMatch(match, hostPlayerID);

		for(var connectedPlayer : lobby.playersConnected().entrySet())
		{
			var playerID = connectedPlayer.getKey().playerID();
			var connection = connectedPlayer.getValue();
			hostMatch.connectToClient(playerID, connection);
		}

		updateTimer.stop();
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
