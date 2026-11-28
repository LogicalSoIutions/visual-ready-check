package com.visualreadycheck;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.util.Objects;
import net.runelite.client.input.MouseAdapter;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

final class ReadyOverlay extends Overlay
{
    private final VisualReadyCheckPlugin plugin;
    private volatile Rectangle button = new Rectangle();
    private volatile String renderedId;
    private Point press;
    private String pressedId;
    private volatile Point hover = new Point(-1, -1);
    private boolean captured;
    private boolean dragged;

    ReadyOverlay(VisualReadyCheckPlugin plugin)
    {
        super(plugin);
        this.plugin = plugin;
        setPosition(OverlayPosition.TOP_CENTER);
        setLayer(OverlayLayer.ABOVE_WIDGETS);
        setMovable(true);
        setResizable(true);
        setMinimumSize(186);
        setPriority(PRIORITY_HIGH);
    }

    final MouseAdapter mouse = new MouseAdapter()
    {
        @Override public MouseEvent mouseMoved(MouseEvent event)
        {
            hover = event.getPoint();
            return event;
        }

        @Override public MouseEvent mouseExited(MouseEvent event)
        {
            hover = new Point(-1, -1);
            return event;
        }

        @Override public MouseEvent mousePressed(MouseEvent event)
        {
            captured = false;
            if (!event.isConsumed() && event.getButton() == MouseEvent.BUTTON1 && !event.isAltDown()
                && plugin.view().visible && plugin.view().canReady && button.contains(event.getPoint()))
            {
                press = event.getPoint();
                pressedId = renderedId;
                captured = true;
                dragged = false;
                event.consume();
            }
            return event;
        }

        @Override public MouseEvent mouseDragged(MouseEvent event)
        {
            if (captured)
            {
                if (event.isAltDown() || press.distance(event.getPoint()) > 4) { dragged = true; }
                event.consume();
            }
            return event;
        }

        @Override public MouseEvent mouseReleased(MouseEvent event)
        {
            if (captured && event.getButton() == MouseEvent.BUTTON1)
            {
                captured = false;
                if (!dragged && !event.isAltDown() && press.distance(event.getPoint()) <= 4
                    && button.contains(event.getPoint()) && Objects.equals(pressedId, renderedId))
                {
                    plugin.ready(pressedId);
                }
                event.consume();
            }
            return event;
        }

        @Override public MouseEvent mouseClicked(MouseEvent event)
        {
            if (!event.isAltDown() && plugin.view().visible && button.contains(event.getPoint())) { event.consume(); }
            return event;
        }
    };

