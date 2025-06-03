package org.gui.menu;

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

		JButton start =  configureButton("Neues Spiel", e -> startGame(),400,55, gallery.getFont(MENU_FONT));
		start.setName("start");
		buttonPanel.add(start);

		addEmptyCellsVertical(buttonPanel,1);

		JButton load = configureButton("Laden", e -> loadGame(),400,55, gallery.getFont(MENU_FONT));
		load.setName("load");
		buttonPanel.add(load);

		addEmptyCellsVertical(buttonPanel,1);

		JButton close = configureButton("Zurück", e -> windowManager.showMenu(MenuType.MAIN),400,55, gallery.getFont(MENU_FONT));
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

	public void setRunningGame()
	{
		for (Component component : buttonPanel.getComponents())
		{
			if(component instanceof JButton button)
			{
				if(button.getName().equals("start"))
				{
					button.setText("Weiter");
				}

				button.setEnabled(true);
			}
		}

		if(newGame == null)
		{
			addEmptyCellsHorizontal(buttonPanel, 1);
			newGame = configureButton("Neues Spiel", _ -> startNewGame(),400,55, gallery.getFont(MENU_FONT));
			newGame.setName("newGame");
			buttonPanel.add(newGame);
		}
	}

	public void update()
	{
		this.revalidate();
		this.repaint();
	}

}
