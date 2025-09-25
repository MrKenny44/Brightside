package org.gui.match.save_slots;

import org.gui.assets.Gallery;
import org.gui.windowing.WindowManager;
import org.saveload.Persistence;
import org.saveload.SaveSlot;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.File;

public class SaveSlotsDialog extends JDialog
{
	private final WindowManager windowManager;
	private final JFileChooser fileChooser;

	public SaveSlotsDialog(WindowManager windowManager)
	{
		this.windowManager = windowManager;
		this.setAlwaysOnTop(true);

		setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
		addWindowListener(new WindowAdapter()
		{
			@Override
			public void windowClosing(WindowEvent e)
			{
				windowManager.closeSaveSlotsDialog();
			}
		});

		fileChooser = new JFileChooser();

		BufferedImage image = Gallery.loadPicture("/icons/Safe.png");
		this.setIconImage(image);
		this.setTitle("Speicherstände");
		this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		this.setSize(300, 400);

		this.add(makeSlotsPanel());
		this.setVisible(true);
	}

	private JPanel makeSlotsPanel()
	{
		JPanel slotsPanel = new JPanel();
		slotsPanel.setLayout(new BoxLayout(slotsPanel, BoxLayout.Y_AXIS));

		var slotNum = 1;
		var slot = SaveSlot.withNumber(slotNum);

		while(slot.isPresent())
		{
			var validSlot = slot.get();

			JPanel slotPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
			slotsPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Top margin

			JButton slotButton = new JButton("Slot " + slotNum);

			slotButton.setAlignmentX(Component.CENTER_ALIGNMENT);
			slotButton.addActionListener(e -> saveSlot(validSlot));
			slotPanel.add(slotButton);
			if (doesFileExist(""+slotNum))
			{
				slotButton.setText(slotButton.getText() + " (Überschreiben?)");
				JButton deleteButton = new JButton("Delete");
				deleteButton.addActionListener(e -> delete(validSlot));
				slotPanel.add(deleteButton);
			}
			else
			{
				slotButton.setText(slotButton.getText() + " (Frei!)");
			}
			slotsPanel.add(slotPanel);
			slotsPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Margin between slots

			slotNum++;
			slot = SaveSlot.withNumber(slotNum);
		}

		JButton fileChooserButton = new JButton("Speicherstand erstellen");
		fileChooserButton.setAlignmentX(Component.CENTER_ALIGNMENT);
		fileChooserButton.addActionListener(e -> chooseFileFromExplorer());

		slotsPanel.add(fileChooserButton);

		return slotsPanel;
	}

	private void saveSlot(SaveSlot slot)
	{
		windowManager.saveGame(Integer.toString(slot.slotNumber()));
		windowManager.closeSaveSlotsDialog();
	}

	private boolean doesFileExist(String slotDigit)
	{
		String filename = "saveSlot" + slotDigit + ".json";
		File file = new File(Persistence.SAVE_FOLDER + "/" + filename);
		return file.exists();
	}

	private void delete(SaveSlot slot)
	{
		windowManager.deleteGameFile(Integer.toString(slot.slotNumber()));
		windowManager.closeSaveSlotsDialog();
	}

	private void chooseFileFromExplorer()
	{
		var userAction = fileChooser.showSaveDialog(null);
		if(userAction == JFileChooser.APPROVE_OPTION)
		{
			windowManager.saveGameFile(fileChooser.getSelectedFile().getAbsolutePath());
		}
		windowManager.closeSaveSlotsDialog();
	}
}