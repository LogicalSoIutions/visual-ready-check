package com.visualreadycheck;

import java.lang.reflect.Field;
import javax.swing.SwingUtilities;
import net.runelite.client.input.MouseManager;
import net.runelite.client.party.PartyService;
import net.runelite.client.party.WSClient;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

public class PluginLifecycleTest
{
    private VisualReadyCheckPlugin plugin;
    private ClientToolbar toolbar;
    private WSClient transport;

    @Before public void setup() throws Exception
    {
        plugin = new VisualReadyCheckPlugin();
        toolbar = mock(ClientToolbar.class);
        transport = mock(WSClient.class);
        inject("toolbar", toolbar);
        inject("wsClient", transport);
        inject("partyService", mock(PartyService.class));
        inject("overlayManager", mock(OverlayManager.class));
        inject("mouseManager", mock(MouseManager.class));
        doAnswer(invocation -> {
            assertTrue("Panel must be created on Swing's event thread", SwingUtilities.isEventDispatchThread());
            return null;
        }).when(toolbar).addNavigation(any(NavigationButton.class));
    }

    private void inject(String name, Object value) throws Exception
    {
        Field field = VisualReadyCheckPlugin.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(plugin, value);
    }

    @Test public void startsStopsAndReloadsOnEventThread() throws Exception
    {
        SwingUtilities.invokeAndWait(() -> {
            try
            {
                plugin.startUp();
                plugin.shutDown();
                plugin.startUp();
                plugin.shutDown();
            }
            catch (Exception exception) { throw new RuntimeException(exception); }
        });
        verify(toolbar, times(2)).addNavigation(any(NavigationButton.class));
        verify(toolbar, times(2)).removeNavigation(any(NavigationButton.class));
        verify(transport, times(2)).unregisterMessage(VisualReadyCheckMessage.class);
    }

    @Test public void startupFromWorkerWaitsForPanelCreation() throws Exception
    {
        plugin.startUp();
        verify(toolbar).addNavigation(any(NavigationButton.class));
        SwingUtilities.invokeAndWait(plugin::shutDown);
    }
}
