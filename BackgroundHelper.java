package placementpack;
import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class BackgroundHelper {
    public static ImageIcon loadBgScaled(int width, int height) {
        try {
            URL url = BackgroundHelper.class.getResource("/images/bg.jpg");
            if (url == null) {
                System.err.println("Background resource '/images/bg.jpg' not found on classpath.");
                return new ImageIcon();
            }
            Image img = new ImageIcon(url).getImage();
            Image scaled = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (Exception ex) {
            ex.printStackTrace();
            return new ImageIcon();
        }
    }
    
    public static ImageIcon loadBgScaled1(int width, int height) {
        try {
            URL url = BackgroundHelper.class.getResource("/images/bg2.jpg");
            if (url == null) {
                System.err.println("Background resource '/images/bg.jpg' not found on classpath.");
                return new ImageIcon();
            }
            Image img = new ImageIcon(url).getImage();
            Image scaled = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (Exception ex) {
            ex.printStackTrace();
            return new ImageIcon();
        }
    }
    
    public static ImageIcon loadBgFullScreen() {
        Dimension d = Toolkit.getDefaultToolkit().getScreenSize();
        return loadBgScaled(d.width, d.height);
    }
    
    public static ImageIcon loadBgFullScreen1() {
        Dimension d = Toolkit.getDefaultToolkit().getScreenSize();
        return loadBgScaled1(d.width, d.height);
    }
    
    
    
    
}

