package Business;

import java.awt.Image;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;

/**
 * Loads and scales classpath image assets safely for Swing labels and buttons.
 * 
 * @author Chinh Nguyen
 */
public final class IconUtil {
    
    /**
     * Loads an image from /res/<fileName> and scales it smoothly.
     */
    public static ImageIcon loadIcon(String fileName, int width, int height) {
        
        URL url = IconUtil.class.getResource("/res/" + fileName);
        if (url == null) {
            System.err.println("Missing icon resource: /res/" + fileName);
            return null;
        }
        ImageIcon raw = new ImageIcon(url);
        Image scaled = raw.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
        
    }

    /**
     * Sets an icon on the specified button using the given image file.
     */
    public static void setButtonIcon(JButton button, String fileName, int size) {
        ImageIcon icon = loadIcon(fileName, size, size);
        if (icon != null && button != null) {
            button.setIcon(icon);
            button.setIconTextGap(8);
        }
    }

    /**
     * Sets an icon on the specified label using the given image file.
     */
    public static void setLabelIcon(JLabel label, String fileName, int width, int height) {
        ImageIcon icon = loadIcon(fileName, width, height);
        if (icon != null && label != null) {
            label.setIcon(icon);
            label.setText("");
        }
    }
    
}
