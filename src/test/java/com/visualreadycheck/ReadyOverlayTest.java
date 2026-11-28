package com.visualreadycheck;

import java.awt.Canvas;
import java.awt.Graphics2D;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ReadyOverlayTest
{
    private VisualReadyCheckPlugin plugin;
    private ReadyOverlay overlay;
    private final Canvas canvas = new Canvas();

    @Before public void setup()
    {
        plugin = mock(VisualReadyCheckPlugin.class);
        when(plugin.config()).thenReturn(new VisualReadyCheckConfig() {});
        when(plugin.view()).thenReturn(new ReadyView("Ready up", "id", Arrays.asList("WAITING You"), false, true, true, true));
        overlay = new ReadyOverlay(plugin);
        overlay.getBounds().setLocation(100, 100);
        Graphics2D g = new BufferedImage(300, 200, BufferedImage.TYPE_INT_ARGB).createGraphics();
        overlay.render(g);
        g.dispose();
    }

    private MouseEvent event(int kind, int x, int y, int modifiers)
    {
        return new MouseEvent(canvas, kind, 0, modifiers, x, y, 1, false, MouseEvent.BUTTON1);
    }

    @Test public void completedLeftClickConfirmsAndIsConsumed()
    {
        MouseEvent press = event(MouseEvent.MOUSE_PRESSED, 130, 210, 0);
        MouseEvent release = event(MouseEvent.MOUSE_RELEASED, 130, 210, 0);
        overlay.mouse.mousePressed(press);
        overlay.mouse.mouseReleased(release);
        verify(plugin).ready("id");
        assertTrue(press.isConsumed());
        assertTrue(release.isConsumed());
    }

    @Test public void altDraggingAndDraggingAwayNeverConfirm()
    {
        overlay.mouse.mousePressed(event(MouseEvent.MOUSE_PRESSED, 130, 210, InputEvent.ALT_DOWN_MASK));
        overlay.mouse.mouseReleased(event(MouseEvent.MOUSE_RELEASED, 130, 210, 0));
        overlay.mouse.mousePressed(event(MouseEvent.MOUSE_PRESSED, 130, 210, 0));
        overlay.mouse.mouseDragged(event(MouseEvent.MOUSE_DRAGGED, 140, 210, 0));
        overlay.mouse.mouseReleased(event(MouseEvent.MOUSE_RELEASED, 130, 210, 0));
        verify(plugin, never()).ready(any());
    }

    @Test public void releaseWithoutPressNeverConfirms()
    {
        overlay.mouse.mouseReleased(event(MouseEvent.MOUSE_RELEASED, 130, 210, 0));
        verify(plugin, never()).ready(any());
    }

    @Test public void sizeChangesScaleDrawingAndClickTargetTogether()
    {
        for (int percent : new int[]{75, 125, 200})
        {
            clearInvocations(plugin);
            when(plugin.config()).thenReturn(new VisualReadyCheckConfig() {
                @Override public int overlayScale() { return percent; }
            });
            Graphics2D g = new BufferedImage(600, 400, BufferedImage.TYPE_INT_ARGB).createGraphics();
            java.awt.Dimension size = overlay.render(g);
            g.dispose();
            double scale = percent / 100.0;
            assertEquals((int) Math.ceil(248 * scale), size.width);
            assertEquals((int) Math.ceil(140 * scale), size.height);
            // Outside the left edge of the button must never confirm.
            int y = 100 + (int) (110 * scale);
            overlay.mouse.mousePressed(event(MouseEvent.MOUSE_PRESSED, 102, y, 0));
            overlay.mouse.mouseReleased(event(MouseEvent.MOUSE_RELEASED, 102, y, 0));
            verify(plugin, never()).ready(any());
            int x = 100 + (int) (30 * scale);
            overlay.mouse.mousePressed(event(MouseEvent.MOUSE_PRESSED, x, y, 0));
            overlay.mouse.mouseReleased(event(MouseEvent.MOUSE_RELEASED, x, y, 0));
            verify(plugin).ready("id");
        }
    }

    @Test public void nativeResizeScalesButtonAndResetRestoresConfiguredSize()
    {
        assertTrue(overlay.isResizable());
        overlay.setPreferredSize(new java.awt.Dimension(496, 280));
        Graphics2D g = new BufferedImage(600, 500, BufferedImage.TYPE_INT_ARGB).createGraphics();
        assertEquals(new java.awt.Dimension(496, 280), overlay.render(g));
        overlay.mouse.mousePressed(event(MouseEvent.MOUSE_PRESSED, 160, 320, InputEvent.ALT_DOWN_MASK));
        overlay.mouse.mouseReleased(event(MouseEvent.MOUSE_RELEASED, 160, 320, 0));
        verify(plugin, never()).ready(any());
        overlay.mouse.mousePressed(event(MouseEvent.MOUSE_PRESSED, 160, 320, 0));
        overlay.mouse.mouseReleased(event(MouseEvent.MOUSE_RELEASED, 160, 320, 0));
        verify(plugin).ready("id");
        overlay.setPreferredSize(null);
        assertEquals(new java.awt.Dimension(248, 140), overlay.render(g));
        g.dispose();
    }
}
