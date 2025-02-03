package org.GUI.Manual;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ManualElement {

    public String title, text;
    public String[] picPath;



    public ManualElement(String title, String text, String... picPath)
    {
        this.picPath = picPath;
        this.text = text;
        this.title = title;
    }



    public BufferedImage[] loadImages(){
        BufferedImage[] pics;
        int length = picPath.length;
        pics = new BufferedImage[length];

        try{

            for(int i = 0; i < length; i++){
                File file = new File(picPath[i]);
                pics[i] = ImageIO.read(file);
            }
        }catch (IOException ioException){
            System.err.println(ioException.getMessage());
        }
        return pics;
    }
}
