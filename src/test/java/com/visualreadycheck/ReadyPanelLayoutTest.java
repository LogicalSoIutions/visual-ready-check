package com.visualreadycheck;

import java.awt.Component;
import java.awt.Container;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.util.Arrays;
import javax.swing.SwingUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadyPanelLayoutTest
{
    @Test public void topCardUsesFullWidthAtSidebarSize() throws Exception
    {
        SwingUtilities.invokeAndWait(() -> {
            try
            {
                ReadyPanel panel = new ReadyPanel(new VisualReadyCheckPlugin());
                panel.update(new ReadyView("TFA: 1 plugin participant(s) - leader: godly", null,
                    Arrays.asList("SKIPPED godly", "INCLUDED logicalhash", "SKIPPED c h i v e s", "SKIPPED this whip"),
                    false, false, false, false), false);
                panel.setSize(244, 740);
                for (int i = 0; i < 4; i++) { layout(panel); }
                Component status = field(panel, "status");
                Component start = field(panel, "start");
                Component role = field(panel, "role");
                assertEquals(role.getX(), status.getX());
                assertEquals(status.getX(), start.getX());
                assertEquals(status.getWidth(), start.getWidth());
                assertTrue("Status must not collapse to a narrow column", status.getWidth() >= 180);
                assertTrue("Start button must remain compact", start.getHeight() <= 36);
                BufferedImage image = new BufferedImage(244, 740, BufferedImage.TYPE_INT_RGB);
                java.awt.Graphics2D graphics = image.createGraphics();
                panel.printAll(graphics);
                graphics.dispose();
                javax.imageio.ImageIO.write(image, "png", new java.io.File("build/panel-layout.png"));
            }
            catch (Exception exception) { throw new RuntimeException(exception); }
        });
    }

    private static Component field(ReadyPanel panel, String name) throws Exception
    {
        Field field = ReadyPanel.class.getDeclaredField(name);
        field.setAccessible(true);
        return (Component) field.get(panel);
    }

    private static void layout(Container container)
    {
        container.doLayout();
        for (Component child : container.getComponents())
        {
            if (child instanceof Container) { layout((Container) child); }
        }
    }
}
