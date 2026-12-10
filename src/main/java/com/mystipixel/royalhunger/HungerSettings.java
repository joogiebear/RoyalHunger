package com.mystipixel.royalhunger;

import java.util.Collection;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

// Immutable, Bukkit-free snapshot; swapped whole on reload so bStats never sees a partial set.
final class HungerSettings {

    static final int FULL_FOOD = 20;
    // the client only starts eating a food without can_always_eat below 20, and 19 still allows slow regen
    static final int EDIBLE_FOOD = 19;

    private final boolean whitelist;
    private final boolean fullSaturation;   // also pin saturation (fast regen)
    private final boolean allowEating;      // drop to 19 while a food is held so it can be eaten
    private final Set<String> worlds;       // lower-cased world names

    private HungerSettings(boolean whitelist, boolean fullSaturation, boolean allowEating, Set<String> worlds) {
        this.whitelist = whitelist;
        this.fullSaturation = fullSaturation;
        this.allowEating = allowEating;
        this.worlds = Set.copyOf(worlds);
    }

    static HungerSettings of(String mode, boolean fullSaturation, Collection<String> worldNames) {
        return of(mode, fullSaturation, true, worldNames);
    }

    // anything other than "whitelist" (case-insensitive) is blacklist, the safe default
    static HungerSettings of(String mode, boolean fullSaturation, boolean allowEating, Collection<String> worldNames) {
        Set<String> worlds = new HashSet<>();
        for (String w : worldNames) {
            if (w != null && !w.isBlank()) {
                worlds.add(w.trim().toLowerCase(Locale.ROOT));
            }
        }
        return new HungerSettings(isWhitelist(mode), fullSaturation, allowEating, worlds);
    }

    static boolean isWhitelist(String mode) {
        return mode != null && mode.trim().equalsIgnoreCase("whitelist");
    }

    static boolean isKnownMode(String mode) {
        return mode != null && (mode.trim().equalsIgnoreCase("whitelist") || mode.trim().equalsIgnoreCase("blacklist"));
    }

    boolean whitelist() {
        return whitelist;
    }

    String modeName() {
        return whitelist ? "whitelist" : "blacklist";
    }

    boolean fullSaturation() {
        return fullSaturation;
    }

    boolean allowEating() {
        return allowEating;
    }

    /** The food level to hold a player at where hunger is disabled. */
    int pinnedFoodLevel(boolean holdingFood) {
        return allowEating && holdingFood ? EDIBLE_FOOD : FULL_FOOD;
    }

    int listedCount() {
        return worlds.size();
    }

    boolean isListed(String worldName) {
        return worldName != null && worlds.contains(worldName.toLowerCase(Locale.ROOT));
    }

    boolean hungerDisabledIn(String worldName) {
        if (worldName == null) {
            return false;
        }
        boolean listed = isListed(worldName);
        return whitelist ? listed : !listed;
    }

    String describeScope() {
        if (whitelist) {
            return worlds.isEmpty() ? "no worlds (whitelist is empty)" : worlds.size() + " whitelisted world(s)";
        }
        return worlds.isEmpty() ? "all worlds" : "all worlds except " + worlds.size() + " blacklisted";
    }
}
