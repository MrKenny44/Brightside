package org.gui.windowing;

import org.controller.MatchController;
import org.gui.manual.Manual;
import org.gui.match.save_slots.SaveSlotsDialog;
import org.gui.main_window.MainWindow;
import org.gui.menu.MenuType;
import org.gui.menu.load_slots.LoadSlotsDialog;
import org.model.match.Setup;
import org.saveload.AutoSave;
import org.saveload.Persistence;

import javax.swing.*;

public class WindowManager
{
	private MatchController controller;
	private MainWindow mainWindow = null;
	private static final String ERROR_TITLE = "Fehler";

	JDialog saveSlotsDialog;
	JDialog loadSlotsDialog;
	JDialog manualDialog;
	JDialog settings;

	public WindowManager()
	{
		mainWindow = new MainWindow(this);
		mainWindow.setSize(1200,650);
		mainWindow.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
	}

	public void showMenu(MenuType menu)
	{
		mainWindow.setupMenu(menu);
		mainWindow.setVisible(true);
  	}

	public void showSaveSlots()
	{
		if (saveSlotsDialog == null)
		{
			saveSlotsDialog = new SaveSlotsDialog(controller, this);
			saveSlotsDialog.setVisible(true);
		}
	}

	public void showLoadSlots()
	{
		if (loadSlotsDialog == null)
		{
			loadSlotsDialog = new LoadSlotsDialog(this);
			loadSlotsDialog.setVisible(true);
		}
	}

	public void showManual()
	{
		if (manualDialog == null)
		{
			manualDialog = new Manual(this);
			manualDialog.setVisible(true);
		}
		else
		{
			manualDialog.setVisible(true);
		}
	}

	public void showLobby(Setup unfinishedSetup, int playerCount)
	{
		mainWindow.showLobby(unfinishedSetup, playerCount);
	}

	public void showGameSettings()
	{
		mainWindow.setupSettings();
	}

	public void loadMatch(Persistence savestate)
	{
		try
		{
			this.controller = new MatchController(savestate.load(), new AutoSave());
		}
		catch (RuntimeException _)
		{
			JOptionPane.showMessageDialog(
				null,
				"Speicherstand ist beschädigt.",
				ERROR_TITLE,
				JOptionPane.ERROR_MESSAGE);
			return;
		}
		mainWindow.showMatchAndStart(controller);
	}

	public void startNewMatch(MatchController matchController)
	{
		this.controller = matchController;
		this.closeGameSettings();
		mainWindow.showMatchAndStart(controller);
	}

	public void closeSaveSlotsDialog()
	{
		if(saveSlotsDialog != null)
		{
			saveSlotsDialog.dispose();
			saveSlotsDialog = null;
		}
	}

	public void closeLoadSlotsDialog()
	{
		if(loadSlotsDialog != null)
		{
			loadSlotsDialog.dispose();
			loadSlotsDialog = null;
		}
	}

	public void closeManualDialog()
	{
		if (manualDialog != null)
		{
			manualDialog.dispose();
			manualDialog = null;
		}
	}

	public void closeGameSettings()
	{
		if (settings != null)
		{
			settings.dispose();
			settings = null;
		}
	}
}
