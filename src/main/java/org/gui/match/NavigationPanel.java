package org.gui.match;

import org.controller.MatchController;
import org.gui.menu.MenuType;
import org.gui.assets.Gallery;
import org.gui.assets.GameFonts;
import org.gui.windowing.WindowManager;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class NavigationPanel extends JPanel implements Update
{
	private static final Color BACKGROUND_BUTTON_COLOR = new Color(255, 255, 255);
	private static final Color BOARDER_BUTTON_COLOR = new Color(255, 255, 255);
	private static final Color MOUSE_ENTERED_BUTTON_COLOR = Gallery.SIGNATURE_BLUE;
	private static final int BUTTON_WIDTH = 200;
	private static final int BUTTON_HEIGHT = 40;
	private static final Gallery gallery = Gallery.galleryInstance();
	private final transient MatchController matchController;
	private final transient Update updateMediator;

	private final JButton transcriptToClipboard;

	boolean buttonIsClickable = true;

	public NavigationPanel(
		Update updateMediator,
		MatchController matchController,
		WindowManager windowManager)
	{
		this.updateMediator = updateMediator;
		this.matchController = matchController;
		this.setLayout(new FlowLayout(FlowLayout.LEFT));

		this.setOpaque(false);
		JButton back = createButton("Hauptmenü");
		back.setIcon(gallery.getIcon(1));
		back.addActionListener(_ ->
		{
			matchController.pauseMatch();
			windowManager.closeSaveSlotsDialog();
			windowManager.closeManualDialog();
			windowManager.showMenu(MenuType.MAIN);
		});

		JButton save = createButton("Spiel speichern");
		save.setIcon(gallery.getIcon(4));
		save.addActionListener(_ -> windowManager.showSaveSlots());
		JButton rules = createButton("Spielregeln");
		rules.setIcon(gallery.getIcon(2));
		rules.addActionListener(_ -> windowManager.showManual());
		JButton reverse = createButton("Zug zurücksetzen");
		reverse.setIcon(gallery.getIcon(0));
		reverse.addActionListener(_ ->
		{
			if(buttonIsClickable && !matchController.isMatchOver())
			{
				reverse.setBackground(new Color(86, 215, 97));
				matchController.resetTurn();
				updateMediator.updateAll();
			}
			else
			{
				reverse.setBackground(Color.RED);
			}
		});
		JButton endTurn = configEndTurnButton();


		transcriptToClipboard = createButton("Transkript");
		transcriptToClipboard.setIcon(gallery.getIcon(5)); // choose your icon
		transcriptToClipboard.addActionListener(_ -> transcriptToClipboard());
		transcriptToClipboard.setVisible(false);

		this.add(back);
		this.add(save);
		this.add(rules);
		this.add(reverse);
		this.add(endTurn);
		this.add(transcriptToClipboard);
	}

	private void transcriptToClipboard()
	{
		String transcript = matchController.getTranscript();
		if(transcript.isEmpty())
		{
			transcript = "Bitte beenden Sie zuerst den Zug, bevor Sie das Transkript kopieren";
		}
		StringSelection stringSelection = new StringSelection(transcript);
		Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
		clipboard.setContents(stringSelection, null);

		JOptionPane.showMessageDialog(
				this,
				"Das Transkript befindet sich nun in der Zwischenablage",
				"Transkript",
				JOptionPane.INFORMATION_MESSAGE
		);
	}

	private JButton configEndTurnButton()
	{
		JButton endTurn = createButton("Zug beenden");
		endTurn.setIcon(gallery.getIcon(3));
		endTurn.addActionListener(_ ->
		{
			if (buttonIsClickable && !matchController.isMatchOver())
			{
				endTurn.setBackground(new Color(86, 215, 97));
				matchController.endTurn();
				updateMediator.updateAll();
			}
			else
			{
				endTurn.setBackground(Color.RED);
			}
		});
		return endTurn;
	}

	private void showTranscriptButton()
	{
		transcriptToClipboard.setVisible(true);
	}

	private void hideTranscriptButton()
	{
		transcriptToClipboard.setVisible(false);
	}

	private JButton createButton(String buttonTxt)
	{
		JButton button = new JButton(buttonTxt);
		button.setBackground(NavigationPanel.BACKGROUND_BUTTON_COLOR);
		button.setFont(gallery.getFont(GameFonts.BUTTON_FONT));
		button.setBorder(new LineBorder(NavigationPanel.BOARDER_BUTTON_COLOR));
		button.setPreferredSize(new Dimension(
				gallery.scaleWidth(BUTTON_WIDTH),
				gallery.scaleHeight(BUTTON_HEIGHT)));
		button.setFocusPainted(false);
		button.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseEntered(MouseEvent e)
			{
				button.setBorder(new LineBorder(BOARDER_BUTTON_COLOR));
				button.setCursor(new Cursor(Cursor.HAND_CURSOR));
				button.setBackground(MOUSE_ENTERED_BUTTON_COLOR);
				button.setForeground(Color.WHITE);
			}

			@Override
			public void mouseExited(MouseEvent e)
			{
				button.setBorder(new LineBorder(NavigationPanel.BOARDER_BUTTON_COLOR));
				button.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
				button.setBackground(NavigationPanel.BACKGROUND_BUTTON_COLOR);
				button.setForeground(Color.BLACK);
			}
		});
		return button;
	}

	public void changeButtonClickability(boolean clickable)
	{
		this.buttonIsClickable = clickable;
	}

	@Override
	public void updateNavigationPanel()
	{
		if(matchController.isMatchOver())
		{
			showTranscriptButton();
		}
		else
		{
			hideTranscriptButton();
		}

		changeButtonClickability(matchController.currentPlayerIsHuman());

		revalidate();
		repaint();
	}

	@Override
	public void updateBoard()
	{
		// No children to update
	}

	@Override
	public void updateSouthPanel()
	{
		// No children to update
	}

	@Override
	public void updateScoreboard()
	{
		// No children to update
	}
}
