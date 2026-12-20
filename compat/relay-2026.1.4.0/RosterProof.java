package com.loohp.interactivechatdiscordsrvaddon.integration;

import java.util.*;
import java.util.function.Predicate;

public final class RosterProof {
    public static void main(String[] args) {
        UUID visible = UUID.randomUUID(), vanished = UUID.randomUUID(), duty = UUID.randomUUID();
        Predicate<UUID> hidden = id -> vanished.equals(id) || duty.equals(id);
        Map<UUID,Integer> players = new LinkedHashMap<>();
        players.put(vanished, 2);
        players.put(visible, 5);
        players.put(duty, 7);
        PublicRoster.retainVisible(players, id -> id, hidden);
        if (!players.equals(Collections.singletonMap(visible, 5))) throw new AssertionError("public rows or count");
        PublicRoster.retainVisible(players, id -> id, id -> true);
        if (!players.isEmpty()) throw new AssertionError("hidden-only roster");
        System.out.println("Roster filtering and counts passed");
    }
}
