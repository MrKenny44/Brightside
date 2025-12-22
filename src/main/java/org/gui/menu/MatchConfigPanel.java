package org.gui.menu;

import org.controller.MatchController;
import org.gui.assets.Gallery;
import org.gui.assets.GameFonts;
import org.gui.assets.Layout;
import org.bot_config.BotConfigElement;
import org.bot_config.BotConfigLoader;
import org.gui.windowing.WindowManager;
import org.model.board.*;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.player.ComputerPlayer;
import org.model.player.HumanPlayer;
import org.online.HostMatch;
import org.online.Lobby;
import org.online.rawnetwork.Connection;
import org.online.rawnetwork.ConnectionListener;
import org.online.rawnetwork.FaultyConnection;
import org.online.rawnetwork.SocketConnection;
import org.saveload.AutoSave;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;
import java.util.List;

import static org.gui.assets.GameFonts.MENU_FONT;
import static org.gui.assets.Layout.*;

public class MatchConfigPanel extends JPanel
{
    private static final int MAX_LANE_SIZE = Setup.MAXIMUM_BOARD_LANE;
    private static final int MAX_PROGRESS_SIZE = Setup.MAXIMUM_BOARD_PROGRESS;
    private final transient  HashMap<String, RockSpawner> rockSpawnerPossibilities;
    private transient List<BotConfigElement> botConfigurations;
    private List<JComboBox<String>> selectedCPUValues = new ArrayList<>();

    private int lanes = Setup.MINIMUM_BOARD_LANE;
    private int progress = Setup.MINIMUM_BOARD_PROGRESS;
    private int playerAmount = Setup.MINIMUM_PLAYER_AMOUNT;
    private final List<ComputerPlayer> computerPlayerList = new ArrayList<>();
    private transient RockSpawner rockSpawner = new BalancedRockSpawner();
    private boolean randomizedTurnOrder = false;
    private final boolean isHostedOnline;

    private JPanel boardSettingsPanel;
    private JPanel cpuScrollerContentPanel;
    private JSpinner playersSpinner;
    private JPanel playerAmountPanel;
    private JPanel settingsContainer;

    private final Random randomGenerator = new Random();
    private final transient Gallery gallery = Gallery.galleryInstance();
    private final transient WindowManager windowManager;


    private final Dimension containerDimension
            = new Dimension(gallery.scaleWidth(620), gallery.scaleHeight(1000));
    private final int panelWidth = gallery.scaleWidth(570);
    private final Component leftRightBorder
            = Box.createRigidArea(new Dimension(gallery.scaleWidth(20), 0));

    public MatchConfigPanel(WindowManager windowManager, boolean isHostedOnline)
    {
        this.windowManager = windowManager;
        this.isHostedOnline = isHostedOnline;

        rockSpawnerPossibilities = new HashMap<>();
        rockSpawnerPossibilities.put("Zufällig", new RandomRockSpawner());
        rockSpawnerPossibilities.put("Fair", new BalancedRockSpawner());
        rockSpawnerPossibilities.put("Fies", new MeanRockSpawner());
        rockSpawnerPossibilities.put("Ohne Felsen", new InactiveRockSpawner());

        createBotConfig();

        this.setOpaque(false);
        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        Layout.addEmptyCellsVertical(this, 1);
		//Menü-Panel Platzierung
        Layout.packagePanelHorizontally(this, settingsContent(),
                4, 1);
        Layout.addEmptyCellsVertical(this, 1);
    }