    @Override public Dimension render(Graphics2D graphics)
    {
        ReadyView view = plugin.view();
        if (!view.visible && !plugin.preview)
        {
            button = new Rectangle();
            renderedId = null;
            return null;
        }
        VisualReadyCheckConfig colors = plugin.config();
        double scale = Math.max(75, Math.min(200, colors.overlayScale())) / 100.0;
        // RuneLite persists the dragged width. Derive a uniform scale from it so
        // adding party rows grows the card instead of shrinking its text.
        Dimension preferred = getPreferredSize();
        if (preferred != null)
        {
            scale = Math.max(0.75, Math.min(2.0, preferred.width / 248.0));
        }
        boolean preview = !view.visible;
        java.util.List<String> rows = preview
            ? java.util.Arrays.asList("READY   Teammate", "WAITING You") : view.rows;
        int count = Math.min(8, rows.size());
        int width = 248;
        int extra = rows.size() > count ? 18 : 0;
        int buttonY = 64 + count * 24 + extra + 8;
        int height = buttonY + 32 + 12 + (preview ? 18 : 0);
        long ready = rows.stream().filter(row -> row.startsWith("READY")).count();
        boolean active = preview || view.active;
        boolean actionable = preview || view.canReady;
        Rectangle bounds = getBounds();
        Rectangle target = new Rectangle(bounds.x + (int) Math.ceil(14 * scale),
            bounds.y + (int) Math.ceil(buttonY * scale),
            (int) Math.floor((width - 14) * scale) - (int) Math.ceil(14 * scale),
            (int) Math.floor((buttonY + 32) * scale) - (int) Math.ceil(buttonY * scale));
        Graphics2D g = (Graphics2D) graphics.create();
        g.scale(scale, scale);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Read the profile-backed colors each frame so the preview updates immediately.
        g.setColor(new Color(0, 0, 0, 65));
        g.fillRoundRect(2, 3, width - 4, height - 3, 12, 12);
        g.setColor(colors.background());
        g.fillRoundRect(0, 0, width - 1, height - 4, 10, 10);
        g.setColor(colors.border());
        g.drawRoundRect(0, 0, width - 1, height - 4, 10, 10);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        g.setColor(colors.text());
        g.drawString(active ? "Ready check" : "Check complete", 14, 25);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        g.setColor(colors.secondaryText());
        String subtitle = active ? ready + " of " + rows.size() + " ready" : view.status;
        g.drawString(fit(g, subtitle, width - 28), 14, 43);

        String timer = preview ? "30s" : countdown(view.status);
        if (active && !timer.isEmpty())
        {
            g.setColor(blend(colors.background(), colors.timer(), 0.16));
            g.fillRoundRect(width - 62, 13, 48, 29, 8, 8);
            g.setColor(colors.timer());
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            g.drawString(timer, width - 38 - g.getFontMetrics().stringWidth(timer) / 2, 33);
        }
        g.setColor(blend(colors.background(), colors.border(), 0.6));
        g.drawLine(14, 55, width - 15, 55);
        for (int i = 0; i < count; i++)
        {
            String row = rows.get(i);
            boolean isReady = row.startsWith("READY");
            int split = row.indexOf(' ');
            String name = split < 0 ? row : row.substring(split).trim();
            int y = 79 + 24 * i;
            g.setColor(isReady ? colors.ready() : colors.waiting());
            if (isReady)
            {
                g.setStroke(new java.awt.BasicStroke(1.7f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
                g.drawLine(15, y - 5, 18, y - 2);
                g.drawLine(18, y - 2, 24, y - 9);
            }
            else { g.drawOval(16, y - 9, 7, 7); }
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
            g.setColor(colors.text());
            g.drawString(fit(g, name, 130), 33, y);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
            g.setColor(isReady ? colors.ready() : colors.waiting());
            String state = isReady ? "Ready" : active ? "Waiting" : "Not ready";
            g.drawString(state, width - 14 - g.getFontMetrics().stringWidth(state), y);
        }
        if (extra > 0)
        {
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
            g.setColor(colors.secondaryText());
            g.drawString("+" + (rows.size() - count) + " more in the side panel", 14, buttonY - 9);
        }
        boolean hovered = view.canReady && target.contains(hover);
        Color fill = actionable ? (hovered ? blend(colors.button(), Color.WHITE, 0.15) : colors.button())
            : blend(colors.background(), colors.ready(), 0.15);
        g.setColor(fill);
        g.fillRoundRect(14, buttonY, width - 28, 32, 6, 6);
        g.setColor(actionable ? contrast(fill) : colors.ready());
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        String label = actionable ? "I'm ready" : active ? "You're ready" : "Check finished";
        g.drawString(label, (width - g.getFontMetrics().stringWidth(label)) / 2, buttonY + 21);
        if (preview)
        {
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 9));
            g.setColor(colors.secondaryText());
            String hint = "Alt + drag: move / corners: resize";
            g.drawString(hint, (width - g.getFontMetrics().stringWidth(hint)) / 2, height - 13);
        }
        g.dispose();
        renderedId = view.canReady ? view.id : null;
        button = view.canReady ? target : new Rectangle();
        return new Dimension((int) Math.ceil(width * scale), (int) Math.ceil(height * scale));
    }

    private static Color blend(Color base, Color tint, double amount)
    {
        return new Color((int) (base.getRed() * (1 - amount) + tint.getRed() * amount),
            (int) (base.getGreen() * (1 - amount) + tint.getGreen() * amount),
            (int) (base.getBlue() * (1 - amount) + tint.getBlue() * amount));
    }

    private static Color contrast(Color background)
    {
        double luminance = 0.2126 * linear(background.getRed())
            + 0.7152 * linear(background.getGreen()) + 0.0722 * linear(background.getBlue());
        return luminance > 0.179 ? Color.BLACK : Color.WHITE;
    }

    private static double linear(int channel)
    {
        double value = channel / 255.0;
        return value <= 0.04045 ? value / 12.92 : Math.pow((value + 0.055) / 1.055, 2.4);
    }

    private static String countdown(String status)
    {
        java.util.regex.Matcher match = java.util.regex.Pattern.compile("(\\d+)s remaining").matcher(status);
        return match.find() ? match.group(1) + "s" : "";
    }

    private static String fit(Graphics2D g, String text, int width)
    {
        if (g.getFontMetrics().stringWidth(text) <= width) { return text; }
        while (!text.isEmpty() && g.getFontMetrics().stringWidth(text + "...") > width)
        {
            text = text.substring(0, text.length() - 1);
        }
        return text + "...";
    }
}
