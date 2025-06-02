package org.gui.menu;

import org.gui.windowManager.WindowManager;
import javax.swing.*;
import java.awt.*;

public class MenuPanel extends JPanel
{
	private final WindowManager windowManager;
	private final JPanel buttonPanel = new JPanel();
	private JButton newGame = null;

	public MenuPanel(WindowManager windowManager)
	{
		this.windowManager = windowManager;
		this.setOpaque(false);
		this.setLayout(new BorderLayout());
		this.setupButtonPanel();
		this.add(buttonPanel, BorderLayout.SOUTH);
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

	private void startNewGame()
	{
		windowManager.closeLoadSlotsDialog();
		windowManager.closeMatch();
		windowManager.showGameSettings();
	}

	private void loadGame()
	{
		windowManager.closeGameSettings();
		windowManager.showLoadSlots();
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
			newGame = MenuFrame.configureButton("Neues Spiel");
			newGame.addActionListener(_ -> startNewGame());
			newGame.setName("newGame");
			buttonPanel.add(newGame, BorderLayout.AFTER_LAST_LINE);
		}
	}

	private void setupButtonPanel()
	{
		JButton start =  MenuFrame.configureButton("Neues Spiel");
		start.addActionListener(_ -> startGame());
		start.setName("start");

		JButton load = MenuFrame.configureButton("Laden");
		load.addActionListener(_ -> loadGame());
		load.setName("load");

		JButton close = MenuFrame.configureButton("Zurück");
		close.addActionListener(_ -> windowManager.showMenu(MenuType.MAIN));
		close.setName("close");

		buttonPanel.add(start);
		buttonPanel.add(load);
		buttonPanel.add(close);
		buttonPanel.setOpaque(true);
		buttonPanel.setBackground(new Color(200,200,200,150));

		this.add(buttonPanel, BorderLayout.SOUTH);
	}

	public void update()
	{
		this.revalidate();
		this.repaint();
	}
}
