package org.gui.menu;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import org.gui.util.Gallery;
import org.gui.util.GameFonts;
import org.gui.windowManager.WindowManager;
import org.model.board.*;
import org.model.match.Setup;
import org.model.player.ComputerPlayer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

import static org.gui.menu.LayoutUtils.gallery;
import static org.gui.util.GameFonts.MENU_FONT;


public class MatchConfigPanel extends JPanel
{
    private static final String BOT_FILE = "/computerplayers.json";
    final int maxLaneSize = 10;
    final int maxProgressSize = 25;
    HashMap<String, RockSpawner> rockSpawnerPossibilities;
    HashMap<String, List<String>> computerPlayerPossibilities;

    int lanes = Setup.minimumBoardLane;
    int progress = Setup.minimumBoardProgress;
    List<ComputerPlayer> computerPlayerList = new ArrayList<>();
    int playerAmount = 2;
    RockSpawner rockSpawner = new BalancedRockSpawner();
    boolean randomizedTurnOrder = false;


    JPanel boardSettingsPanel;

    JPanel cpuScrollerContentPanel;

    JSpinner playersSpinner;
    JPanel playerAmountPanel;
    JScrollPane scrollPane;
    JPanel settingsContainer;

    Gallery gallery = Gallery.galleryInstance();
    WindowManager windowManager;


    public MatchConfigPanel(WindowManager windowManager)
    {
        this.windowManager = windowManager;

        rockSpawnerPossibilities = new HashMap<>();
        rockSpawnerPossibilities.put("Zufällig", new RandomRockSpawner());
        rockSpawnerPossibilities.put("Fair", new BalancedRockSpawner());
        rockSpawnerPossibilities.put("Fies", new MeanRockSpawner());
        rockSpawnerPossibilities.put("Ohne Felsen", new InactiveRockSpawner());

        computerPlayerPossibilities = readAndCreateBotMap();

        this.setOpaque(false);
        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        LayoutUtils.addEmptyCellsVertical(this, 1);
        LayoutUtils.packagePanelHorizontally(this, boardSettingsPanel(), 4, 1);
        LayoutUtils.addEmptyCellsVertical(this, 1);
    }

    JPanel boardSettingsPanel()
    {
        // Haupt Container
        settingsContainer = new JPanel();
        settingsContainer.setLayout(new BorderLayout());
        settingsContainer.setBackground(new Color(213, 213, 213, 200));
        settingsContainer.setPreferredSize(new Dimension(gallery.scaleWidth(600), gallery.scaleHeight(800)));
        settingsContainer.setMaximumSize(new Dimension(gallery.scaleWidth(600), gallery.scaleHeight(800)));

        // North: Titel
        JPanel title = configureTitle();
        settingsContainer.add(title, BorderLayout.NORTH);

        // West, East: Spacing
        settingsContainer.add(Box.createRigidArea(new Dimension(10, 0)), BorderLayout.EAST);
        settingsContainer.add(Box.createRigidArea(new Dimension(10, 0)), BorderLayout.WEST);

        // South: Zurück + Starten Button
        JPanel buttonPanel = configureBackAndStartButton();
        settingsContainer.add(buttonPanel, BorderLayout.SOUTH);

        // Center: Spieleinstellungen
        boardSettingsPanel = new JPanel();
        boardSettingsPanel.setPreferredSize(new Dimension(gallery.scaleWidth(600), gallery.scaleHeight(800)));
        boardSettingsPanel.setOpaque(false);
        boardSettingsPanel.setLayout(new FlowLayout(FlowLayout.LEFT));

        // Spieler Container mit Scrollbar
        cpuScrollerContentPanel = new JPanel();
        cpuScrollerContentPanel.setLayout(new BoxLayout(cpuScrollerContentPanel, BoxLayout.Y_AXIS));

        // Lane + Progress
        JPanel laneSpinnerPanel = configureLaneSettings();
        JPanel progressSpinnerPanel = configureProgressSettings();

        boardSettingsPanel.add(laneSpinnerPanel);
        boardSettingsPanel.add(infoPanel(createJLabelText("Bestimme die Breite des Spielfelds.","Dieser Wert bestimmt die maximale Anzahl an Spieler:innen.")));
        boardSettingsPanel.add(progressSpinnerPanel);
        boardSettingsPanel.add(infoPanel(createJLabelText("Bestimme die Länge des Spielfelds.","Wie weit soll das Ziel entfernt sein?")));

        // RockSpawner
        JPanel rockSpawnerPanel = configureRockSpawningComboBox();
        boardSettingsPanel.add(rockSpawnerPanel);
        boardSettingsPanel.add(infoPanel(createJLabelText("Wenn ein Felsen getroffen wird, so erscheint dieser an einer anderen Stelle erneut.","Bestimme hier welche Strategie dafür verfolgt wird.")));

        // Turnorder
        JPanel randomizedTurnOrderPanel = configureRandomizedTurnOrderPanel();
        boardSettingsPanel.add(randomizedTurnOrderPanel);
        boardSettingsPanel.add(infoPanel(createJLabelText("Bestimme die Reihenfolge der Spieler:innen", "Entweder von oben nach unten oder zufällig gemischt.")));

        // Human Players
        playerAmountPanel = configureHumanPlayersSettings();
        boardSettingsPanel.add(playerAmountPanel);
        boardSettingsPanel.add(infoPanel(createJLabelText("Bestimme die Anzahl der menschlichen Mitspieler:innen.")));

        // Bot Players
        fillCPUScroller();
        scrollPane = configureCPUScrollPane();
        boardSettingsPanel.add(scrollPane);

        // Bot Information Button
        JButton botInformation = LayoutUtils.configureButton("Informationen über Computergegner", _ -> JOptionPane.showMessageDialog(
                cpuScrollerContentPanel,
                "Booooooooooooooots",
                "Bot-Informationen",
                JOptionPane.INFORMATION_MESSAGE
        ),570, 25, gallery.getFont(GameFonts.BUTTON_FONT) );
        boardSettingsPanel.add(botInformation);


        boardSettingsPanel.add(infoPanel(createJLabelText("Bestimme, welche Computergegner mitspielen sollen.", "BOTS WERDEN NOCH NICHT HINZUGEFÜGT.")));

        settingsContainer.add(boardSettingsPanel, BorderLayout.CENTER);
        return settingsContainer;
    }

