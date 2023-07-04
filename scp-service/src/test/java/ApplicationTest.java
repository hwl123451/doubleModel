import com.boe.epd.scp.repository.entity.CardEntity;
import org.checkerframework.checker.units.qual.A;
import org.junit.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * @author 10064858
 * @date 2023/5/11 11:02
 */


public class ApplicationTest {
    @Test
    public void test() {
        String file = "Z:\\webApp\\file\\fonts\\zh\\魏碑.ttf";
        try (FileInputStream fis = new FileInputStream(file)) {
            Font font = Font.createFont(Font.TRUETYPE_FONT, fis).deriveFont(50f);
            char ch = '龘';
            String str = "阿斯龘顿发爨的地方都齾地方";
            BufferedImage image = new BufferedImage(800, 500, 3);
            Graphics graphics = image.getGraphics();
            graphics.setColor(Color.white);
            graphics.setFont(font);
            graphics.fillRect(0, 0, 800, 500);
            graphics.setColor(Color.black);
            graphics.drawString(str, 0, 200);

            String str1 = "阿斯 顿发 的地方都龘";


            FontMetrics fontMetrics = graphics.getFontMetrics(font);
            System.out.println(fontMetrics.stringWidth(str));
            System.out.println(fontMetrics.stringWidth(str1));

            graphics.setFont(new Font(null, Font.PLAIN, 50));
            int length = str.length();
            for (int i = 0; i < length; i++) {
                char c = str.charAt(i);
                if (!font.canDisplay(c)) {
                    String substring = str.substring(0, i);
                    System.out.println(substring);
                    int x = fontMetrics.stringWidth(substring);
                    graphics.drawString(String.valueOf(c), x, 200);
                }
            }
            graphics.dispose();
            ImageIO.write(image, "png", new File("C:\\Users\\10064858\\Desktop\\data\\22.png"));
        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }

    @Test
    public void colorTest() throws Exception{
        byte[] bytes = new byte[1024];
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes));
        int width = image.getWidth();
        System.out.println(width);
    }
}
