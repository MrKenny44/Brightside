package org.gui.mainFrame;

import org.controller.MatchController;
import org.gui.match.MatchPanel;
import org.gui.menu.LocalPanel;
import org.gui.menu.MatchConfigPanel;
import org.gui.menu.MenuPanel;
import org.gui.menu.MenuType;
import org.gui.assets.Gallery;
import org.gui.windowManager.WindowManager;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class MainFrame extends JFrame
{
	private static final Gallery gallery = Gallery.galleryInstance();

	private final transient WindowManager windowManager;
	private final JPanel backgroundPanel;

	public MainFrame(WindowManager windowManager)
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
		this.setExtendedState(JFrame.MAXIMIZED_BOTH);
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
			case ONLINE ->
			{
				menu = getMainMenu();
				JOptionPane.showMessageDialog(
						this,
						"Coming soon!",
						"Online Multiplayer",
						JOptionPane.INFORMATION_MESSAGE
				);
			}
			default ->
			{
				return;
			}
		}

		this.backgroundPanel.removeAll();
		this.backgroundPanel.add(menu, BorderLayout.CENTER);
		update();
	}

	public void setupGame(MatchController controller)
	{
		MatchPanel matchPanel = getMatchPanel(controller);
		this.backgroundPanel.removeAll();
		this.backgroundPanel.add(matchPanel);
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
		this.revalidate();
		this.repaint();
	}

	private LocalPanel getLocalPanel()
	{
		return new LocalPanel(windowManager);
	}

	private MenuPanel getMainMenu()
	{
		return new MenuPanel(windowManager);
	}

	private JPanel setSettingsPanelToLocal()
	{
		return new MatchConfigPanel(windowManager);
	}

	private MatchPanel getMatchPanel(MatchController controller)
	{
		return new MatchPanel(controller, windowManager,
			controller.maxProgress(), controller.maxLane());
	}
}