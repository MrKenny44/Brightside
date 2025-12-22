package org.gui.menu;

import org.controller.MatchController;
import org.gui.assets.Gallery;
import org.gui.assets.Layout;
import org.gui.windowing.WindowManager;
import org.online.ClientMatch;
import org.online.rawnetwork.ConnectionListener;
import org.online.rawnetwork.FaultyConnection;
import org.online.rawnetwork.SocketConnection;
import org.saveload.AutoSave;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.net.Socket;

import static org.gui.assets.GameFonts.MENU_FONT;

public class MenuClientConfig extends JPanel
{
	transient WindowManager windowManager;

	transient Gallery gallery;
	JTextField ipText;
	JTextField portText;

	public MenuClientConfig(WindowManager windowManager)
	{
		this.windowManager = windowManager;
		gallery = Gallery.galleryInstance();
		this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		this.setOpaque(false);

		Layout.addEmptyCellsVertical(this, 2);
		JPanel buttonPanel = configureButtons();
		JPanel inputPanel = configureInputPanel();

		Layout.packagePanelHorizontally(this,
			inputPanel, 1,6);
		Layout.packagePanelHorizontally(this,
			buttonPanel, 1,6);
		Layout.addEmptyCellsVertical(this, 1);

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

	private void startClientMatch()
	{
		try
		{
			String ip = ipText.getText();
			int port = Integer.parseInt(portText.getText());

			Socket socket = new Socket(ip, port);
			var conn = new ConnectionListener(new SocketConnection(socket));
			windowManager.startNewGame(new MatchController(new ClientMatch("Testboi", conn),
				new AutoSave()));
		}
		catch(NumberFormatException | IOException | FaultyConnection e)
		{
			e.printStackTrace();
		}
	}
}
