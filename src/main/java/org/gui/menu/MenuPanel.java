package org.gui.menu;

import org.gui.windowManager.WindowManager;
import javax.swing.*;
import java.awt.*;
import static org.gui.menu.LayoutUtils.configureButton;

public class MenuPanel extends JPanel
{

    WindowManager windowManager;

    public MenuPanel(WindowManager windowManager)
    {
        this.windowManager = windowManager;
        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.setOpaque(false);

        LayoutUtils.addEmptyCellsVertical(this, 2);
        JPanel buttonPanel = configureButtons();
        LayoutUtils.packagePanelHorizontally(this, buttonPanel, 1,6);
        LayoutUtils.addEmptyCellsVertical(this, 1);

    }

    private JPanel configureButtons()
    {
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(12, 1));
        buttonPanel.setOpaque(false);

        LayoutUtils.addEmptyCellsVertical(buttonPanel, 5);

        JButton localButton = configureButton("Lokal spielen", e -> windowManager.showMenu(MenuType.LOCAL));
        buttonPanel.add(localButton);

        LayoutUtils.addEmptyCellsVertical(buttonPanel, 1);

        JButton onlineButton = configureButton("Online spielen", e -> windowManager.showMenu(MenuType.ONLINE));
        buttonPanel.add(onlineButton);

        LayoutUtils.addEmptyCellsVertical(buttonPanel, 1);

        JButton manualButton = configureButton("Spielanleitung", e -> windowManager.showManuel());
        buttonPanel.add(manualButton);

        LayoutUtils.addEmptyCellsVertical(buttonPanel, 1);

        JButton exitButton = configureButton("Beenden", e -> System.exit(0));
        buttonPanel.add(exitButton);

        return buttonPanel;
    }



}
