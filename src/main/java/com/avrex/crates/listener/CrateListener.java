/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.GameMode
 *  org.bukkit.block.Block
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.block.Action
 *  org.bukkit.event.block.BlockBreakEvent
 *  org.bukkit.event.block.BlockPlaceEvent
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.inventory.EquipmentSlot
 *  org.bukkit.plugin.Plugin
 */
package com.avrex.crates.listener;

import com.avrex.crates.AvrexCrates;
import com.avrex.crates.model.Crate;
import com.avrex.crates.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.Plugin;

public class CrateListener
implements Listener {
    private final AvrexCrates plugin;

    public CrateListener(AvrexCrates plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (event.getHand() == EquipmentSlot.OFF_HAND) {
            return;
        }
        Block block = event.getClickedBlock();
        if (block == null) {
            return;
        }
        String crateId = this.plugin.getPlacedManager().getCrateIdAt(block.getLocation());
        if (crateId == null) {
            return;
        }
        event.setCancelled(true);
        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.SPECTATOR) {
            return;
        }
        Crate crate = this.plugin.getCrateManager().getCrate(crateId);
        if (crate == null) {
            MessageUtil.send((CommandSender)player, "&cBu kasa bulunamadi (yetkili /kasadm reload yapmali).");
            return;
        }
        if (!player.hasPermission("avrexcrates.use")) {
            MessageUtil.send((CommandSender)player, this.plugin.getConfig().getString("messages.no-permission", "&cYetkin yok!"));
            return;
        }
        Bukkit.getScheduler().runTask((Plugin)this.plugin, () -> this.plugin.getService().startOpen(player, crate, block.getLocation()));
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (!this.plugin.getPlacedManager().isCrateBlock(block.getLocation())) {
            return;
        }
        Player player = event.getPlayer();
        if (!player.hasPermission("avrexcrates.admin")) {
            event.setCancelled(true);
            MessageUtil.send((CommandSender)player, "&cKasa bloklarini sadece yetkililer kirabilir!");
            return;
        }
        this.plugin.getPlacedManager().remove(block.getLocation());
        this.plugin.getHologramManager().removeFor(block.getLocation());
        MessageUtil.send((CommandSender)player, "&cKasa kaldirildi.");
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onPlace(BlockPlaceEvent event) {
    }
}

