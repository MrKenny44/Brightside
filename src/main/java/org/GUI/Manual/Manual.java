package org.GUI.Manual;

import com.google.gson.*;
import com.google.gson.stream.JsonReader;
import org.model.Coordinate;
import org.model.cards.Card;
import org.model.entities.Entity;
import org.saveload.CardAdapter;
import org.saveload.CoordinateAdapter;
import org.saveload.EntityAdapter;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Manual extends JDialog
{

    private static final Gson gson = new GsonBuilder()
            .enableComplexMapKeySerialization()
            .setPrettyPrinting()
            .registerTypeAdapter(Card.class, new CardAdapter())
            .registerTypeAdapter(Entity.class, new EntityAdapter())
            .registerTypeAdapter(Coordinate.class, new CoordinateAdapter())
            .create();

    private static final File manuelFile  = new File("C:\\Projektgruppe\\brightside\\src\\main\\resources\\Manual.json");

    List<ManualElement> manualElements = new ArrayList<>();
    private final static int border = 5;

    public Manual(){
        this.setSize(new Dimension(1500, 800));
        setup();
        this.pack();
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
