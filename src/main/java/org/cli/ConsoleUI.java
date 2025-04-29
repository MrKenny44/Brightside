package org.cli;

import org.controller.MatchController;
import org.model.board.Coordinate;
import org.model.board.MeanRockSpawner;
import org.model.cards.Card;
import org.model.entities.Entity;
import org.model.entities.Mine;
import org.model.entities.Rock;
import org.model.entities.Ship;
import org.model.match.Setup;
import org.model.player.ClosedBot;
import org.model.player.ComputerPlayer;
import org.model.player.strategy.MaximizeGain;
import org.observer.MatchObserver;
import org.observer.NextStep;

import java.util.*;

public class ConsoleUI implements MatchObserver {

    MatchController controller;
    Scanner scanner;

    boolean running = true;
    NextStep nextStep;

    public ConsoleUI() {
        scanner = new Scanner(System.in);
        List<ComputerPlayer> players = new ArrayList<>();
        ComputerPlayer player1 = new ClosedBot(7, new MaximizeGain());
        players.add(player1);
        ComputerPlayer player2 = new ClosedBot(8, new MaximizeGain());
        players.add(player2);
        ComputerPlayer player3 = new ClosedBot(9, new MaximizeGain());
        players.add(player3);
        controller = new Setup()
                .withHumanPlayers(3)
                .withComputerPlayers(players)
                .withBoard(10,15)
                .withRockSpawner(new MeanRockSpawner())
                .build();
        controller.addObserver(this);
        controller.start();

    }

    public static void main(String[] args) {
        System.out.println("Game started");
        ConsoleUI ui = new ConsoleUI();
        while (ui.running) {
            switch (ui.nextStep) {
                case IDLE -> ui.takeNextAction();
                case CARD -> ui.takeNextCard();
                case COORD -> ui.takeNextCoord();
            }
            ui.running = !ui.controller.isGameOver();
        }
        System.out.println("Game ended");
    }

    private void takeNextCoord()
    {
        if(scanner.hasNext())
        {
            String coord = scanner.next();
            Set<String> possiblesAnnotations = getCoordinatesAsTranscriptAnnotation(controller.possibleTargets());
            if(possiblesAnnotations.contains(coord))
            {
                int lane = (char) (coord.charAt(0) - 65 + 1);
                int progress = Integer.parseInt(coord.substring(1));
                System.out.println(lane + " + " + progress);
                Coordinate c = new Coordinate(lane, progress);
                controller.setTarget(c);
            }
            else if(coord.equals("back"))
            {
                setNextStep(NextStep.IDLE);
                printIdleOpportunities();
            }
            else
            {
                System.err.println("Eingabe ungültig");
                printCoordNeeded();
            }
        }
    }

    private void takeNextAction()
    {
        if(scanner.hasNext())
        {
            String action = scanner.next();
            if(stringIsNumeric(action)) {
                switch (action) {
                    case "1":
                        setNextStep(NextStep.CARD);
                        printBoard();
                        printPlayerHand();
                        break;
                    case "2":
                        controller.endTurn();
                        break;
                    case "3":
                        controller.resetTurn();
                        break;
                    case "4":
                        running = false;
                        break;
                    default:
                        System.err.println("Es sind nur die Ziffern 1-4 gültig.");
                        printIdleOpportunities();
                        break;
                }
            }
            else
            {
                System.err.println("Es sind nur die Ziffern 1-4 gültig.");
                printIdleOpportunities();
            }
        }
    }

    private void takeNextCard()
    {
        //System.out.println("'back' - Andere Karte auswählen");
        if (scanner.hasNext())
        {
            String card = scanner.next();
            if(stringIsNumeric(card)) {
                int index = Integer.parseInt(card);
                if(cardIsInBound(index)) {
                    Card c = controller.currentHand().get(index);
                    controller.chooseCard(c);
                    if(controller.possibleTargets().isEmpty() && controller.requiredFields() > 0)
                    {
                        System.err.println("Karte kann nicht gespielt werden.");
                        printPlayerHand();
                    }
                }
                else
                {
                    System.err.println("Falsche Eingabe: " + card);
                    printBoard();
                    printPlayerHand();
                }
            }
            else if(card.equals("back"))
            {
                setNextStep(NextStep.IDLE);
                printIdleOpportunities();
            }
        }
    }

