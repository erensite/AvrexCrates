package com.avrex.crates.listener;

import com.avrex.crates.AvrexCrates;
import com.avrex.crates.model.Crate;
import com.avrex.crates.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

public class CrateListener implements Listener {

    private final AvrexCrates plugin;

    public CrateListener(AvrexCrates plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getHand() == EquipmentSlot.OFF_HAND) return;
        Block block = event.getClickedBlock();
        if (block == null) return;
        String crateId = plugin.getPlacedManager().getCrateIdAt(block.getLocation());
        if (crateId == null) return;

        event.setCancelled(true);
        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.SPECTATOR) return;

        Crate crate = plugin.getCrateManager().getCrate(crateId);
        if (crate == null) {
            MessageUtil.send(player, "&cBu kasa bulunamadi (yetkili /kasadm reload yapmali).");
            return;
        }
        if (!player.hasPermission("avrexcrates.use")) {
            MessageUtil.send(player, plugin.getConfig().getString("messages.no-permission", "&cYetkin yok!"));
            return;
        }
        Bukkit.getScheduler().runTask(plugin, () -> plugin.getService().startOpen(player, crate, block.getLocation()));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (!plugin.getPlacedManager().isCrateBlock(block.getLocation())) return;
        Player player = event.getPlayer();
        if (!player.hasPermission("avrexcrates.admin")) {
            event.setCancelled(true);
            MessageUtil.send(player, "&cKasa bloklarini sadece yetkililer kirabilir!");
            return;
        }
        // Yetkili kirarsa kasayi kaldir + hologrami temizle
        plugin.getPlacedManager().remove(block.getLocation());
        plugin.getHologramManager().removeFor(block.getLocation());
        MessageUtil.send(player, "&cKasa kaldirildi.");
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        // Kasa blogu normal yerlestirilebilir, ancak placed kaydi yoksa
        // oyuncu kendi chest'ini koyabilir. Sorun yok.
    }
}
