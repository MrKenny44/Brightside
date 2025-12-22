package org.gui.menu;

import org.controller.MatchController;
import org.gui.assets.Gallery;
import org.gui.assets.GameFonts;
import org.gui.assets.Layout;
import org.gui.windowing.WindowManager;
import org.model.match.Setup;
import org.online.ClientMatch;
import org.online.rawnetwork.ConnectionListener;
import org.online.rawnetwork.FaultyConnection;
import org.online.rawnetwork.SocketConnection;
import org.saveload.AutoSave;
import org.util.T2;
import org.util.TODO;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.net.Inet4Address;
import java.net.Socket;

import static org.gui.assets.GameFonts.MENU_FONT;

public class MenuClientConfig extends JPanel
{

	JTextField ipText;
	JTextField portText;
	transient WindowManager windowManager;

	private static final int MAX_LANE_SIZE = Setup.MAXIMUM_BOARD_LANE;


	private JPanel settingsContainer;
	private final transient Gallery gallery = Gallery.galleryInstance();


	private final Dimension containerDimension
		= new Dimension(gallery.scaleWidth(620), gallery.scaleHeight(1000));
	private final Component leftRightBorder
		= Box.createRigidArea(new Dimension(gallery.scaleWidth(20), 0));

	public MenuClientConfig(WindowManager windowManager)
	{
		this.windowManager = windowManager;
		this.setOpaque(false);
		this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

		Layout.addEmptyCellsVertical(this, 1);
		//Menü-Panel Platzierung
		Layout.packagePanelHorizontally(this, settingsContent(),
			4, 1);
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
		JPanel laneSpinnerPanel = configureInputPanel();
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
		JLabel titleLabel = new JLabel("Server beitreten");
		titleLabel.setFont(gallery.getFont(GameFonts.MENU_FONT));
		title.add(titleLabel);
		return title;
	}

	private JPanel configureButtons()
	{
		JPanel buttonPanel = new JPanel();
		buttonPanel.setLayout(new GridLayout(8, 1));
		buttonPanel.setOpaque(false);

		JButton localButton = Layout.configureButton("Spiel beitreten",
			_ -> startClientMatch(),
			gallery.scaleWidth(400), gallery.scaleHeight(55),
			gallery.getFont(MENU_FONT));
		buttonPanel.add(localButton);

		Layout.addEmptyCellsVertical(buttonPanel, 1);

		JButton backButton = Layout.configureButton("Zurück",
			_ -> windowManager.showMenu(MenuType.MAIN),
			gallery.scaleWidth(400), gallery.scaleHeight(55),
			gallery.getFont(MENU_FONT));
		buttonPanel.add(backButton);

		return buttonPanel;
	}

	private JPanel configureInputPanel()
	{
		JPanel inputPanel = new JPanel();
		inputPanel.setLayout(new GridLayout(5, 2));
		inputPanel.setOpaque(false);


		Layout.addEmptyCellsHorizontal(inputPanel,2);

		JLabel ipLabel = new JLabel("IP-Adresse:");
		ipLabel.setFont(gallery.getFont(MENU_FONT));
		ipLabel.setForeground(Color.BLACK);
		ipText = new JTextField();
		ipText.setFont(gallery.getFont(MENU_FONT));
		inputPanel.add(ipLabel);
		inputPanel.add(ipText);

		JLabel portLabel = new JLabel("Port:");
		portLabel.setFont(gallery.getFont(MENU_FONT));
		portLabel.setForeground(Color.BLACK);
		portText = new JTextField();
		portText.setFont(gallery.getFont(MENU_FONT));
		inputPanel.add(portLabel);
		inputPanel.add(portText);

		Layout.addEmptyCellsHorizontal(inputPanel,4);

		return inputPanel;
	}


	@TODO(
		description = "Der Socket kann nicht in einen Ressource-Block, da die Verbindung sonst " +
			"beendet wird"
	)
	private void startClientMatch()
	{
		var connectionInformation = getInput();
		try
		{
			Socket socket = new Socket(connectionInformation.e1(),
				connectionInformation.e2());
			var conn = new ConnectionListener(new SocketConnection(socket));
			windowManager.startNewGame(new MatchController(new ClientMatch("Testboi", conn),
				new AutoSave()));
		}
		catch( IOException | FaultyConnection e)
		{
			e.printStackTrace();
		}
	}

	private T2<Inet4Address, Integer> getInput()
	{
		try
		{
			String ip = ipText.getText().trim();
			var i4Adresse = Inet4Address.ofLiteral(ip);

			int port = Integer.parseInt(portText.getText().trim());
			return new T2<>(i4Adresse, port);
		}
		catch(IllegalArgumentException  e)
		{
			e.printStackTrace();
			throw new RuntimeException();
		}
	}

}