    @Override
    public void update(NextStep nextStep)
    {
        setNextStep(nextStep);
        System.out.println("==========================================================");
        if(!controller.getTranscript().isEmpty())
        {
            System.out.println("Zuletzt gespielter Spielzug: " + latestTranscriptInput());
        }
        System.out.print("Aktuell spielt ");
        System.out.println(currentPlayerAsString());
        System.out.println("Aktualisiertes Board:");
        printBoard();

        if(controller.currentPlayerIsHuman())
        {
            switch (nextStep) {
                case IDLE -> printIdleOpportunities();
                case CARD -> printPlayerHand();
                case COORD -> printCoordNeeded();
            }
        }
    }

    private void printBoard()
    {
        System.out.println(drawBoard());
    }


    private void printCoordNeeded() {
        int amount = controller.requiredFields() - controller.targetIndex();
        System.out.println("Es werden noch " + amount + " Koordinate(n) benötigt");
        System.out.println("Gib eine Koordinate nach dem folgendem Schema ein: G7 ");
        System.out.println("Folgende Koordinaten können für die gewählte Karte ausgewählt werden:");
        List<Coordinate> possibles = controller.possibleTargets();
        System.out.println(getCoordinatesAsTranscriptAnnotation(possibles));
    }

    private void printIdleOpportunities()
    {
        System.out.println("1 - Karte spielen");
        System.out.println("2 - Zug beenden");
        System.out.println("3 - Zug zurücksetzen");
        System.out.println("4 - Spiel beenden");
    }

    private void printPlayerHand()
    {
        System.out.println(currentPlayerAsString());
        System.out.println("Karte per Ziffer auswählen!");
        System.out.println(currentHandAsString());
        System.out.println("'back' - Zurück");
    }

    private String drawBoard()
    {
        StringBuilder board = new StringBuilder();
        board.append("\t  ");
        for (char i = 0; i < controller.getMatch().board().maxLane(); i++)
        {
            char c = (char) (65+i);
            board.append(" ").append(c).append(" ");
        }
        board.append("\n");
        board.append("\t  ");
        board.append("___".repeat(Math.max(0, controller.getMatch().board().maxLane())));
        board.append("\n");
        for (int i = controller.getMatch().board().maxProgress(); i >= 1; i--)
        {
            for (int j = 1; j <= controller.getMatch().board().maxLane(); j++)
            {
                if(j == 1)
                {
                    board.append(i).append("\t |");
                }
                Coordinate c = new Coordinate(j, i);
                if(controller.board().containsKey(c))
                {
                    Entity e = controller.board().get(c);
                    switch(e)
                    {
                        case Ship _:
                            int id = ((Ship) e).playerID();
                            board.append("S").append(id).append(" ");
                            break;
                        case Rock _:
                            board.append(" R");
                            board.append(" ");
                            break;
                        case Mine _:
                            board.append(" M");
                            board.append(" ");
                            break;
                        default:
                            throw new IllegalStateException("Unexpected value: " + e);
                    }
                }
                else
                {
                    board.append(" -");
                    board.append(" ");
                }
            }
            board.append("\n");
        }
        return board.toString();
    }

    private String calcSpace(int id, int maxIDLength)
    {
        int idLength = String.valueOf(id).length();
        int delta = maxIDLength - idLength;
        return " ".repeat(delta + 1);
    }


    private String currentPlayerAsString()
    {
        return "Spieler S" +
                controller.currentPlayer().getPlayerID() +
                "\n";
    }

    private String currentHandAsString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Handkarten:\n");
        for(int i = 0; i < controller.currentHand().size(); i++)
        {
            Card c = controller.currentHand().get(i);
            sb.append(c.getClass().getSimpleName()).append(" ").append("[").append(i).append("]").append("\n");
        }
        return sb.toString();
    }

    private String latestTranscriptInput()
    {
        String transcript = controller.getTranscript();
        String[] eachLine = transcript.split("\n");
        return eachLine[eachLine.length - 1];
    }

    private boolean stringIsNumeric(String str)
    {
        try {
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private void setNextStep(NextStep nextStep)
    {
        this.nextStep = nextStep;
    }

    private boolean cardIsInBound(int card)
    {
        return card >= 0 && card < controller.currentHand().size();
    }

    private Set<String> getCoordinatesAsTranscriptAnnotation(List<Coordinate> possibles)
    {
        Set<String> annotations = new HashSet<>();
        for (Coordinate c : possibles)
        {
            char lane = (char) (c.lane() + 65 - 1);
            String annotation =  lane + "" + c.progress();
            annotations.add(annotation);
        }
        return annotations;
    }

}
