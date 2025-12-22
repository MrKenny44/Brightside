package org.gui.menu;

import org.gui.assets.Gallery;
import org.gui.assets.Layout;
import org.gui.windowing.WindowManager;
import javax.swing.*;
import java.awt.*;

import static org.gui.assets.GameFonts.MENU_FONT;

public class MenuPanel extends JPanel
{

    transient WindowManager windowManager;

    transient Gallery gallery;

    public MenuPanel(WindowManager windowManager)
    {
        this.windowManager = windowManager;
        gallery = Gallery.galleryInstance();
        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.setOpaque(false);

        Layout.addEmptyCellsVertical(this, 2);
        JPanel buttonPanel = configureButtons();
        Layout.packagePanelHorizontally(this,
            buttonPanel, 1,6);
        Layout.addEmptyCellsVertical(this, 1);

    }

    private JPanel configureButtons()
    {
        JPanel buttonPanel = new JPanel();
        //TODO: Sobald der Testbutton rausfliegt wieder auf 12, 1 ändern
        buttonPanel.setLayout(new GridLayout(14, 1));
        buttonPanel.setOpaque(false);

        Layout.addEmptyCellsVertical(buttonPanel, 5);

        JButton localButton = Layout.configureButton("Lokal spielen",
            _ -> windowManager.showMenu(MenuType.LOCAL),
            400,55,
            gallery.getFont(MENU_FONT));
        buttonPanel.add(localButton);

        //TODO: Sobald der Testbutton rausfliegt mit löschen
        Layout.addEmptyCellsVertical(buttonPanel, 1);

        JButton testButton = Layout.configureButton("Test",
            _ -> windowManager.showMenu(MenuType.LOBBY),
            400,55,
            gallery.getFont(MENU_FONT));
        buttonPanel.add(testButton);

        Layout.addEmptyCellsVertical(buttonPanel, 1);

        JButton onlineButton = Layout.configureButton("Online spielen",
            _ -> windowManager.showMenu(MenuType.ONLINE_SWITCH),
            400,55,
            gallery.getFont(MENU_FONT));
        buttonPanel.add(onlineButton);

        Layout.addEmptyCellsVertical(buttonPanel, 1);

        JButton manualButton = Layout.configureButton("Spielanleitung",
            _ -> windowManager.showManual(),
            400,55,
            gallery.getFont(MENU_FONT));
        buttonPanel.add(manualButton);

        Layout.addEmptyCellsVertical(buttonPanel, 1);

        JButton exitButton = Layout.configureButton("Beenden",
            _ -> System.exit(0),
            400,55,
            gallery.getFont(MENU_FONT));
        buttonPanel.add(exitButton);

        return buttonPanel;
    }



}
