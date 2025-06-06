package org.gui.menu;

import org.gui.util.Gallery;
import org.gui.windowManager.WindowManager;
import javax.swing.*;
import java.awt.*;

import static org.gui.menu.LayoutUtils.gallery;
import static org.gui.util.GameFonts.MENU_FONT;

public class MenuPanel extends JPanel
{

    WindowManager windowManager;

    Gallery gallery;

    public MenuPanel(WindowManager windowManager)
    {
        this.windowManager = windowManager;
        gallery = Gallery.galleryInstance();
        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.setOpaque(false);

        LayoutUtils.addEmptyCellsVertical(this, 2);
        JPanel buttonPanel = configureButtons();
        LayoutUtils.packagePanelHorizontally(this,
            buttonPanel, 1,6);
        LayoutUtils.addEmptyCellsVertical(this, 1);

    }

    private JPanel configureButtons()
    {
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(12, 1));
        buttonPanel.setOpaque(false);

        LayoutUtils.addEmptyCellsVertical(buttonPanel, 5);

        JButton localButton = LayoutUtils.configureButton("Lokal spielen",
            _ -> windowManager.showMenu(MenuType.LOCAL),
            400,55,
            gallery.getFont(MENU_FONT));
        buttonPanel.add(localButton);

        LayoutUtils.addEmptyCellsVertical(buttonPanel, 1);

        JButton onlineButton = LayoutUtils.configureButton("Online spielen",
            _ -> windowManager.showMenu(MenuType.ONLINE),
            400,55,
            gallery.getFont(MENU_FONT));
        buttonPanel.add(onlineButton);

        LayoutUtils.addEmptyCellsVertical(buttonPanel, 1);

        JButton manualButton = LayoutUtils.configureButton("Spielanleitung",
            _ -> windowManager.showManuel(),
            400,55,
            gallery.getFont(MENU_FONT));
        buttonPanel.add(manualButton);

        LayoutUtils.addEmptyCellsVertical(buttonPanel, 1);

        JButton exitButton = LayoutUtils.configureButton("Beenden",
            _ -> System.exit(0),
            400,55,
            gallery.getFont(MENU_FONT));
        buttonPanel.add(exitButton);

        return buttonPanel;
    }



}
