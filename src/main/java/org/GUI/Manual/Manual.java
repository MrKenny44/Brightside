package org.GUI.Manual;

import com.google.gson.*;
import com.google.gson.stream.JsonReader;
import org.GUI.Gallery;
import org.model.board.Coordinate;
import org.model.cards.Card;
import org.model.entities.Entity;
import org.saveload.CardAdapter;
import org.saveload.CoordinateAdapter;
import org.saveload.EntityAdapter;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Manual extends JDialog
{

    private static final Gson gson = new GsonBuilder()
            .enableComplexMapKeySerialization()
            .setPrettyPrinting()
            .registerTypeAdapter(Card.class, new CardAdapter())
            .registerTypeAdapter(Entity.class, new EntityAdapter())
            .registerTypeAdapter(Coordinate.class, new CoordinateAdapter())
            .create();

    private static final File manuelFile  = new File("src/main/resources/Manual.json");

    List<ManualElement> manualElements = new ArrayList<>();
    private final static int border = 5;

    public Manual(){
        this.setSize(new Dimension(1500, 700));
        this.setTitle("Spieleanleitung");
        BufferedImage image = Gallery.loadPicture(new File("src/main/resources/icons/Manual.png"));
        this.setIconImage(image);
        setup();
        this.pack();
        this.setSize(this.getWidth(), this.getHeight() -20);
        this.setVisible(true);
        this.setLocationRelativeTo(null);
    }

    private void setup()
    {
        JPanel scrollPanel = new JPanel();
        scrollPanel.setLayout(new BoxLayout(scrollPanel, BoxLayout.Y_AXIS));
        scrollPanel.setBorder(BorderFactory.createEmptyBorder(border,border,border,border));
        manualElements = getManuel();

        for(ManualElement me: manualElements)
        {
            scrollPanel.add(new ManualPanel(me.title, me.text, me.loadImages()));
        }


        JScrollPane jspPane = new JScrollPane(scrollPanel);
        jspPane.createVerticalScrollBar();
        jspPane.setVisible(true);
        JScrollBar vertical = jspPane.getVerticalScrollBar();
        vertical.setUnitIncrement(30);
        this.add(jspPane);

        SwingUtilities.invokeLater(() -> {
            vertical.setValue(vertical.getMinimum());
        });
    }

    private ManualElement deserialize(JsonElement jsonElement) {
        return gson.fromJson(jsonElement, ManualElement.class);
    }

    private List<ManualElement> getManuel()
    {
        List<ManualElement> manualElements = new ArrayList<>();

        try (JsonReader reader = new JsonReader(new FileReader(manuelFile))) {
            JsonElement jsonElement = JsonParser.parseReader(reader);
            JsonArray jsonArray = jsonElement.getAsJsonObject().getAsJsonArray("Anleitungsinhalt");
            for(JsonElement jm: jsonArray)
            {
                manualElements.add(deserialize(jm));
            }
        }catch (IOException ioException)
        {
            System.err.println(ioException.getMessage());
        }
        return manualElements;
    }
}
