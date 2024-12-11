package org.GUI.Manuel;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Manuel extends JDialog
{
    List<ManuelElement> manuelElements = new ArrayList<>();
    private final static int border = 5;

    public Manuel (){
        this.setSize(new Dimension(500, 400));
        this.setVisible(true);
        setup();
    }

    private void setup()
    {
        JPanel scrollPanel = new JPanel();
        scrollPanel.setLayout(new BoxLayout(scrollPanel, BoxLayout.Y_AXIS));
        scrollPanel.setBorder(BorderFactory.createEmptyBorder(border,border,border,border));
        manuelElements = getManuel();

        for(ManuelElement me: manuelElements)
        {
            scrollPanel.add(new ManuelPanel(me.title, me.pic, me.text));
        }


        JScrollPane jspPane = new JScrollPane(scrollPanel);
        jspPane.createVerticalScrollBar();
        jspPane.setVisible(true);
        this.add(jspPane);
    }

    private List<ManuelElement> getManuel()
    {
        List<ManuelElement> manuelElements = new ArrayList<>();

        for(int i = 0; i <= 10; i++){
            manuelElements.add(new ManuelElement("Test", "src/main/resources/waves/waves.png", "1 Abschleppen \n 1 Breitseite l \n 1 Breitseite r " +
                    "\n  1 Minen \n 1 Rammen \n 3 Steuern \n 1 Springen/Überholmanöver \n 1 Feld vor \n 2 Felder vor \n"));
        }
        return  manuelElements;
    }
}