    JPanel settingsContent()
    {
        JPanel containerForAlignment = new JPanel(new FlowLayout(FlowLayout.CENTER));
        containerForAlignment.setOpaque(false);

        // Haupt Container
        setUpSettingsContainer();

        // North East South West
        setUpNorthEastSouthWest();

        // Center: Spieleinstellungen
        boardSettingsPanel = new JPanel();
        boardSettingsPanel.setOpaque(false);
        boardSettingsPanel.setLayout(new FlowLayout(FlowLayout.LEFT));

        // Spieler Container mit Scrollbar
        cpuScrollerContentPanel = new JPanel();
        cpuScrollerContentPanel.setLayout(new GridLayout(MAX_LANE_SIZE,1));

        // Lane + Progress
        JPanel laneSpinnerPanel = configureLaneSettings();
        JPanel progressSpinnerPanel = configureProgressSettings();

        boardSettingsPanel.add(laneSpinnerPanel);
        boardSettingsPanel.add(infoPanel(
                createJLabelText("Bestimme die Breite des Spielfelds.",
                        "Dieser Wert bestimmt die maximale Anzahl an Spieler:innen.")));
        boardSettingsPanel.add(progressSpinnerPanel);
        boardSettingsPanel.add(infoPanel(
                createJLabelText("Bestimme die Länge des Spielfelds.",
                        "Wie weit soll das Ziel entfernt sein?")));

        // RockSpawner
        JPanel rockSpawnerPanel = configureRockSpawningComboBox();
        boardSettingsPanel.add(rockSpawnerPanel);
        boardSettingsPanel.add(infoPanel(
                createJLabelText(
                        "Wenn ein Felsen getroffen wird, "
                                + "so erscheint dieser an einer anderen Stelle erneut.",
                        "Bestimme hier welche Strategie dafür verfolgt wird.")));

        // Turnorder
        JPanel randomizedTurnOrderPanel = configureRandomizedTurnOrderPanel();
        boardSettingsPanel.add(randomizedTurnOrderPanel);
        boardSettingsPanel.add(infoPanel(
                createJLabelText("Bestimme die Reihenfolge der Spieler:innen",
                        "Entweder von oben nach unten oder zufällig gemischt.")));

        // Human Players
        playerAmountPanel = configureHumanPlayersSettings();
        boardSettingsPanel.add(playerAmountPanel);
        boardSettingsPanel.add(infoPanel(
                createJLabelText("Bestimme die Anzahl der menschlichen Mitspieler:innen.")));

        // Bot Players
        setUpBotSegment();

        settingsContainer.add(boardSettingsPanel, BorderLayout.CENTER);
        containerForAlignment.add(settingsContainer);
        return containerForAlignment;
    }

    void setUpSettingsContainer()
    {
        settingsContainer = new JPanel();
        settingsContainer.setLayout(new BorderLayout());
        settingsContainer.setBackground(Gallery.TRANSPARENT_GREY);
        settingsContainer.setPreferredSize(containerDimension);
        settingsContainer.setMaximumSize(containerDimension);
    }

    void setUpNorthEastSouthWest()
    {
        // North: Titel
        JPanel title = configureTitle();
        settingsContainer.add(title, BorderLayout.NORTH);

        // West, East: Spacing
        settingsContainer.add(leftRightBorder, BorderLayout.EAST);
        settingsContainer.add(leftRightBorder, BorderLayout.WEST);

        // South: Zurück + Starten Button
        JPanel buttonPanel = configureBackAndStartButton();
        settingsContainer.add(buttonPanel, BorderLayout.SOUTH);
    }

