package com.visualreadycheck;

import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Player;
import net.runelite.api.gameval.VarClientID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RaidPartyTest
{
    private Client client()
    {
        Client client = mock(Client.class);
        Player player = mock(Player.class);
        when(client.getGameState()).thenReturn(GameState.LOGGED_IN);
        when(client.getLocalPlayer()).thenReturn(player);
        when(player.getName()).thenReturn("Member");
        when(client.getVarpValue(VarPlayerID.RAIDS_PARTY_GROUPHOLDER)).thenReturn(-1);
        when(client.getWidget(InterfaceID.TobHud.NAMES)).thenReturn(mock(Widget.class));
        when(client.getWidget(InterfaceID.ToaLobby.NAMES)).thenReturn(mock(Widget.class));
        when(client.getWidget(InterfaceID.TfaLobby.NAMES)).thenReturn(mock(Widget.class));
        return client;
    }

    @Test public void readsAllThreeLobbyRosters()
    {
        int[] statuses = {VarbitID.TOB_CLIENT_PARTYSTATUS, VarbitID.TOA_CLIENT_PARTYSTATUS, VarbitID.TFA_CLIENT_PARTYSTATUS};
        int[] names = {InterfaceID.TobHud.NAMES, InterfaceID.ToaLobby.NAMES, InterfaceID.TfaLobby.NAMES};
        String[] raids = {"ToB", "ToA", "TFA"};
        for (int i = 0; i < statuses.length; i++)
        {
            Client client = client();
            when(client.getVarbitValue(statuses[i])).thenReturn(1);
            when(client.getWidget(names[i]).getText()).thenReturn("<col=ffffff>Leader</col><br>Member");
            RaidParty party = RaidParty.read(client);
            assertNotNull(party);
            assertEquals(raids[i], party.raid);
            assertEquals("leader", party.leader());
            assertEquals(2, party.names.size());
        }
    }

    @Test public void rejectsStaleRosterAndLeaderlessParty()
    {
        Client client = client();
        when(client.getWidget(InterfaceID.TobHud.NAMES).getText()).thenReturn("Leader<br>Member");
        assertNull(RaidParty.read(client));
        when(client.getVarbitValue(VarbitID.TOB_CLIENT_PARTYSTATUS)).thenReturn(1);
        when(client.getWidget(InterfaceID.TobHud.NAMES).getText()).thenReturn("<br>Member");
        assertNull(RaidParty.read(client));
    }

    @Test public void spectatorCannotUseOtherPeoplesRoster()
    {
        Client client = client();
        when(client.getVarbitValue(VarbitID.TOB_CLIENT_PARTYSTATUS)).thenReturn(2);
        when(client.getWidget(InterfaceID.TobHud.NAMES).getText()).thenReturn("Someone else");
        assertNull(RaidParty.read(client));
    }

    @Test public void coxWorksWithoutOpeningAnyTabAndStopsWhenRaidStarts()
    {
        Client client = client();
        when(client.getVarpValue(VarPlayerID.RAIDS_PARTY_GROUPHOLDER)).thenReturn(42);
        when(client.getVarbitValue(VarbitID.RAIDS_CLIENT_INDUNGEON)).thenReturn(1);
        when(client.getVarbitValue(VarbitID.RAIDS_CLIENT_ISLEADER)).thenReturn(1);
        assertTrue(RaidParty.read(client).localLeader);
        assertEquals("CoX", RaidParty.read(client).raid);
        verify(client, never()).getWidget(500, 10);
        when(client.getVarbitValue(VarbitID.RAIDS_CLIENT_PROGRESS)).thenReturn(1);
        assertNull(RaidParty.read(client));
    }

    @Test public void staleNamesOutsideLobbyDoNotEnableChecks()
    {
        Client client = client();
        when(client.getVarbitValue(VarbitID.TOB_CLIENT_PARTYSTATUS)).thenReturn(2);
        when(client.getWidget(InterfaceID.TobHud.NAMES).getText()).thenReturn("Member");
        when(client.getWidget(InterfaceID.TobHud.NAMES).isHidden()).thenReturn(true);
        assertNull(RaidParty.read(client));
    }

    @Test public void tfaLobbyOverridesPreviousRaidsStaleNames()
    {
        Client client = client();
        when(client.getLocalPlayer().getName()).thenReturn("LogicalHash");
        when(client.getVarbitValue(VarbitID.TFA_CLIENT_PARTYSTATUS)).thenReturn(1);
        when(client.getVarcStrValue(VarClientID.TFA_CLIENT_NAME0)).thenReturn("originaltc");
        when(client.getVarcStrValue(VarClientID.TFA_CLIENT_NAME1)).thenReturn("ivar bonez");
        when(client.getVarcStrValue(VarClientID.TFA_CLIENT_NAME2)).thenReturn("LogicalHash");
        when(client.getWidget(InterfaceID.TfaLobby.NAMES).getText()).thenReturn("LogicalHash<br>This Whip<br>Godly");
        RaidParty party = RaidParty.read(client);
        assertTrue(party.localLeader);
        assertEquals(java.util.Arrays.asList("logicalhash", "this whip", "godly"), party.names);
        when(client.getWidget(InterfaceID.TfaLobby.NAMES).getText()).thenReturn("This Whip<br>LogicalHash<br>Godly");
        assertFalse(RaidParty.read(client).localLeader);
    }

    @Test public void tfaEmptySlotMarkersDoNotChangeSharedPartyIdentity()
    {
        Client first = client();
        Client second = client();
        when(first.getLocalPlayer().getName()).thenReturn("LogicalHash");
        when(second.getLocalPlayer().getName()).thenReturn("Mr Swann");
        for (Client client : new Client[]{first, second})
        {
            when(client.getWorld()).thenReturn(614);
            when(client.getVarbitValue(VarbitID.TFA_CLIENT_PARTYSTATUS)).thenReturn(1);
        }
        when(first.getWidget(InterfaceID.TfaLobby.NAMES).getText()).thenReturn("LogicalHash<br>Mr Swann");
        when(second.getWidget(InterfaceID.TfaLobby.NAMES).getText())
            .thenReturn("LogicalHash<br>Mr Swann<br><col=aaaaaa> - </col><br>-<br>");
        assertEquals("TFA:614:logicalhash:logicalhash,mr swann", RaidParty.read(second).key());
        assertEquals(RaidParty.read(first).key(), RaidParty.read(second).key());
        assertEquals(2, RaidParty.read(second).names.size());
        assertTrue(RaidParty.read(first).localLeader);
        assertFalse(RaidParty.read(second).localLeader);
        when(second.getWidget(InterfaceID.TfaLobby.NAMES).getText()).thenReturn("-<br>Mr Swann");
        assertNull("An empty leader slot must not promote the next member", RaidParty.read(second));
    }

    @Test public void normalizesGameAndTransportNames()
    {
        assertEquals("a b c", RaidParty.name("<img=1>A_B\u00a0C"));
    }

    @Test public void lobbyIdentityIsSharedAcrossControllersAndMemberDisplayOrder()
    {
        RaidParty first = new RaidParty("TFA", 123, java.util.Arrays.asList("leader", "alice", "bob"));
        RaidParty second = new RaidParty("TFA", -1, java.util.Arrays.asList("leader", "bob", "alice"));
        assertEquals(first.key(), second.key());
        assertNotEquals(first.key(), new RaidParty("TFA", 123, java.util.Arrays.asList("alice", "leader", "bob")).key());
        assertNotEquals(first.key(), new RaidParty("TFA", 123, java.util.Arrays.asList("leader", "alice", "outsider")).key());
    }
}
