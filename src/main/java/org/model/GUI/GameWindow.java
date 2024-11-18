package org.model.GUI;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Panel;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;

import javax.swing.JDialog;

public class GameWindow extends JDialog
{
    GUI frame;
    public GameWindow (GUI frame)
    {
        this.frame = frame;
        this.setPreferredSize(new Dimension(1000, 800));
        this.setVisible(true);
        this.addWindowListener(new GameWindowListener());

        Panel p = new Panel();
        p.setBackground(Color.BLUE);
        p.setSize(new Dimension(400,400));

        this.add(p);
        this.pack();
    }

    class GameWindowListener implements WindowListener
    {

        @Override
        public void windowOpened(WindowEvent e) {
            // TODO Auto-generated method stub
            throw new UnsupportedOperationException("Unimplemented method 'windowOpened'");
        }

        @Override
        public void windowClosing(WindowEvent e) {
            // TODO Auto-generated method stub
            frame.setVisible(true);
        }

        @Override
        public void windowClosed(WindowEvent e) {
            // TODO Auto-generated method stub
            throw new UnsupportedOperationException("Unimplemented method 'windowClosed'");
        }

        @Override
        public void windowIconified(WindowEvent e) {
            // TODO Auto-generated method stub
            throw new UnsupportedOperationException("Unimplemented method 'windowIconified'");
        }

        @Override
        public void windowDeiconified(WindowEvent e) {
            // TODO Auto-generated method stub
            throw new UnsupportedOperationException("Unimplemented method 'windowDeiconified'");
        }

        @Override
        public void windowActivated(WindowEvent e) {
            // TODO Auto-generated method stub
            throw new UnsupportedOperationException("Unimplemented method 'windowActivated'");
        }

        @Override
        public void windowDeactivated(WindowEvent e) {
            // TODO Auto-generated method stub
            throw new UnsupportedOperationException("Unimplemented method 'windowDeactivated'");
        }
        
    }

}