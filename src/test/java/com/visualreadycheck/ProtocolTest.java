package com.visualreadycheck;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Player;
import net.runelite.api.gameval.VarClientID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.party.PartyMember;
import net.runelite.client.party.PartyService;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ProtocolTest
{
    private VisualReadyCheckPlugin plugin;
    private Client client;
    private PartyService service;

    @Before public void setup() throws Exception
    {
        plugin = new VisualReadyCheckPlugin();
        client = mock(Client.class);
        service = mock(PartyService.class);
        Player player = mock(Player.class);
        when(player.getName()).thenReturn("Member");
        when(client.getLocalPlayer()).thenReturn(player);
        when(client.getGameState()).thenReturn(GameState.LOGGED_IN);
        when(client.getWidget(InterfaceID.TobHud.NAMES)).thenReturn(mock(Widget.class));
        when(client.getVarbitValue(VarbitID.TOB_CLIENT_PARTYSTATUS)).thenReturn(1);
        when(client.getWidget(InterfaceID.TobHud.NAMES).getText()).thenReturn("Leader<br>Member");
        PartyMember leader = member(1L, "Leader");
        PartyMember local = member(2L, "Member");
        PartyMember outsider = member(3L, "Outsider");
        when(service.getMembers()).thenReturn(Arrays.asList(leader, local, outsider));
        when(service.getLocalMember()).thenReturn(local);
        when(service.getMemberById(1L)).thenReturn(leader);
        when(service.getMemberById(2L)).thenReturn(local);
        when(service.getMemberById(3L)).thenReturn(outsider);
        when(service.isInParty()).thenReturn(true);
        when(service.getPartyId()).thenReturn(99L);
        set("client", client);
        set("partyService", service);
        set("running", true);
        VisualReadyCheckMessage presence = start();
        presence.action = "PRESENCE";
        presence.leader = true;
        receive(presence, 1L);
    }

    private PartyMember member(long id, String name)
    {
        PartyMember member = mock(PartyMember.class);
        when(member.getMemberId()).thenReturn(id);
        when(member.getDisplayName()).thenReturn(name);
        when(member.isLoggedIn()).thenReturn(true);
        return member;
    }

    private void set(String field, Object value) throws Exception
    {
        Field f = VisualReadyCheckPlugin.class.getDeclaredField(field);
        f.setAccessible(true);
        f.set(plugin, value);
    }

    private void receive(VisualReadyCheckMessage message, long sender) throws Exception
    {
        Method method = VisualReadyCheckPlugin.class.getDeclaredMethod("receive", VisualReadyCheckMessage.class, long.class);
        method.setAccessible(true);
        method.invoke(plugin, message, sender);
    }

    private VisualReadyCheckMessage start()
    {
        VisualReadyCheckMessage message = new VisualReadyCheckMessage();
        message.action = "START";
        message.partyId = 99L;
        message.raidKey = RaidParty.read(client).key();
        message.checkId = "test-check";
        message.durationSeconds = 30;
        message.startedAt = System.currentTimeMillis();
        message.members = new long[]{1L, 2L};
        return message;
    }

    @Test public void onlyGameLeaderCanStartAndOutsidersAreExcluded() throws Exception
    {
        receive(start(), 2L);
        assertFalse(plugin.view().active);
        receive(start(), 3L);
        assertFalse(plugin.view().active);
        receive(start(), 1L);
        assertTrue(plugin.view().active);
        assertEquals(2, plugin.view().rows.size());
        assertTrue(plugin.view().canReady);
        assertTrue(plugin.view().rows.stream().allMatch(row -> row.startsWith("WAITING")));
    }

    @Test public void rejectsForeignPartyWrongRosterAndInvalidTime() throws Exception
    {
        VisualReadyCheckMessage message = start();
        message.partyId = 100L;
        receive(message, 1L);
        assertFalse(plugin.view().active);
        message = start();
        message.members = new long[]{1L, 3L};
        receive(message, 1L);
        assertFalse(plugin.view().active);
        message = start();
        message.durationSeconds = 301;
        receive(message, 1L);
        assertFalse(plugin.view().active);
        message = start();
        message.startedAt -= 20000;
        receive(message, 1L);
        assertFalse(plugin.view().active);
    }

    @Test public void onlyLeaderCancelsAndReplayCannotRestart() throws Exception
    {
        VisualReadyCheckMessage message = start();
        receive(message, 1L);
        message.action = "CANCEL";
        receive(message, 2L);
        assertTrue(plugin.view().active);
        receive(message, 1L);
        assertFalse(plugin.view().active);
        set("lastStart", 0L);
        message.action = "START";
        receive(message, 1L);
        assertFalse(plugin.view().active);
    }

    @Test public void staleReadyCannotConfirmNewCheckAndRosterChangeCancels() throws Exception
    {
        VisualReadyCheckMessage message = start();
        receive(message, 1L);
        message.action = "READY";
        message.checkId = "old-check";
        receive(message, 2L);
        assertTrue(plugin.view().canReady);
        message.checkId = "test-check";
        receive(message, 3L);
        assertTrue(plugin.view().canReady);
        when(client.getWidget(InterfaceID.TobHud.NAMES).getText()).thenReturn("Leader");
        receive(message, 2L);
        assertFalse(plugin.view().active);
        assertFalse(plugin.view().visible);
    }

    @Test public void ignoresNonPluginRaidMembersAndDoesNotRequireTheirConnection() throws Exception
    {
        when(client.getWidget(InterfaceID.TobHud.NAMES).getText()).thenReturn("Leader<br>Member<br>No plugin");
        java.util.List<PartyMember> members = Arrays.asList(service.getMemberById(1L),
            service.getMemberById(2L), member(4L, "No plugin"));
        when(service.getMembers()).thenReturn(members);
        // A RuneLite-connected raid member who never announces plugin presence is skipped.
        VisualReadyCheckMessage message = start();
        message.action = "PRESENCE";
        receive(message, 1L);
        message.action = "START";
        receive(message, 1L);
        assertTrue(plugin.view().active);
        assertEquals(2, plugin.view().rows.size());
        message.action = "READY";
        receive(message, 1L);
        receive(message, 2L);
        assertEquals("Everyone is ready!", plugin.view().status);
    }

    @Test public void connectedMemberWithoutPluginIsNotAnEligibleParticipant() throws Exception
    {
        VisualReadyCheckMessage message = start();
        message.action = "BYE";
        receive(message, 1L);
        message.action = "START";
        receive(message, 1L);
        assertFalse(plugin.view().active);
    }

    @Test public void leavingLobbyCancelsAndHidesPrompt() throws Exception
    {
        VisualReadyCheckMessage message = start();
        receive(message, 1L);
        assertTrue(plugin.view().active);
        when(client.getWidget(InterfaceID.TobHud.NAMES).isHidden()).thenReturn(true);
        message.action = "READY";
        receive(message, 2L);
        assertFalse(plugin.view().active);
        assertFalse(plugin.view().canReady);
        assertFalse(plugin.view().visible);
    }

    @Test public void disablingPluginDuringCheckCancelsInsteadOfSilentlyReportingSuccess() throws Exception
    {
        VisualReadyCheckMessage message = start();
        receive(message, 1L);
        message.action = "BYE";
        receive(message, 1L);
        assertFalse(plugin.view().active);
    }

    @Test public void serializedPeerPresenceSurvivesDifferentControllerValues() throws Exception
    {
        when(client.getVarpValue(VarPlayerID.TOB_MYCONTROLLER)).thenReturn(125);
        VisualReadyCheckMessage remote = start();
        remote.action = "PRESENCE";
        com.google.gson.Gson gson = new com.google.gson.Gson();
        remote = gson.fromJson(gson.toJson(remote), VisualReadyCheckMessage.class);
        when(client.getVarpValue(VarPlayerID.TOB_MYCONTROLLER)).thenReturn(-1);
        receive(remote, 1L);
        assertTrue(plugin.view().rows.contains("INCLUDED leader"));
        remote.action = "START";
        receive(remote, 1L);
        assertTrue(plugin.view().active);
        remote.action = "READY";
        receive(remote, 1L);
        receive(remote, 2L);
        assertEquals("Everyone is ready!", plugin.view().status);
    }

    @Test public void coxDiscoversSameRaidPeersWithoutPartyTab() throws Exception
    {
        when(client.getWidget(InterfaceID.TobHud.NAMES)).thenReturn(null);
        when(client.getVarpValue(VarPlayerID.RAIDS_PARTY_GROUPHOLDER)).thenReturn(42);
        when(client.getVarbitValue(VarbitID.RAIDS_CLIENT_INDUNGEON)).thenReturn(1);
        VisualReadyCheckMessage message = start();
        message.action = "PRESENCE";
        message.leader = true;
        receive(message, 1L);
        VisualReadyCheckMessage outsider = start();
        outsider.action = "PRESENCE";
        outsider.raidKey = "CoX:0:43";
        receive(outsider, 3L);
        message.action = "START";
        receive(message, 1L);
        assertTrue(plugin.view().active);
        assertEquals(2, plugin.view().rows.size());
        verify(client, never()).getWidget(500, 10);
        when(client.getVarbitValue(VarbitID.RAIDS_CLIENT_PROGRESS)).thenReturn(1);
        message.action = "READY";
        receive(message, 2L);
        assertFalse(plugin.view().active);
        assertFalse(plugin.view().visible);
    }
}