    JPanel configureBackAndStartButton()
    {
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER));

        JButton backButton = Layout.configureButton(
                "Zurück", _ -> windowManager.showMenu(MenuType.ONLINE_SWITCH),
                180, 55, gallery.getFont(MENU_FONT));
        JButton start = Layout.configureButton("Starten",
                _ ->
                {
                    setupCPUPlayers();
                    if (playerAmount + computerPlayerList.size() < Setup.MINIMUM_PLAYER_AMOUNT)
                    {
                        computerPlayerList.clear();
                        JOptionPane.showMessageDialog(
                                this,
                                "Es müssen mindestens 2 Spieler (CPU oder Mensch) ausgewählt sein.",
                                "Fehler bei der Konfiguration",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                    else
                    {

                        startGame();
                    }
                },
                180, 55, gallery.getFont(MENU_FONT));
        buttonPanel.add(backButton);
        Layout.addEmptyCellsHorizontal(buttonPanel, 1);
        buttonPanel.add(start);
        buttonPanel.setOpaque(false);
        return buttonPanel;
    }

    JPanel configureLaneSettings()
    {
        JSpinner laneSpinner = new JSpinner(new SpinnerNumberModel(Setup.MINIMUM_BOARD_LANE,
                Setup.MINIMUM_BOARD_LANE, MAX_LANE_SIZE, 1));
        laneSpinner.setBackground(Color.WHITE);
        laneSpinner.addChangeListener(_ -> SwingUtilities.invokeLater(() ->
        {
            lanes = (int) laneSpinner.getValue();
            reOrganizeMaxShipCapacity();
        }));
        laneSpinner.setBorder(new LineBorder(Gallery.SIGNATURE_BLUE, 3));
        return spinnerPanel(createJLabelText("Spielfeldbreite"), laneSpinner);
    }

    JPanel configureProgressSettings()
    {
        JSpinner progressSpinner = new JSpinner(new SpinnerNumberModel(Setup.MINIMUM_BOARD_PROGRESS,
                Setup.MINIMUM_BOARD_PROGRESS, MAX_PROGRESS_SIZE, 1));
        progressSpinner.addChangeListener(
                _ -> progress = (int) progressSpinner.getValue());
        progressSpinner.setBorder(new LineBorder(Gallery.SIGNATURE_BLUE, 3));
        return spinnerPanel(createJLabelText("Spielfeldlänge"), progressSpinner);
    }

    void setUpBotSegment()
    {
        // Bot Players
        fillCPUScroller();
        JScrollPane scrollPane = configureCPUScrollPane();
        boardSettingsPanel.add(scrollPane);

        // Bot Information Button
        JButton botInformation = Layout.configureButton(
                "Informationen über Computergegner",
                _ -> createAndShowBotInfo(),
                570,
                25,
                gallery.getFont(GameFonts.BUTTON_FONT) );
        boardSettingsPanel.add(botInformation);

        boardSettingsPanel.add(infoPanel(
                createJLabelText("Bestimme, welche Computergegner mitspielen sollen.")));
    }

    JPanel configureHumanPlayersSettings()
    {
        createPlayersSpinner(Setup.MINIMUM_PLAYER_AMOUNT);
        return spinnerPanel(createJLabelText("Anzahl Mitspieler"), playersSpinner);
    }

    void createPlayersSpinner(int val)
    {
        playersSpinner = new JSpinner(new SpinnerNumberModel(val,
                0, lanes, 1));
        playersSpinner.addChangeListener(_ -> SwingUtilities.invokeLater(() ->
        {
            playerAmount = (int) playersSpinner.getValue();
            reOrganizeMaxShipCapacity();
        }));
        playersSpinner.setBorder(new LineBorder(Gallery.SIGNATURE_BLUE, 3));
        playersSpinner.setBackground(Color.WHITE);
        makeUnmodifiable(playersSpinner);
    }

    JPanel spinnerPanel(String label, JSpinner spinner)
    {
        JPanel spinnerPanel = new JPanel();
        spinnerPanel.setLayout(new GridLayout(1,2));
        spinnerPanel.setPreferredSize(
                new Dimension(panelWidth, gallery.scaleHeight(40)));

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
        playerAmountPanel.remove(playersSpinner);
        createPlayersSpinner(prevVal);
        playerAmountPanel.add(playersSpinner);
    }

    JPanel configureRockSpawningComboBox()
    {
        JPanel comboBoxPanel = new JPanel();
        comboBoxPanel.setLayout(new GridLayout(1,2));
        comboBoxPanel.setPreferredSize(
                new Dimension(panelWidth, gallery.scaleHeight(40)));
        JLabel comboBoxLabel = new JLabel(createJLabelText("Felsenspawner"));
        comboBoxLabel.setFont(gallery.getFont(GameFonts.SCOREBOARD_FONT));
        comboBoxPanel.add(comboBoxLabel);

        String[] rockspawnerDisplayNames = rockSpawnerPossibilities.keySet().toArray(new String[0]);
        JComboBox<String> comboBox = comboBox(rockspawnerDisplayNames);
        comboBox.setSelectedItem(rockspawnerDisplayNames[1]);
        comboBox.addActionListener( _ ->
        {
            String choice = (String) comboBox.getSelectedItem();
            rockSpawner = rockSpawnerPossibilities.get(choice);
        });
        comboBox.setFont(gallery.getFont(GameFonts.SCOREBOARD_FONT));
        comboBoxPanel.add(comboBox);
        return comboBoxPanel;
    }

    JComboBox<String> comboBox(String[] labels)
    {
        JComboBox<String> comboBox = new JComboBox<>(labels);
        comboBox.setFont(gallery.getFont(GameFonts.SCOREBOARD_FONT));
        comboBox.setFocusable(false);
        comboBox.setBorder(new LineBorder(Gallery.SIGNATURE_BLUE, 2));
        return comboBox;
    }

    JPanel configureRandomizedTurnOrderPanel()
    {
        JPanel comboBoxPanel = new JPanel();
        comboBoxPanel.setLayout(new GridLayout(1,2));
        comboBoxPanel.setPreferredSize(
                new Dimension(panelWidth, gallery.scaleHeight(40)));
        JLabel comboBoxLabel = new JLabel(createJLabelText("Zugreihenfolge"));
        comboBoxLabel.setFont(gallery.getFont(GameFonts.SCOREBOARD_FONT));
        comboBoxPanel.add(comboBoxLabel);

        String[] possibilities = new String[]{"Linear", "Zufällig"};
        JComboBox<String> comboBox = comboBox(possibilities);
        comboBox.addActionListener( _ ->
        {
            Optional<String> choice = Optional.ofNullable((String) comboBox.getSelectedItem());
            randomizedTurnOrder = !choice.orElseThrow().equals("Linear");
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
        panel.setPreferredSize(new Dimension(panelWidth, gallery.scaleHeight(40)));

        // Name
        JLabel label = new JLabel("Computergegner " + playerIndex);
        label.setFont(gallery.getFont(GameFonts.SCOREBOARD_FONT));
        panel.add(label);

        // BotTyp-ComboBox
        String[] cpuPossibilities = botNames();
        JComboBox<String> cpuTypeComboBox = new JComboBox<>(cpuPossibilities);
        panel.add(cpuTypeComboBox);
        selectedCPUValues.add(cpuTypeComboBox);
        return panel;
    }

    private void createBotConfig()
    {
        BotConfigLoader configLoader = new BotConfigLoader();
        this.botConfigurations = configLoader.elements();
    }

    private String[] botNames()
    {
        String[] botNames = new String[botConfigurations.size()+2];
        botNames[0] = "<html><font color='gray'><b>nicht ausgewählt</b></font></html>";
        botNames[1] = "<html><font color='#004C6CFF'><b>zufällig</b></font></html>";
        for (int i = 0; i < botConfigurations.size(); i++)
        {
            botNames[i+2] = botConfigurations.get(i).displayName();
        }
        return botNames;
    }

    void fillCPUScroller()
    {
        int amount = lanes - playerAmount;
        selectedCPUValues = new ArrayList<>();
        for (int i = 1; i <= amount; i++)
        {
            cpuScrollerContentPanel.add(cpuRow(i));
        }

        if (amount == 0)
        {
            JLabel info = new JLabel(
                    createJLabelText("Alle Plätze belegt.",
                            "Keine Computergegner auswählbar!"));
            info.setFont(gallery.getFont(GameFonts.SCOREBOARD_FONT));
            cpuScrollerContentPanel.add(info);
        }

    }

    JScrollPane configureCPUScrollPane()
    {
        JScrollPane scrollPane = new JScrollPane(cpuScrollerContentPanel);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setPreferredSize(
                new Dimension(panelWidth, gallery.scaleHeight(300)));
        scrollPane.setMaximumSize(new Dimension(panelWidth, gallery.scaleHeight(300)));
        scrollPane.setBorder(new EmptyBorder(0, 0, 0, 0));
        return scrollPane;
    }

    private void createAndShowBotInfo()
    {
        BotInfoDialog dialog = new BotInfoDialog(botConfigurations);
        dialog.showDialog();
    }

    private void setupCPUPlayers()
    {
        for (JComboBox<String> comboBox : selectedCPUValues)
        {
            int selected = comboBox.getSelectedIndex();
            if(selected == 1) // wenn zufällig
            {
                int random = randomGenerator.nextInt(botConfigurations.size())+2;
                comboBox.setSelectedIndex(random);
                selected = random;
            }
            if (selected !=0)
            {
                String botName = Objects.requireNonNull(comboBox.getSelectedItem()).toString();
                BotConfigElement element = botConfigurations.get(findBotByName(botName));
                ComputerPlayer computerPlayer = element.createComputerPlayer();
                computerPlayerList.add(computerPlayer);
            }
        }
    }

    private int findBotByName(String name)
    {
        for (BotConfigElement element : botConfigurations)
        {
            if (element.displayName().equals(name))
            {
                return botConfigurations.indexOf(element);
            }
        }
        return -1;
    }

    JPanel infoPanel(String infoText)
    {
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setPreferredSize(new Dimension(panelWidth, gallery.scaleHeight(33)));
        JLabel infoLabel = new JLabel(infoText);
        infoLabel.setForeground(Gallery.SIGNATURE_BLUE);
        infoLabel.setFont(gallery.getFont(GameFonts.INFO_FONT));
        infoPanel.add(infoLabel);
        return infoPanel;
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

    private void startGame()
    {

		MatchController controller = isHostedOnline
			? starteOnlineGame()
			: starteOfflineGame();


        this.windowManager.startNewGame(controller);
    }

	private MatchController starteOnlineGame()
	{
		//Alle menschlichen Spieler minus Host
		int onlinePlayerAmount = playerAmount -1;
		Map<HumanPlayer, Connection> playerToConnections;

		try(Lobby lobby = new Lobby(onlinePlayerAmount))
		{
			System.out.println(lobby.port());
			playerToConnections = lobby.awaitAllPlayers();
		}
		catch(FaultyConnection e)
		{
			e.printStackTrace();
			throw new RuntimeException(e);
		}

		List<HumanPlayer> players = new ArrayList<>(playerToConnections.keySet());
		HumanPlayer host = new HumanPlayer(players.size()+1);
		players.add(host);

		Match match = new Setup()
			.withBoard(this.lanes, this.progress)
			.withHumanPlayers(players)
			.withComputerPlayers(this.computerPlayerList)
			.withRockSpawner(this.rockSpawner)
			.withTurnOrderKeptTopToBottom(!this.randomizedTurnOrder)
			.build();

		HostMatch hostMatch = new HostMatch(match, host.getPlayerID());

		try
		{
			for (var entry : playerToConnections.entrySet())
			{
				Connection connection = entry.getValue();
				int playerid = entry.getKey().getPlayerID();
				hostMatch.connectToClient(playerid, connection);
			}
		}
		catch(FaultyConnection e)
		{
			e.printStackTrace();
		}

		return new MatchController(hostMatch, new AutoSave());
	}

	private MatchController starteOfflineGame()
	{
		Match match = new Setup()
			.withBoard(this.lanes, this.progress)
			.withHumanPlayers(this.playerAmount)
			.withComputerPlayers(this.computerPlayerList)
			.withRockSpawner(this.rockSpawner)
			.withTurnOrderKeptTopToBottom(!this.randomizedTurnOrder)
			.build();


		return new MatchController(match, new AutoSave());
	}


	@Deprecated
	private HostMatch onlineMatch(Match match)
    {
        try
        {
            ServerSocket serverSocket = new ServerSocket(0);
            System.out.println(serverSocket.getLocalPort());
            Socket socket = serverSocket.accept();
            HostMatch host = new HostMatch(match, 1);
            host.connectToClient(2,
                new ConnectionListener(new SocketConnection(socket)));

            return host;
        }
        catch(Exception e)
        {
            e.printStackTrace();
            return null;
        }
    }
}
