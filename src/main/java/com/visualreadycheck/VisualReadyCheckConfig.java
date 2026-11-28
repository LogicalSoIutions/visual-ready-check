package com.visualreadycheck;

import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;

@ConfigGroup("visualreadycheck")
public interface VisualReadyCheckConfig extends Config
{
    @Range(min = 75, max = 200)
    @ConfigItem(keyName = "overlayScale", name = "Overlay size (%)",
        description = "Default overlay scale. Alt-drag a corner to override it; reset the overlay to use this setting again.", position = -1)
    default int overlayScale() { return 100; }

    @ConfigSection(name = "Overlay colors", description = "Personal overlay colors; changes appear immediately", position = 0)
    String COLORS = "colors";

    @Alpha
    @ConfigItem(keyName = "background", name = "Background", description = "Card background and opacity", section = COLORS, position = 0)
    default Color background() { return new Color(25, 28, 32, 249); }

    @ConfigItem(keyName = "border", name = "Border", description = "Card border and divider", section = COLORS, position = 1)
    default Color border() { return new Color(88, 111, 111); }

    @ConfigItem(keyName = "text", name = "Main text", description = "Title and player names", section = COLORS, position = 2)
    default Color text() { return new Color(237, 237, 230); }

    @ConfigItem(keyName = "secondaryText", name = "Secondary text", description = "Ready count, results and preview hint", section = COLORS, position = 3)
    default Color secondaryText() { return new Color(157, 162, 164); }

    @ConfigItem(keyName = "ready", name = "Ready status", description = "Ready checkmarks and status labels", section = COLORS, position = 4)
    default Color ready() { return new Color(76, 209, 173); }

    @ConfigItem(keyName = "waiting", name = "Waiting status", description = "Waiting icons and labels", section = COLORS, position = 5)
    default Color waiting() { return new Color(190, 172, 140); }

    @ConfigItem(keyName = "button", name = "Ready button", description = "Ready button fill; its text automatically uses a contrasting color", section = COLORS, position = 6)
    default Color button() { return new Color(76, 209, 173); }

    @ConfigItem(keyName = "timer", name = "Countdown", description = "Countdown text and tinted badge", section = COLORS, position = 7)
    default Color timer() { return new Color(238, 190, 100); }
}
