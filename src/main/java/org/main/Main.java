package org.main;

import org.GUI.windowManager.WindowManager;

public class Main
{
    public static void main(String[] args)
    {
        setupForOS();
        WindowManager win = new WindowManager();
        win.showMenu();
    }

    private static String getOS(){
       return System.getProperty("os.name");
    }

    private static void setupForOS(){
        String os = getOS();
        if(os.startsWith("macOS"))
        {
            System.setProperty("apple.awt.application.name", "Brightside");
            System.setProperty("apple.laf.useScreenMenuBar", "false");
            System.out.println("MAC");
        }
        else if(os.startsWith("Windows"))
        {
            System.out.println(getOS());
        }
    }
}
