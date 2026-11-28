package com.visualreadycheck;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class VisualReadyCheckLauncher
{
    public static void main(String[] args) throws Exception
    {
        ExternalPluginManager.loadBuiltin(VisualReadyCheckPlugin.class);
        RuneLite.main(args);
    }
}
