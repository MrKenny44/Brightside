package org.gui.mainFrame;

import org.controller.MatchController;
import org.gui.match.MatchPanel;
import org.gui.menu.LocalPanel;
import org.gui.menu.MatchConfigPanel;
import org.gui.menu.MenuPanel;
import org.gui.menu.MenuType;
import org.gui.util.Gallery;
import org.gui.windowManager.WindowManager;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class MainFrame extends JFrame
{
	private static final Gallery gallery = Gallery.galleryInstance();

	private final WindowManager windowManager;
	private final JPanel backgroundPanel;
	private LocalPanel localPanel;
	private JPanel settingsPanel;
	private MenuPanel menuPanel;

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

	public void setupMenu(MenuType menu)
	{
		this.backgroundPanel.removeAll();
		switch (menu)
		{
			case MAIN -> this.backgroundPanel.add(getMainMenu(), BorderLayout.CENTER);
			case LOCAL -> this.backgroundPanel.add(getLocalPanel(), BorderLayout.CENTER);
			case ONLINE ->
			{
				this.backgroundPanel.add(getMainMenu(), BorderLayout.CENTER);
				JOptionPane.showMessageDialog(
						this,
						"Coming soon!",
						"Online Multiplayer",
						JOptionPane.INFORMATION_MESSAGE
				);
			}
		}
		update();
	}

	public void setupGame(MatchController controller)
	{
		this.backgroundPanel.removeAll();
		this.backgroundPanel.add(getMatchPanel(controller));
		update();
	}

	public void setupSettings()
	{
		this.backgroundPanel.removeAll();
		this.backgroundPanel.add(setSettingsPanelToLocal(), BorderLayout.CENTER);
		update();
	}


	public void update()
	{
		this.revalidate();
		this.repaint();
	}

	private LocalPanel getLocalPanel()
	{
		localPanel = new LocalPanel(windowManager);
		return localPanel;
	}

	private MenuPanel getMainMenu()
	{
		menuPanel = new MenuPanel(windowManager);
		return menuPanel;
	}

	private JPanel setSettingsPanelToLocal()
	{
		settingsPanel = new MatchConfigPanel(windowManager);
		return settingsPanel;
	}

	private MatchPanel getMatchPanel(MatchController controller)
	{
		return new MatchPanel(controller, windowManager,
			controller.maxProgress(), controller.maxLane());
	}
}