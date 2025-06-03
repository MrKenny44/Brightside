package org.gui.menu;

import org.gui.util.Gallery;
import org.gui.windowManager.WindowManager;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class MenuFrame extends JFrame
{
	private static final Gallery gallery = Gallery.galleryInstance();

	private final WindowManager windowManager;
	private final JPanel backgroundPanel;
	private LocalPanel localPanel;
	//private SettingPanel settingPanel;
	private MatchConfigPanel settingPanel;
	private MenuPanel menuPanel;

	public MenuFrame(WindowManager windowManager)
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
		//revalidate();
		//repaint();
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

	public void setupSettings()
	{
		this.backgroundPanel.removeAll();
		this.backgroundPanel.add(getSettingPanel(), BorderLayout.CENTER);
		update();
	}


	public void update()
	{
		this.revalidate();
		this.repaint();
	}

	public void setRunningGame()
	{
		getLocalPanel().setRunningGame();
	}

	private LocalPanel getLocalPanel()
	{
		if(localPanel == null)
		{
			localPanel = new LocalPanel(windowManager);
		}

		return localPanel;
	}

	private MenuPanel getMainMenu()
	{
		if(menuPanel == null)
		{
			menuPanel = new MenuPanel(windowManager);
		}
		return menuPanel;
	}
/*
	private SettingPanel getSettingPanel()
	{
		if(settingPanel == null)
		{
			settingPanel = new SettingPanel(windowManager);
		}

		return settingPanel;
	}*/

	private MatchConfigPanel getSettingPanel()
	{
		if(settingPanel == null)
		{
			settingPanel = new MatchConfigPanel(windowManager);
		}
		return settingPanel;
	}
}