    JPanel spinnerPanel(String label, JSpinner spinner)
    {
        JPanel spinnerPanel = new JPanel();
        spinnerPanel.setLayout(new GridLayout(1,2));
        spinnerPanel.setPreferredSize(new Dimension(gallery.scaleWidth(570), gallery.scaleHeight(40)));

        JLabel spinnerLabel = new JLabel(label);
        spinnerLabel.setFont(gallery.getFont(GameFonts.SCOREBOARD_FONT));
        spinnerPanel.add(spinnerLabel);

        makeUnmodifiable(spinner);
        spinnerPanel.add(spinner);
        return spinnerPanel;
    }

    void makeUnmodifiable(JSpinner spinner)
    {
        JComponent editor = spinner.getEditor();
        JFormattedTextField tf = ((JSpinner.DefaultEditor) editor).getTextField();
        tf.setEditable(false);
        tf.setFocusable(false);
        tf.setFont(gallery.getFont(GameFonts.SCOREBOARD_FONT));
    }

    JPanel configureHumanPlayersSettings()
    {
        createPlayersSpinner(2);
        return spinnerPanel(createJLabelText("Anzahl Mitspieler"), playersSpinner);
    }

    void createPlayersSpinner(int val)
    {
        playersSpinner = new JSpinner(new SpinnerNumberModel(val,
                0, lanes, 1));
        playersSpinner.addChangeListener(_ -> SwingUtilities.invokeLater(() -> {
            playerAmount = (int) playersSpinner.getValue();
            reOrganizeMaxShipCapacity();
        }));
        playersSpinner.setBorder(new LineBorder(new Color(0, 76, 108), 3));
        playersSpinner.setBackground(Color.WHITE);
        makeUnmodifiable(playersSpinner);
    }

    JPanel configureLaneSettings()
    {
        JSpinner laneSpinner = new JSpinner(new SpinnerNumberModel(Setup.minimumBoardLane,
                Setup.minimumBoardLane, maxLaneSize, 1));
        laneSpinner.setBackground(Color.WHITE);
        laneSpinner.addChangeListener(_ -> SwingUtilities.invokeLater(() -> {
            lanes = (int) laneSpinner.getValue();
            reOrganizeMaxShipCapacity();
        }));
        laneSpinner.setBorder(new LineBorder(new Color(0, 76, 108), 3));
        return spinnerPanel(createJLabelText("Spielfeldbreite"), laneSpinner);
    }

    void reOrganizeMaxShipCapacity()
    {
        updateMaxPlayers();
        cpuScrollerContentPanel.removeAll();
        fillCPUScroller();
        revalidate();
        repaint();
    }

