package com.visualreadycheck;

import net.runelite.client.party.messages.PartyMemberMessage;

/** Sender identity is supplied by RuneLite's party transport, never by the payload. */
public class VisualReadyCheckMessage extends PartyMemberMessage
{
    int version = 3;
    boolean leader;
    long partyId;
    String action;
    String checkId;
    String raidKey;
    long startedAt;
    int durationSeconds;
    long[] members;
}
