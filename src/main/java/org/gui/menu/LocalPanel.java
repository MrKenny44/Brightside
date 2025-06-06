package org.gui.menu;

import org.gui.menu.loadSlots.LoadSlotsDialog;
import org.gui.windowManager.WindowManager;
import javax.swing.*;
import java.awt.*;

import static org.gui.menu.LayoutUtils.*;
import static org.gui.util.GameFonts.MENU_FONT;


public class LocalPanel extends JPanel
{
	private final WindowManager windowManager;
	private final JPanel buttonPanel = new JPanel();
	private JButton newGame = null;

	public LocalPanel(WindowManager windowManager)
	{
		this.windowManager = windowManager;
		this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		this.setOpaque(false);
		buttonPanel.setOpaque(false);

		addEmptyCellsVertical(this, 2);
		setupButtonPanel();
		packagePanelHorizontally(this, buttonPanel, 1, 6);
		addEmptyCellsVertical(this,1);

	}

	private void setupButtonPanel()
	{
		buttonPanel.setLayout(new GridLayout(12,1));

		addEmptyCellsVertical(buttonPanel,5);

		JButton start =  configureButton("Neues Spiel",
				_ -> startNewGame(),
				400,55,
				gallery.getFont(MENU_FONT));
		start.setName("start");
		buttonPanel.add(start);

		addEmptyCellsVertical(buttonPanel,1);

		JButton load = configureButton("Laden",
				_ -> loadGame(),
				400,55,
				gallery.getFont(MENU_FONT));
		load.setName("load");
		buttonPanel.add(load);

		addEmptyCellsVertical(buttonPanel,1);

		JButton close = configureButton("Zurück",
				_ -> windowManager.showMenu(MenuType.MAIN),
				400,55,
				gallery.getFont(MENU_FONT));
		close.setName("close");
		buttonPanel.add(close);
	}

	private void startGame()
	{
		windowManager.closeLoadSlotsDialog();
		if (windowManager.doesMatchExist())
		{
			windowManager.showMatch();
		}
		else
		{
			windowManager.showGameSettings();
		}

		update();
	}

	private void loadGame()
	{
		windowManager.closeGameSettings();
		windowManager.showLoadSlots();
	}

	private void startNewGame()
	{
		windowManager.closeLoadSlotsDialog();
		windowManager.closeMatch();
		windowManager.showGameSettings();
	}

/*
	public void setRunningGame()
	{
		if(windowManager.matchIsRunning())
		{
			addEmptyCellsHorizontal(buttonPanel, 1);
			newGame = configureButton("Weiter",
			_ -> LoadSlotsDialog.autoLoad(windowManager),
			400,55, gallery.getFont(MENU_FONT));
			buttonPanel.add(newGame);
		}
	}
*/

	public void update()
	{
		this.revalidate();
		this.repaint();
	}

}
