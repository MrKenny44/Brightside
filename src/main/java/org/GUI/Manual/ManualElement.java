package org.GUI.Manual;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ManualElement {

    String title, text;
    BufferedImage pic;

    public ManualElement(String title, String pic, String text)
    {
        try{
            //this.pic = new BufferedImage(400,400, BufferedImage.TYPE_INT_ARGB);
            this.pic = ImageIO.read(new File(pic));
            this.text = text;
            this.title = title;
        }catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
