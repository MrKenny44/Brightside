package org.gui.main_window;

import org.controller.MatchController;
import org.gui.match.MatchPanel;
import org.gui.menu.*;
import org.gui.assets.Gallery;
import org.gui.windowing.WindowManager;
import org.model.match.Setup;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class MainWindow extends JFrame
{
	private static final Gallery gallery = Gallery.galleryInstance();

	private final transient WindowManager windowManager;
	private final JPanel backgroundPanel;

	public MainWindow(WindowManager windowManager)
	{
		this.setTitle("Brightside");
		this.setIconImage(Gallery.loadPicture("/icons/Conf.png"));
		this.windowManager = windowManager;
		BufferedImage background = gallery.backgrounds.get(1);

		backgroundPanel = new JPanel()
		{
			@Override
			protected void paintComponent(Graphics g)
			{
				super.paintComponent(g);
				g.drawImage(background, 0, 0, this.getWidth(), this.getHeight(), this);
			}
		};
		backgroundPanel.setOpaque(false);
		backgroundPanel.setLayout(new BorderLayout());
		this.setExtendedState(Frame.MAXIMIZED_BOTH);
		this.setUndecorated(true);
		this.add(backgroundPanel);
	}

	public void setupMenu(MenuType menuType)
	{
		JPanel menu;
		switch (menuType)
		{
			case MAIN -> menu = getMainMenu();
			case LOCAL -> menu = getLocalPanel();
			case ONLINE_SWITCH ->
			{
				menu = getMenuOnlineSwitchPanel();
				/*
				menu = getMainMenu();
				JOptionPane.showMessageDialog(
						this,
						"Coming soon!",
						"Online Multiplayer",
						JOptionPane.INFORMATION_MESSAGE
				);
				 */
			}
			case ONLINE_HOST -> menu = getOnlineHostPanel();
			case ONLINE_CLIENT -> menu = getOnlineClientPanel();
			default ->
			{
				return;
			}
		}

		this.backgroundPanel.removeAll();
		this.backgroundPanel.add(menu, BorderLayout.CENTER);
		update();
	}

	public void showLobby(Setup unfinishedSetup, int playerCount)
	{
		var menuLobby = new MenuLobby(windowManager, unfinishedSetup, playerCount);
		this.backgroundPanel.removeAll();
		this.backgroundPanel.add(menuLobby);
		update();
	}

	public void showMatchAndStart(MatchController controller)
	{
		MatchPanel matchPanel = new MatchPanel(controller, windowManager);
		this.backgroundPanel.removeAll();
		this.backgroundPanel.add(matchPanel);
		controller.startMatch();
		update();
	}

	public void setupSettings()
	{
		JPanel settingPanel = setSettingsPanelToLocal();
		this.backgroundPanel.removeAll();
		this.backgroundPanel.add(settingPanel, BorderLayout.CENTER);
		update();
	}


	public void update()
	{
		revalidate();
		repaint();
	}

	private LocalPanel getLocalPanel()
	{
		return new LocalPanel(windowManager);
	}

	private MatchConfigPanel getOnlineHostPanel()
	{
		return new MatchConfigPanel(windowManager, true);
	}

	private MenuClientConfig getOnlineClientPanel()
	{
		return new MenuClientConfig(windowManager);
	}

	private MenuPanel getMainMenu()
	{
		return new MenuPanel(windowManager);
	}

	private MenuOnlineSwitch getMenuOnlineSwitchPanel()
	{
		return new MenuOnlineSwitch(windowManager);
	}

	private JPanel setSettingsPanelToLocal()
	{
		return new MatchConfigPanel(windowManager, false);
	}
}