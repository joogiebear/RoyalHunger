package com.mystipixel.royalhunger;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.FoodProperties;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

/**
 * Pins the food level on {@link FoodLevelChangeEvent}. The join, respawn and world-change top-offs
 * cover a player who arrives low, since a still player fires no food event.
 *
 * <p>With allow-eating on, a player holding a food the client won't eat at a full bar (no
 * can_always_eat) is held at 19 instead of 20, so buff foods can still be eaten. The bar goes back
 * to 20 once the food leaves their hands.
 */
public final class HungerListener implements Listener {

    private static final float FULL_SATURATION = 20f;
    // matches the client's right-click repeat, so a missed first click is retried at the new level
    static final long REFRESH_TICKS = 4L;

    private final RoyalHungerPlugin plugin;

    public HungerListener(RoyalHungerPlugin plugin) {
        this.plugin = plugin;
    }

    // HIGH so we override what most plugins set; a cancelled event means the bar isn't changing anyway.
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFoodChange(FoodLevelChangeEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (!plugin.hungerDisabledIn(player.getWorld())) {
            return;
        }
        event.setFoodLevel(targetFood(player));
        if (plugin.fullSaturation()) {
            player.setSaturation(FULL_SATURATION);
        }
    }

    // the held-slot change reaches us before the client clicks, so the new level is there in time
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHeldChange(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        PlayerInventory inv = player.getInventory();
        boolean holding = blocksEating(inv.getItem(event.getNewSlot())) || blocksEating(inv.getItemInOffHand());
        refresh(player, plugin.settings().pinnedFoodLevel(holding));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSwapHands(PlayerSwapHandItemsEvent event) {
        refreshNextTick(event.getPlayer());
    }

    // eating may leave the hand empty or fire no food event (a food with no nutrition)
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onConsume(PlayerItemConsumeEvent event) {
        refreshNextTick(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onJoin(PlayerJoinEvent event) {
        topOff(event.getPlayer());
    }

    // During the event the player is still in the world they died in, and vanilla resets their food
    // once it returns, so top off a tick later, when they are standing in the respawn world.
    @EventHandler(priority = EventPriority.MONITOR)
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) {
                topOff(player);
            }
        });
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onWorldChange(PlayerChangedWorldEvent event) {
        topOff(event.getPlayer());
    }

    void topOff(Player player) {
        if (!plugin.hungerDisabledIn(player.getWorld())) {
            return;
        }
        player.setFoodLevel(targetFood(player));
        if (plugin.fullSaturation()) {
            player.setSaturation(FULL_SATURATION);
        }
        player.setExhaustion(0f);
    }

    // Catches what no event reports: an item picked up into the held slot, a plugin or command filling it.
    void refreshOnlinePlayers() {
        if (!plugin.settings().allowEating()) {
            return;
        }
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            refresh(player, targetFood(player));
        }
    }

    private void refreshNextTick(Player player) {
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) {
                refresh(player, targetFood(player));
            }
        });
    }

    // Only moves between 19 and 20, so a level another plugin set on purpose is left to the food event.
    private void refresh(Player player, int target) {
        if (!plugin.hungerDisabledIn(player.getWorld())) {
            return;
        }
        int level = player.getFoodLevel();
        if (level == target || (level != HungerSettings.FULL_FOOD && level != HungerSettings.EDIBLE_FOOD)) {
            return;
        }
        player.setFoodLevel(target);
        if (target == HungerSettings.FULL_FOOD && plugin.fullSaturation()) {
            player.setSaturation(FULL_SATURATION);
        }
    }

    private int targetFood(Player player) {
        PlayerInventory inv = player.getInventory();
        boolean holding = blocksEating(inv.getItemInMainHand()) || blocksEating(inv.getItemInOffHand());
        return plugin.settings().pinnedFoodLevel(holding);
    }

    // Vanilla gates only items with both a consumable and a food component on the hunger bar.
    static boolean blocksEating(ItemStack item) {
        if (item == null || item.isEmpty() || !item.hasData(DataComponentTypes.CONSUMABLE)) {
            return false;
        }
        FoodProperties food = item.getData(DataComponentTypes.FOOD);
        return food != null && !food.canAlwaysEat();
    }
}
