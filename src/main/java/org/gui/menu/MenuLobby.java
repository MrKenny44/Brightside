package org.gui.menu;

import org.gui.assets.Gallery;
import org.gui.assets.GameFonts;
import org.gui.assets.Layout;
import org.gui.windowing.WindowManager;
import org.model.match.Setup;

import javax.swing.*;
import java.awt.*;

import static org.gui.assets.GameFonts.MENU_FONT;

public class MenuLobby extends JPanel
{

	JTextField ipText;
	JTextField portText;
	transient WindowManager windowManager;

	private static final int MAX_LANE_SIZE = Setup.MAXIMUM_BOARD_LANE;


	private JPanel settingsContainer;
	private final transient Gallery gallery = Gallery.galleryInstance();


	private final Dimension containerDimension
		= new Dimension(gallery.scaleWidth(1200), gallery.scaleHeight(1000));
	private final Component leftRightBorder
		= Box.createRigidArea(new Dimension(gallery.scaleWidth(20), 0));

	public MenuLobby(WindowManager windowManager)
	{
		this.windowManager = windowManager;
		this.setOpaque(false);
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
		title.setOpaque(false);
		JLabel titleLabel = new JLabel("Server Lobby");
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
			_ -> windowManager.showMenu(MenuType.MAIN),
			gallery.scaleWidth(400), gallery.scaleHeight(55),
			gallery.getFont(MENU_FONT));
		buttonPanel.add(localButton);

		Layout.addEmptyCellsVertical(buttonPanel, 1);

		JButton backButton = Layout.configureButton("Abbrechen",
			_ -> windowManager.showMenu(MenuType.MAIN),
			gallery.scaleWidth(400), gallery.scaleHeight(55),
			gallery.getFont(MENU_FONT));
		buttonPanel.add(backButton);

		return buttonPanel;
	}

	private JPanel configureConnectedPlayersPanel()
	{
		JPanel inputPanel = new JPanel();
		inputPanel.setPreferredSize(containerDimension);
		inputPanel.setLayout(new FlowLayout(FlowLayout.CENTER,10,10));
		inputPanel.setOpaque(false);

		inputPanel.add(readyPlayerPanel("123", "test"));
		inputPanel.add(readyPlayerPanel("123", "test"));
		inputPanel.add(readyPlayerPanel("123", "test"));
		inputPanel.add(readyPlayerPanel("123", "test"));
		inputPanel.add(readyPlayerPanel("123", "test"));
		inputPanel.add(readyPlayerPanel("123", "test"));
		inputPanel.add(readyPlayerPanel("123", "test"));
		inputPanel.add(readyPlayerPanel("123", "test"));
		inputPanel.add(readyPlayerPanel("123", "test"));
		inputPanel.add(readyPlayerPanel("123", "test"));
		inputPanel.add(readyPlayerPanel("123", "test"));
		inputPanel.add(readyPlayerPanel("123", "test"));

		inputPanel.revalidate();
		inputPanel.repaint();

		return inputPanel;
	}

	private JPanel readyPlayerPanel(String playerID, String playerName)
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

		return  readyPlayerPanel;
	}
}
