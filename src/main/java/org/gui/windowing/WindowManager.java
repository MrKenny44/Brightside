package org.gui.windowing;

import org.controller.MatchController;
import org.gui.manual.Manual;
import org.gui.match.save_slots.SaveSlotsDialog;
import org.gui.main_window.MainWindow;
import org.gui.menu.MenuType;
import org.gui.menu.load_slots.LoadSlotsDialog;
import org.model.board.RockSpawner;
import org.model.match.Setup;
import org.model.player.ComputerPlayer;
import org.saveload.AutoSave;
import org.saveload.CustomSaveFile;
import org.saveload.SaveSlot;

import javax.swing.*;
import java.io.File;
import java.util.List;

public class WindowManager
{
	private MatchController controller;
	private MainWindow mainWindow = null;
	private static final String FILE_NAME_PREFIX = "saveSlot";
	private static final String DATA_TYP = ".json";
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

	public void createGame()
	{
		mainWindow.setupGame(controller);
		controller.startMatch();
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

	public void showManuel()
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


	public void showGameSettings()
	{
		mainWindow.setupSettings();
	}

	public void saveGameFile(String filepath)
	{
		var saveFile = new CustomSaveFile(filepath);
		if(!controller.saveMatch(saveFile))
		{
			JOptionPane.showMessageDialog(null,
					"Abgeschlossene Spiele können nicht gespeichert werden.",
				ERROR_TITLE,
					JOptionPane.ERROR_MESSAGE);
		}
		else
		{
			JOptionPane.showMessageDialog(null,
					"Speichern erfolgreich!",
				ERROR_TITLE,
					JOptionPane.INFORMATION_MESSAGE);
		}
	}

	public void loadGameSlot(String slotDigit)
	{
		var slot = new SaveSlot(FILE_NAME_PREFIX + slotDigit + DATA_TYP);
		try
		{
			this.controller = new MatchController(slot.load(), new AutoSave());
		}
		catch (RuntimeException _)
		{
			JOptionPane.showMessageDialog(null,
					"Speicherstand ist beschädigt.",
				ERROR_TITLE,
					JOptionPane.ERROR_MESSAGE);
			return;
		}
		createGame();
	}

	public void loadGameFile(String filepath)
	{
		var saveFile = new CustomSaveFile(filepath);
		try
		{
			this.controller = new MatchController(saveFile.load(), new AutoSave());
		}
		catch (RuntimeException _)
		{
			JOptionPane.showMessageDialog(null, "Speicherstand ist beschädigt.");
			return;
		}
		createGame();
	}

	public boolean deleteGameFile(String slotDigit)
	{
		String filename = FILE_NAME_PREFIX + slotDigit + DATA_TYP;
		File file = new File(SaveSlot.SAVE_FOLDER + "/" + filename);
		return file.delete();
	}

	public void gameSettings(
			Integer playerAmount,
			Integer maxLane,
			Integer maxProgress,
			boolean randomizedTurnOrder,
			RockSpawner rockSpawner,
			List<ComputerPlayer> computerPlayerList)
	{
		this.createController(playerAmount, maxLane, maxProgress,
				randomizedTurnOrder, rockSpawner, computerPlayerList);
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

	private void createController(
			Integer playerAmount,
			Integer maxLane,
			Integer maxProgress,
			boolean randomizedTurnOrder,
			RockSpawner rockSpawner,
			List<ComputerPlayer> computerPlayerList)
	{

		this.controller = new MatchController(
			new Setup()
			.withBoard(maxLane, maxProgress)
			.withHumanPlayers(playerAmount)
			.withComputerPlayers(computerPlayerList)
			.withRockSpawner(rockSpawner)
			.withRandomizedTurnOrder(randomizedTurnOrder)
			.build(),
			new AutoSave()
        );
	}
}
