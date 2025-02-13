package org.GUI.windowManager;

import org.GUI.Manual.Manual;
import org.GUI.match.MatchFrame;
import org.GUI.match.saveSlots.SaveSlotsDialog;
import org.GUI.menu.MenuFrame;
import org.GUI.menu.Settings;
import org.GUI.menu.loadSlots.LoadSlotsDialog;
import org.controller.MatchController;
import org.controller.MenuController;
import org.model.matchConfig.Setup;
import org.saveload.FileSave;
import org.saveload.SlotSave;
import javax.swing.*;
import java.awt.*;
import java.io.File;


public class WindowManager {
    MenuController menuController;
    MatchController controller;
    MenuFrame menuFrame = null;
    MatchFrame matchFrame = null;
    SlotSave slotSave;

    Integer playerAmount = 2;
    Integer maxLane = 5;
    Integer maxProgress = 8;

    final int windowWidth = Math.min(1200, Toolkit.getDefaultToolkit().getScreenSize().width);
    final int windowHeight = Math.min(800, Toolkit.getDefaultToolkit().getScreenSize().height);

    JDialog saveSlotsDialog;
    JDialog loadSlotsDialog;
    JDialog manualDialog;
    JDialog settings;


    public WindowManager(){

        this.slotSave = new SlotSave();
        menuController = new MenuController();
    }

    public static void main(String[] args)
    {
        WindowManager win = new WindowManager();
        win.showMenue();
    }

    private void createMenue(){
        MenuFrame menuFrame = new MenuFrame(this);
        this.menuFrame = menuFrame;
        menuFrame.setSize(1200,650);
        menuFrame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        showMenue();
    }
    public void createGame(){

        Setup setup = new Setup();
        this.controller = setup.withBoard(getMaxLane(), getMaxProgress())
                .withPlayers(getPlayerAmount())
                .build();

        MatchFrame matchFrame = new MatchFrame(this, controller, this.maxProgress, this.maxLane);
        this.matchFrame = matchFrame;
        matchFrame.setSize(this.windowWidth, this.windowHeight);
        showMatch();
    }

    public void showMenue(){
        if (doesMatchExist()){
            matchFrame.setVisible(false);
        }

        if (doesMenuExist()){

            menuFrame.setVisible(true);
        }
        else{
            createMenue();
            menuFrame.setVisible(true);
        }
    }

    public void showSaveSlots(){
        if (saveSlotsDialog == null) {
            saveSlotsDialog = new SaveSlotsDialog(this);
            saveSlotsDialog.setVisible(true);
        }
    }

    public void showLoadSlots(){
        if (loadSlotsDialog == null){
        loadSlotsDialog = new LoadSlotsDialog(this);
        loadSlotsDialog.setVisible(true);
        }
    }

    public void showManuel()
    {
        if (manualDialog == null) {
            manualDialog = new Manual(this);
            manualDialog.setVisible(true);
        }
        else
        {
         manualDialog.setVisible(true);
        }
    }
    public void showMatch(){
        if (doesMatchExist()){
            matchFrame.setVisible(true);
        }
        else {
            createGame();
            matchFrame.setVisible(true);
        }

        if (doesMenuExist()){
            menuFrame.setVisible(false);
        }
    }

    public void showGameSettings(){

        if (settings == null) {
            settings = new Settings(this);
            settings.setVisible(true);
        }
        else
        {
            settings.setVisible(true);
        }
    }

    public void saveGame(String slotDigit){
        String filename = "saveSlot" + slotDigit + ".json";
        if(!controller.saveMatch(slotSave, filename))
        {
            JOptionPane.showMessageDialog(null,
                    "Abgeschlossene Spiele können nicht gespeichert werden.",
                    "Fehler",
                    JOptionPane.ERROR_MESSAGE);
        } else
            JOptionPane.showMessageDialog(null,
                    "Speichern erfolgreich!",
                    "Erfolg",
                    JOptionPane.INFORMATION_MESSAGE);
    }
    public void saveGameFile(String filepath){
        FileSave fileSave = new FileSave();
        if(!controller.saveMatch(fileSave, filepath))
        {
            JOptionPane.showMessageDialog(null,
                    "Abgeschlossene Spiele können nicht gespeichert werden.",
                    "Fehler",
                    JOptionPane.ERROR_MESSAGE);
        } else
            JOptionPane.showMessageDialog(null,
                    "Speichern erfolgreich!",
                    "Erfolg",
                    JOptionPane.INFORMATION_MESSAGE);
    }

    public void loadGame(String slotDigit){
        String filename = "saveSlot" + slotDigit + ".json";
        try
        {
            controller = menuController.loadMatch(slotSave, filename);
        } catch (RuntimeException e)
        {
            JOptionPane.showMessageDialog(null,
                    "Speicherstand ist beschädigt.",
                    "Fehler",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int progress = controller.getMatch().getBoard().maxProgress();
        int lane = controller.getMatch().getBoard().maxLane();

        MatchFrame matchFrame = new MatchFrame(this, controller, progress, lane);
        this.matchFrame = matchFrame;
        matchFrame.setSize(this.windowWidth, this.windowHeight);
        showMatch();
    }

    public void loadGameFile(String filepath){
        FileSave fileSave = new FileSave();
        try
        {
            controller = menuController.loadMatch(fileSave, filepath);
        } catch (RuntimeException e)
        {
            JOptionPane.showMessageDialog(null, "Speicherstand ist beschädigt.");
            return;
        }
        int progress = controller.getMatch().getBoard().maxProgress();
        int lane = controller.getMatch().getBoard().maxLane();

        MatchFrame matchFrame = new MatchFrame(this, controller, progress, lane);
        this.matchFrame = matchFrame;
        matchFrame.setSize(this.windowWidth, this.windowHeight);
        showMatch();
    }

    public boolean deleteGameFile(String slotDigit){
        String filename = "saveSlot" + slotDigit + ".json";
        File file = new File("src/savefiles/"+filename);
        return file.delete();
    }

    private boolean doesMenuExist (){
        return menuFrame != null;
    }

    public boolean doesMatchExist (){
        return matchFrame != null;
    }

    public void lockMenue(){

       menuFrame.setRunningGame();
    }

    public Integer getPlayerAmount(){
        return playerAmount;
    }
    public Integer getMaxLane(){
        return maxLane;
    }
    public Integer getMaxProgress(){
        return maxProgress;
    }

    public void gameSettings(Integer playerAmount, Integer maxLane, Integer maxProgress){
        this.playerAmount = playerAmount;
        this.maxLane = maxLane;
        this.maxProgress = maxProgress;
    }

    public void closeSaveSlotsDialog(){
        if(saveSlotsDialog != null){
            saveSlotsDialog.dispose();
            saveSlotsDialog = null;
        }
    }

    public void closeLoadSlotsDialog(){
        if(loadSlotsDialog != null){
            loadSlotsDialog.dispose();
            loadSlotsDialog = null;
        }
    }

    public void closeManualDialog(){
        if (manualDialog != null){
            manualDialog.dispose();
            manualDialog = null;
        }
    }

    public void closeGameSettings(){
        if (settings != null){
            settings.dispose();
            settings = null;
        }
    }

    public void closeMatch(){
        if (matchFrame != null){
            matchFrame.dispose();
            matchFrame = null;
        }
    }
}
