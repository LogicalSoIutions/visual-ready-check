package com.visualreadycheck;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.util.Text;

final class RaidParty
{
    final String raid;
    final int controller;
    final List<String> names;
    private int world;
    boolean localLeader;

    RaidParty(String raid, int controller, List<String> names)
    {
        this.raid = raid;
        this.controller = controller;
        this.names = Collections.unmodifiableList(new ArrayList<>(names));
    }

    String leader() { return names.get(0); }
    String key()
    {
        if (raid.equals("CoX")) { return raid + ":" + world + ":" + controller; }
        // Lobby membership is the shared identity. Do not require a controller
        // varp (or non-leader display ordering) to agree across clients.
        List<String> roster = new ArrayList<>(names);
        Collections.sort(roster);
        return raid + ":" + world + ":" + leader() + ":" + String.join(",", roster);
    }
    static String name(String value)
    {
        return value == null ? "" : Text.removeTags(value).replace('\u00a0', ' ').replace('_', ' ').trim().toLowerCase(Locale.ROOT);
    }

    static RaidParty read(Client client)
    {
        if (client.getGameState() != GameState.LOGGED_IN || client.getLocalPlayer() == null) { return null; }
        RaidParty party = readNames(client, "ToB", VarPlayerID.TOB_MYCONTROLLER,
            VarbitID.TOB_CLIENT_PARTYSTATUS, 5, InterfaceID.TobHud.NAMES);
        if (party != null) { return party; }
        party = readNames(client, "ToA", VarPlayerID.TOA_MYCONTROLLER,
            VarbitID.TOA_CLIENT_PARTYSTATUS, 8, InterfaceID.ToaLobby.NAMES);
        if (party != null) { return party; }
        party = readNames(client, "TFA", VarPlayerID.TFA_MYCONTROLLER,
            VarbitID.TFA_CLIENT_PARTYSTATUS, 8, InterfaceID.TfaLobby.NAMES);
        if (party != null) { return party; }
        if (client.getVarpValue(VarPlayerID.RAIDS_PARTY_GROUPHOLDER) == -1) { return null; }
        // The server supplies these independently of the party tab. CoX's pre-start
        // assembly room is inside the instance; progress > 0 means the raid has begun.
        if (client.getVarbitValue(VarbitID.RAIDS_CLIENT_INDUNGEON) != 1
            || client.getVarbitValue(VarbitID.RAIDS_CLIENT_PROGRESS) != 0) { return null; }
        party = validated(client, "CoX", client.getVarpValue(VarPlayerID.RAIDS_PARTY_GROUPHOLDER),
            Collections.singletonList(name(client.getLocalPlayer().getName())));
        if (party != null) { party.localLeader = client.getVarbitValue(VarbitID.RAIDS_CLIENT_ISLEADER) == 1; }
        return party;
    }

    private static RaidParty readNames(Client client, String raid, int controllerVar, int statusVar, int count, int lobbyWidget)
    {
        // These automatic lobby HUDs are not the manually opened party-details panel.
        Widget lobby = client.getWidget(lobbyWidget);
        if (lobby == null || lobby.isHidden()) { return null; }
        int status = client.getVarbitValue(statusVar);
        if (status != 1 && status != 2) { return null; }
        List<String> names = new ArrayList<>();
        // In-raid name varcs can still contain the previous raid's roster in the lobby.
        // The automatic lobby HUD is the current server-updated party list.
        String text = lobby.getText();
        if (text == null || text.isEmpty()) { return null; }
        String[] slots = text.split("(?i)<br\\s*/?>", -1);
        if (emptySlot(name(slots[0]))) { return null; }
        for (String slot : slots) { add(names, slot); }
        if (names.size() > count) { return null; }
        return validated(client, raid, client.getVarpValue(controllerVar), names);
    }

    private static void add(List<String> names, String raw)
    {
        String name = name(raw);
        if (!emptySlot(name) && !names.contains(name)) { names.add(name); }
    }

    private static boolean emptySlot(String name)
    {
        // The lobby draws vacant slots as a dash on some clients. It is not a player.
        return name.isEmpty() || name.equals("-");
    }

    private static RaidParty validated(Client client, String raid, int controller, List<String> names)
    {
        if (names.isEmpty() || !names.contains(name(client.getLocalPlayer().getName()))) { return null; }
        RaidParty party = new RaidParty(raid, controller, names);
        party.world = client.getWorld();
        party.localLeader = party.leader().equals(name(client.getLocalPlayer().getName()));
        return party;
    }
}
