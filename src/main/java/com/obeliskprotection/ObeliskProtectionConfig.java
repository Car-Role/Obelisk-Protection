package com.obeliskprotection;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;
import net.runelite.client.config.Alpha;
import java.awt.Color;

@ConfigGroup("obeliskprotection")
public interface ObeliskProtectionConfig extends Config
{
    @Range(min = 0)
    @Units(" gp")
    @ConfigItem(
        keyName = "wealthThreshold",
        name = "Wealth Threshold",
        description = "When you risk more than this, the obelisk's teleport options are removed. Your 3 most valuable items don't count, because you keep them on death",
        position = 0
    )
    default int wealthThreshold()
    {
        return 1000000; // Default 1M GP
    }

    @ConfigItem(
        keyName = "countAllWhenSkulled",
        name = "Count All When Skulled",
        description = "While you are skulled you keep nothing on death, so count your 3 most valuable items too",
        position = 1
    )
    default boolean countAllWhenSkulled()
    {
        return true;
    }

    @ConfigItem(
        keyName = "showGroundMarker",
        name = "Show Ground Marker",
        description = "Shows 'Protection Active' text on the ground when protection is active",
        position = 2
    )
    default boolean showGroundMarker()
    {
        return true;
    }

    @Alpha
    @ConfigItem(
        keyName = "markerColor",
        name = "Marker Color",
        description = "Color of the 'Protection Active' text",
        position = 3
    )
    default Color markerColor()
    {
        return Color.RED;
    }
}
