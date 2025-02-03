package org.GUI.windowManager;

import org.GUI.Manual.Manual;
import org.GUI.match.MatchFrame;
import org.GUI.match.saveSlots.SaveSlotsDialog;
import org.GUI.menu.MenuFrame;
import org.GUI.menu.loadSlots.LoadSlotsDialog;
import org.controller.MatchController;
import org.model.Setup;
import org.saveload.FileSave;
import org.saveload.FileServe;

import javax.swing.*;
import java.awt.*;


//TODO: Start-> Infos mithilfe Setup -> Match -> MatchController
public class WindowManager {
    MatchController controller;
    MenuFrame menuFrame = null;
    MatchFrame matchFrame = null;
    FileServe fileServe;

    Integer playerAmount = 2;
    Integer maxLane = 5;
    Integer maxProgress = 8;

    final int windowWidth = Math.min(1200, Toolkit.getDefaultToolkit().getScreenSize().width);
    final int windowHeight = Math.min(800, Toolkit.getDefaultToolkit().getScreenSize().height);


    public WindowManager(){

        this.fileServe = new FileServe();

        Setup setup = new Setup();
        this.controller = setup.withBoard(getMaxLane(), getMaxProgress())
                .withPlayers(getPlayerAmount())
                .build();

    }

    public static void main(String[] args)
    {
        WindowManager win = new WindowManager();
        win.showMenue();
    }

    private void createMenue(){
        MenuFrame menuFrame = new MenuFrame(this);
        this.menuFrame = menuFrame;
        menuFrame.setSize(1200,600);
        menuFrame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        showMenue();
    }
    private void createGame(){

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
        SaveSlotsDialog saveSlotsDialog = new SaveSlotsDialog(this);
        saveSlotsDialog.setVisible(true);
    }

    public void showLoadSlots(){
        LoadSlotsDialog loadSlotsDialog = new LoadSlotsDialog(this);
        loadSlotsDialog.setVisible(true);
    }

    public void showManuel()
    {
        Manual manual = new Manual();
        manual.setVisible(true);
    }

    public void showMatch(){
        if (doesMenuExist()){
            menuFrame.setVisible(false);
        }


        if (doesMatchExist()){
            matchFrame.setVisible(true);
        }
        else {
            createGame();
            matchFrame.setVisible(true);
        }
    }

    public void saveGame(String slotDigit){
        String filename = "saveSlot" + slotDigit + ".json";
        controller.saveMatch(fileServe, filename);
    }
    public void saveFileGame(String filepath){
        FileSave fileSave = new FileSave();
        controller.saveMatch(fileSave, filepath);
    }

    public void loadGame(String slotDigit){
        String filename = "saveSlot" + slotDigit + ".json";
        controller.loadMatch(fileServe, filename);

        MatchFrame matchFrame = new MatchFrame(this, controller, this.maxProgress, this.maxLane);
        this.matchFrame = matchFrame;
        matchFrame.setSize(this.windowWidth, this.windowHeight);
        showMatch();
    }

    public void loadFileGame(String filepath){
        FileSave fileSave = new FileSave();
        controller.loadMatch(fileSave, filepath);

        MatchFrame matchFrame = new MatchFrame(this, controller, this.maxProgress, this.maxLane);
        this.matchFrame = matchFrame;
        matchFrame.setSize(this.windowWidth, this.windowHeight);
        showMatch();
    }

    private boolean doesMenuExist (){
        return menuFrame != null;
    }

    private boolean doesMatchExist (){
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
}