    void updateMaxPlayers()
    {
        int prevVal = Math.min(lanes, (int)playersSpinner.getValue());
        //boardSettingsPanel.remove(playerAmountPanel);
        playerAmountPanel.remove(playersSpinner);
        createPlayersSpinner(prevVal);
        playerAmountPanel.add(playersSpinner);

        //playerAmountPanel = spinnerPanel("Anzahl Mitspieler", playersSpinner);
        //boardSettingsPanel.add(playerAmountPanel);
    }

    JPanel configureProgressSettings()
    {
        JSpinner progressSpinner = new JSpinner(new SpinnerNumberModel(Setup.minimumBoardProgress,
                Setup.minimumBoardProgress, maxProgressSize, 1));
        progressSpinner.addChangeListener(_ -> progress = (int) progressSpinner.getValue());
        progressSpinner.setBorder(new LineBorder(new Color(0, 76, 108), 3));
        return spinnerPanel(createJLabelText("Spielfeldlänge"), progressSpinner);
    }

    JPanel infoPanel(String infoText)
    {
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setPreferredSize(new Dimension(gallery.scaleWidth(570), gallery.scaleHeight(33)));
        JLabel infoLabel = new JLabel(infoText);
        infoLabel.setForeground(new Color(0, 76, 108));
        infoPanel.add(infoLabel);
        return infoPanel;
    }

    String createJLabelText(String... lines)
    {
        StringBuilder sb = new StringBuilder();
        sb.append("<html>");
        for (String line : lines)
        {
            sb.append("&nbsp;").append(line).append("<br>");
        }
        sb.append("</html>");
        return sb.toString();
    }

    JComboBox<String> comboBox(String[] labels)
    {
        JComboBox<String> comboBox = new JComboBox<>(labels);
        comboBox.setFont(gallery.getFont(GameFonts.SCOREBOARD_FONT));
        comboBox.setFocusable(false);
        comboBox.setBorder(new LineBorder(new Color(0, 76, 108), 2));
        return comboBox;
    }

    JPanel configureRockSpawningComboBox()
    {
        JPanel comboBoxPanel = new JPanel();
        comboBoxPanel.setLayout(new GridLayout(1,2));
        comboBoxPanel.setPreferredSize(new Dimension(gallery.scaleWidth(570), gallery.scaleHeight(40)));
        JLabel comboBoxLabel = new JLabel(createJLabelText("Felsenspawner"));
        comboBoxLabel.setFont(gallery.getFont(GameFonts.SCOREBOARD_FONT));
        comboBoxPanel.add(comboBoxLabel);

        String[] rockspawnerDisplayNames = rockSpawnerPossibilities.keySet().toArray(new String[0]);
        JComboBox<String> comboBox = comboBox(rockspawnerDisplayNames);
        comboBox.setSelectedItem(rockspawnerDisplayNames[1]);
        comboBox.addActionListener( _ -> {
            String choice = (String) comboBox.getSelectedItem();
            rockSpawner = rockSpawnerPossibilities.get(choice);
        });
        comboBox.setFont(gallery.getFont(GameFonts.SCOREBOARD_FONT));
        comboBoxPanel.add(comboBox);
        return comboBoxPanel;
    }

    JPanel configureRandomizedTurnOrderPanel()
    {
        JPanel comboBoxPanel = new JPanel();
        comboBoxPanel.setLayout(new GridLayout(1,2));
        comboBoxPanel.setPreferredSize(new Dimension(gallery.scaleWidth(570), gallery.scaleHeight(40)));
        JLabel comboBoxLabel = new JLabel(createJLabelText("Zugreihenfolge"));
        comboBoxLabel.setFont(gallery.getFont(GameFonts.SCOREBOARD_FONT));
        comboBoxPanel.add(comboBoxLabel);

        String[] possibilities = new String[] {"Linear", "Zufällig"};
        JComboBox<String> comboBox = comboBox(possibilities);
        comboBox.addActionListener( _ -> {
            String choice = (String) comboBox.getSelectedItem();
            randomizedTurnOrder = !choice.equals("Linear");
        });
        comboBox.setFont(gallery.getFont(GameFonts.SCOREBOARD_FONT));
        comboBoxPanel.add(comboBox);
        return comboBoxPanel;
    }



