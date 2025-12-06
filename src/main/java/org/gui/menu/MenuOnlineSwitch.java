package org.gui.menu;

import org.gui.assets.Gallery;
import org.gui.assets.Layout;
import org.gui.windowing.WindowManager;

import javax.swing.*;
import java.awt.*;

import static org.gui.assets.GameFonts.MENU_FONT;

public class MenuOnlineSwitch extends JPanel
{
	transient WindowManager windowManager;

	transient Gallery gallery;

	public MenuOnlineSwitch(WindowManager windowManager)
	{
		this.windowManager = windowManager;
		gallery = Gallery.galleryInstance();
		this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		this.setOpaque(false);

		Layout.addEmptyCellsVertical(this, 2);
		JPanel buttonPanel = configureButtons();
		Layout.packagePanelHorizontally(this,
			buttonPanel, 1,6);
		Layout.addEmptyCellsVertical(this, 1);

	}

	private JPanel configureButtons()
	{
		JPanel buttonPanel = new JPanel();
		buttonPanel.setLayout(new GridLayout(12, 1));
		buttonPanel.setOpaque(false);

		Layout.addEmptyCellsVertical(buttonPanel, 5);

		JButton localButton = Layout.configureButton("Spiel erstellen",
			_ -> windowManager.showMenu(MenuType.ONLINE_HOST),
			400,55,
			gallery.getFont(MENU_FONT));
		buttonPanel.add(localButton);

		Layout.addEmptyCellsVertical(buttonPanel, 1);

		JButton onlineButton = Layout.configureButton("Spiel beitreten",
			_ -> windowManager.showMenu(MenuType.ONLINE_CLIENT),
			400,55,
			gallery.getFont(MENU_FONT));
		buttonPanel.add(onlineButton);

		Layout.addEmptyCellsVertical(buttonPanel, 1);

		JButton backButton = Layout.configureButton("Zurück",
			_ -> windowManager.showMenu(MenuType.MAIN),
			400,55,
			gallery.getFont(MENU_FONT));
		buttonPanel.add(backButton);

		return buttonPanel;
	}
}
