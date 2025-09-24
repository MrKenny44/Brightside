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
import org.saveload.Persistence;
import org.saveload.FileSystemPersistence;

import javax.swing.*;
import java.io.File;

import java.util.List;

public class WindowManager
{
	private MatchController controller;
	private MainWindow mainWindow = null;
	private final Persistence persistence = new FileSystemPersistence();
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
			saveSlotsDialog = new SaveSlotsDialog(this);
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

	public void saveGame(String slotDigit)
	{
		String filename = FILE_NAME_PREFIX + slotDigit + DATA_TYP;
		if(!saveMatchSlot(persistence, filename))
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
					"Erfolg",
					JOptionPane.INFORMATION_MESSAGE);
		}
	}

	public void saveGameFile(String filepath)
	{
		FileSystemPersistence repo = new FileSystemPersistence();
		if(!saveMatchFile(repo, filepath))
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


	public void loadGame(String slotDigit)
	{
		String filename = FILE_NAME_PREFIX + slotDigit + DATA_TYP;
		try
		{
			this.controller = new MatchController(persistence.loadSlot(filename), persistence);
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
		FileSystemPersistence repo = new FileSystemPersistence();
		try
		{
			this.controller = new MatchController(repo.loadFile(filepath), repo);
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
		File file = new File(Persistence.SAVE_FOLDER + "/" + filename);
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
			persistence
        );
	}

    private boolean saveMatchSlot(Persistence repo, String matchIdentification)
    {
    	return controller.saveMatchSlot(repo, matchIdentification);
    }

	private boolean saveMatchFile(Persistence repo, String filepath)
	{
		return controller.saveMatchFile(repo, filepath);
	}
}