    JPanel cpuRow(int playerIndex)
    {
        // Computerspieler Container
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.LEFT));
        panel.setPreferredSize(new Dimension(gallery.scaleWidth(570), gallery.scaleHeight(40)));

        // Name
        JLabel label = new JLabel("Computergegner " + playerIndex);
        label.setFont(gallery.getFont(GameFonts.SCOREBOARD_FONT));
        panel.add(label);

        // BotTyp-ComboBox
        String[] cpuPossibilities = computerPlayerPossibilities.keySet().toArray(new String[0]);
        JComboBox<String> cpuTypeComboBox = new JComboBox<>(cpuPossibilities);
        panel.add(cpuTypeComboBox);

        // ComboBox ActionListener
        cpuTypeComboBox.addActionListener(_ ->
        {
            String choice = (String) cpuTypeComboBox.getSelectedItem();
        });
        return panel;
    }


    public void startGame()
    {
        this.windowManager.gameSettings(
                this.playerAmount,
                this.lanes,
                this.progress,
                this.randomizedTurnOrder,
                this.rockSpawner,
                this.computerPlayerList);
        this.windowManager.showMatch();
        this.windowManager.closeGameSettings();
    }

    private HashMap<String, List<String>> readAndCreateBotMap()
    {
        HashMap<String, List<String>> botMap = new HashMap<>();
        try
                (
                        InputStream inputStream = getClass().getResourceAsStream(BOT_FILE);
                        JsonReader reader
                                = new JsonReader(
                                new InputStreamReader(
                                        Objects.requireNonNull(inputStream),
                                        StandardCharsets.UTF_8));
                )
        {
            JsonElement jsonElement = JsonParser.parseReader(reader);
            JsonArray players = jsonElement.getAsJsonObject().getAsJsonArray("computerplayers");
            for (JsonElement playerElement : players)
            {
                String name = playerElement.getAsJsonObject().get("displayName").getAsString();
                String botType = playerElement.getAsJsonObject().get("botType").getAsString();
                String strategy = playerElement.getAsJsonObject().get("strategy").getAsString();
                String description = playerElement.getAsJsonObject().get("strategyDescription").getAsString();
                botMap.put(name, List.of(botType, strategy, description));
            }
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
        return botMap;
    }

    void fillCPUScroller()
    {
        int amount = lanes - playerAmount;
        for (int i = 1; i <= amount; i++)
        {
            cpuScrollerContentPanel.add(cpuRow(i));
        }
        if (amount == 0)
        {
            JLabel info = new JLabel(createJLabelText("Alle Plätze belegt.","Keine Computergegner auswählbar!"));
            info.setFont(gallery.getFont(GameFonts.SCOREBOARD_FONT));
            cpuScrollerContentPanel.add(info);
        }

    }

    JScrollPane configureCPUScrollPane()
    {
        JScrollPane scrollPane = new JScrollPane(cpuScrollerContentPanel);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setPreferredSize(new Dimension(gallery.scaleWidth(570), gallery.scaleHeight(150)));
        scrollPane.setMaximumSize(new Dimension(gallery.scaleWidth(570), gallery.scaleHeight(150)));
        scrollPane.setBorder(new EmptyBorder(0, 0, 0, 0));
        return scrollPane;
    }

    JPanel configureTitle()
    {
        JPanel title = new JPanel();
        title.setLayout(new FlowLayout(FlowLayout.CENTER));
        title.setOpaque(false);
        JLabel titleLabel = new JLabel("Match-Einstellungen");
        titleLabel.setFont(gallery.getFont(GameFonts.MENU_FONT));
        title.add(titleLabel);
        return title;
    }

    JPanel configureBackAndStartButton()
    {
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER));

        JButton back = LayoutUtils.configureButton("Zurück", _ -> windowManager.showMenu(MenuType.LOCAL), 180, 55, gallery.getFont(MENU_FONT));
        JButton start = LayoutUtils.configureButton("Starten", _ -> {
            if (playerAmount + computerPlayerList.size() < 2)
            {
                JOptionPane.showMessageDialog(
                        this,
                        "Es müssen mindestens 2 Spieler (CPU oder Mensch) ausgewählt sein.",
                        "Fehler bei der Konfiguration",
                        JOptionPane.ERROR_MESSAGE
                );
            } else
            {
                startGame();
            }
        },180, 55, gallery.getFont(MENU_FONT));
        buttonPanel.add(back);
        LayoutUtils.addEmptyCellsHorizontal(buttonPanel, 1);
        buttonPanel.add(start);
        buttonPanel.setOpaque(false);
        return buttonPanel;
    }



}
