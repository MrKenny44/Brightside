package org.GUI.windowManager;

import org.GUI.Manual.Manual;
import org.GUI.match.MatchFrame;
import org.GUI.match.saveSlots.SaveSlotsDialog;
import org.GUI.setup.MenueFrame;

import javax.swing.*;
import java.awt.*;



//TODO: Start-> Infos mithilfe Setup -> Match -> MatchController
public class WindowManager {

    MenueFrame menueFrame = null;
    MatchFrame matchFrame = null;

    Integer playerAmount = 2;
    Integer maxLane = 5;
    Integer maxProgress = 8;

    public WindowManager(){

    }

    public static void main(String[] args)
    {
        WindowManager win = new WindowManager();
        win.showMenue();
    }

    private void createMenue(){
        MenueFrame menueFrame = new MenueFrame(this);
        this.menueFrame = menueFrame;
        menueFrame.setSize(800,500);
        menueFrame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        showMenue();

    }
    private void createGame(){

        final int windowWidth = Math.min(1200, Toolkit.getDefaultToolkit().getScreenSize().width);
        final int windowHeight = Math.min(800, Toolkit.getDefaultToolkit().getScreenSize().height);

        MatchFrame matchFrame = new MatchFrame(this, this.maxProgress, this.maxLane, windowWidth, windowHeight);
        this.matchFrame = matchFrame;
        matchFrame.setSize(windowWidth, windowHeight);
        matchFrame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        showMatch();

    }

    public void showMenue(){
        if (doesMatchExist()){
            matchFrame.setVisible(false);
        }


        if (doesMenuExist()){

            menueFrame.setVisible(true);
        }
        else{
            createMenue();
            menueFrame.setVisible(true);
        }
    }

    public void showSaveSlots(){
        SaveSlotsDialog saveSlotsDialog = new SaveSlotsDialog();
        saveSlotsDialog.setVisible(true);
    }

    public void showManuel()
    {
        Manual manual = new Manual();
        manual.setVisible(true);
    }

    public void showMatch(){
        if (doesMenuExist()){
            menueFrame.setVisible(false);
        }


        if (doesMatchExist()){
            matchFrame.setVisible(true);
        }
        else {
            createGame();
            matchFrame.setVisible(true);
        }
    }

    private boolean doesMenuExist (){
        return menueFrame != null;
    }

    private boolean doesMatchExist (){
        return matchFrame != null;
    }

    public void lockMenue(){

       menueFrame.setRunningGame();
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
