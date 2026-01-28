package org.gui.menu.load_slots;

import org.gui.assets.Layout;
import org.gui.assets.Gallery;
import org.gui.assets.GameFonts;
import org.gui.windowing.WindowManager;
import org.saveload.AutoSave;
import org.saveload.CustomSaveFile;
import org.saveload.SaveSlot;

import javax.swing.*;
import javax.swing.filechooser.FileFilter;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.File;

public class LoadSlotsDialog extends JDialog
{
	private static final int WINDOW_WIDTH = 300;
	private static final int WINDOW_HEIGHT = 400;
	private static final int BOX_WIDTH = 0;
	private static final int BOX_HEIGHT = 10;

	transient Gallery gallery = Gallery.galleryInstance();

	transient WindowManager windowManager;
	JFileChooser fileChooser;

	public LoadSlotsDialog(WindowManager windowManager)
	{
		this.windowManager = windowManager;
		this.setAlwaysOnTop(true);

		setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
		addWindowListener(new WindowAdapter()
		{
			@Override
			public void windowClosing(WindowEvent e)
			{
				windowManager.closeLoadSlotsDialog();
			}
		});

		fileChooser = new JFileChooser();
		BufferedImage image = Gallery.loadPicture("/icons/Safe.png");
		this.setIconImage(image);
		this.setTitle("Speicherstände");
		this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		this.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);

		this.add(makeSlotsPanel());

		this.setVisible(true);
	}

	private JPanel makeSlotsPanel()
	{
		JPanel slotsPanel = new JPanel();
		slotsPanel.setLayout(new BoxLayout(slotsPanel, BoxLayout.Y_AXIS));

		int slotNum = 1;
		var slot = SaveSlot.withNumber(slotNum);

		while(slot.isPresent())
		{
			var validSlot = slot.get();

			JPanel slotPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
			slotsPanel.add(Box.createRigidArea(new Dimension(BOX_WIDTH, BOX_HEIGHT))); // Top margin

			JButton slotButton = Layout.configureButton("Slot " + slotNum,
					e -> loadAndClose(validSlot),
					50,20, gallery.getFont(GameFonts.BUTTON_FONT));

			slotButton.setAlignmentX(Component.CENTER_ALIGNMENT);
			slotPanel.add(slotButton);
			if(!validSlot.exists())
			{
				slotButton.setEnabled(false);
			}
			else
			{
				JButton deleteButton = Layout.configureButton("Löschen",
						_ -> deleteAndClose(validSlot),
						100,20, gallery.getFont(GameFonts.BUTTON_FONT));
				slotPanel.add(deleteButton);
			}
			slotsPanel.add(slotPanel);

			// Margin between slots
			slotsPanel.add(Box.createRigidArea(new Dimension(BOX_WIDTH, BOX_HEIGHT)));


			slotNum++;
			slot = SaveSlot.withNumber(slotNum);
		}

		slotsPanel.add(autoSaveButton());
		slotsPanel.add(fileChooserButton());
		return slotsPanel;
	}

	private JButton autoSaveButton()
	{
		JButton loadAutoSave = Layout.configureButton("Sitzung wiederherstellen",
				_ -> autoLoad(),
				100, 50, gallery.getFont(GameFonts.BUTTON_FONT));
		loadAutoSave.setAlignmentX(Component.CENTER_ALIGNMENT);
		return loadAutoSave;
	}

	private JButton fileChooserButton()
	{
		JButton fileChooserButton = Layout.configureButton("Speicherstand auswählen",
				_ -> chooseFile(), 100, 50,
				gallery.getFont(GameFonts.BUTTON_FONT));
		fileChooserButton.setAlignmentX(Component.CENTER_ALIGNMENT);
		return fileChooserButton;
	}

	private void loadAndClose(SaveSlot slot)
	{
		windowManager.loadMatch(slot);
		windowManager.closeLoadSlotsDialog();
	}

	private void deleteAndClose(SaveSlot slot)
	{
		slot.delete();
		windowManager.closeLoadSlotsDialog();
	}

	private void chooseFile()
	{
		int userAction = fileChooser.showOpenDialog(null);
		fileChooser.setFileFilter(new FileFilter()
		{
			@Override
			public boolean accept(File f)
			{
				// Accept directories and JSON files
				return f.isDirectory() || f.getName().toLowerCase().endsWith(".json");
			}

			@Override
			public String getDescription()
			{
				return "JSON Files (*.json)";
			}
		});

		if(userAction == JFileChooser.APPROVE_OPTION)
		{
			var file = fileChooser.getSelectedFile();
			if(file != null)
			{
				var savefile = new CustomSaveFile(file);
				windowManager.loadMatch(savefile);
				windowManager.closeLoadSlotsDialog();
			}
		}
	}

	private void autoLoad()
	{
		windowManager.loadMatch(new AutoSave());
		windowManager.closeLoadSlotsDialog();
	}
}