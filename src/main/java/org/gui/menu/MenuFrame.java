package org.gui.menu;

import org.gui.util.Gallery;
import org.gui.util.GameFonts;
import org.gui.windowManager.WindowManager;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class MenuFrame extends JFrame
{
	private static final Gallery gallery = Gallery.galleryInstance();
	private static final int BUTTON_WIDTH = 400;
	private static final int BUTTON_HEIGHT = 100;

	private final WindowManager windowManager;
	private final JPanel backgroundPanel;
	private MenuPanel menuPanel;
	private SettingPanel settingPanel;
	private MainMenuPanel mainMenuPanel;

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
		revalidate();
		repaint();
		switch (menu)
		{
			case MAIN -> this.backgroundPanel.add(getMainMenu(), BorderLayout.CENTER);
			case LOCAL -> this.backgroundPanel.add(getMenuPanel(), BorderLayout.CENTER);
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

	public static JButton configureButton(String text)
	{
		JButton b = new JButton(text);
		b.setPreferredSize(
				new Dimension(
						gallery.scaleWidth(BUTTON_WIDTH),
						gallery.scaleHeight(BUTTON_HEIGHT)));
		b.setFont(gallery.getFont(GameFonts.MENU_FONT));
		b.setForeground(Color.BLACK);
		return b;
	}

	public static JLabel configureLabel(String text)
	{
		JLabel label = new JLabel(text, JLabel.CENTER);
		label.setFont(gallery.getFont(GameFonts.MENU_FONT));
		label.setForeground(Color.BLACK);
		return label;
	}

	public void update()
	{
		this.revalidate();
		this.repaint();
	}

	public void setRunningGame()
	{
		getMenuPanel().setRunningGame();
	}

	private MenuPanel getMenuPanel()
	{
		if(menuPanel == null)
		{
			menuPanel = new MenuPanel(windowManager);
		}

		return menuPanel;
	}

	private MainMenuPanel getMainMenu()
	{
		if(mainMenuPanel == null)
		{
			mainMenuPanel = new MainMenuPanel(windowManager);
		}
		return mainMenuPanel;
	}

	private SettingPanel getSettingPanel()
	{
		if(settingPanel == null)
		{
			settingPanel = new SettingPanel(windowManager);
		}

		return settingPanel;
	}
}