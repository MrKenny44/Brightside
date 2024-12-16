package org.GUI.Manual;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Manual extends JDialog
{
    List<ManualElement> manualElements = new ArrayList<>();
    private final static int border = 5;

    public Manual(){
        this.setSize(new Dimension(500, 400));
        this.setVisible(true);
        setup();
    }

    private void setup()
    {
        JPanel scrollPanel = new JPanel();
        scrollPanel.setLayout(new BoxLayout(scrollPanel, BoxLayout.Y_AXIS));
        scrollPanel.setBorder(BorderFactory.createEmptyBorder(border,border,border,border));
        manualElements = getManuel();

        for(ManualElement me: manualElements)
        {
            scrollPanel.add(new ManualPanel(me.title, me.pic, me.text));
        }


        JScrollPane jspPane = new JScrollPane(scrollPanel);
        jspPane.createVerticalScrollBar();
        jspPane.setVisible(true);
        this.add(jspPane);
    }

    private List<ManualElement> getManuel()
    {
        List<ManualElement> manualElements = new ArrayList<>();

        for(int i = 0; i <= 10; i++){
            manualElements.add(new ManualElement("Test", "src/main/resources/waves/waves.png", """
                    1 Abschleppen\s
                     1 Breitseite l\s
                     1 Breitseite r \
                    
                      1 Minen\s
                     1 Rammen\s
                     3 Steuern\s
                     1 Springen/Überholmanöver\s
                     1 Feld vor\s
                     2 Felder vor\s
                    """));
        }
        return manualElements;
    }
}
