/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.Component
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.Particle
 *  org.bukkit.Sound
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.InventoryHolder
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.plugin.Plugin
 */
package com.avrex.crates;

import com.avrex.crates.AvrexCrates;
import com.avrex.crates.VaultHook;
import com.avrex.crates.gui.CrateGui;
import com.avrex.crates.gui.GuiUtil;
import com.avrex.crates.model.Crate;
import com.avrex.crates.model.Reward;
import com.avrex.crates.util.MessageUtil;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public class CrateService {
    private final AvrexCrates plugin;
    private final Set<UUID> opening = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Long> cooldowns = new ConcurrentHashMap<UUID, Long>();
    private final Random random = new Random();

    public CrateService(AvrexCrates plugin) {
        this.plugin = plugin;
    }

    public boolean isOpening(UUID uuid) {
        return this.opening.contains(uuid);
    }

    public boolean startOpen(Player player, Crate crate, Location blockLoc) {
        String anim;
        if (crate == null) {
            return false;
        }
        if (!crate.isEnabled()) {
            MessageUtil.send((CommandSender)player, this.msg("crate-disabled"));
            return false;
        }
        if (!crate.getPermission().isBlank() && !player.hasPermission(crate.getPermission())) {
            MessageUtil.send((CommandSender)player, this.msg("no-permission"));
            return false;
        }
        if (this.opening.contains(player.getUniqueId())) {
            MessageUtil.send((CommandSender)player, this.msg("already-opening"));
            return false;
        }
        if (crate.getCooldownSeconds() > 0) {
            long last = this.cooldowns.getOrDefault(player.getUniqueId(), 0L);
            long elapsed = (System.currentTimeMillis() - last) / 1000L;
            long remaining = (long)crate.getCooldownSeconds() - elapsed;
            if (remaining > 0L) {
                MessageUtil.send((CommandSender)player, this.msg("cooldown"), Map.of("seconds", String.valueOf(remaining)));
                return false;
            }
        }
        if (crate.getMoneyCost() > 0.0 && VaultHook.hasEconomy() && !VaultHook.has((OfflinePlayer)player, crate.getMoneyCost())) {
            MessageUtil.send((CommandSender)player, this.msg("need-money"), Map.of("amount", String.format("%,.0f", crate.getMoneyCost())));
            return false;
        }
        int required = Math.max(1, crate.getRequiredKeys());
        if (crate.getKey() != null && !this.plugin.getKeyManager().hasKeys(player, crate, required)) {
            int have = this.plugin.getKeyManager().getKeys(player, crate);
            MessageUtil.send((CommandSender)player, this.msg("no-key"), Map.of("amount", String.valueOf(required), "key", MessageUtil.plain(crate.getKey().getDisplayName()), "have", String.valueOf(have)));
            this.playSound(player, "no-key");
            return false;
        }
        if (crate.getRewards().isEmpty()) {
            MessageUtil.send((CommandSender)player, "&cBu kasada odul yok! (Yoneticiye bildir)");
            return false;
        }
        if (crate.getMoneyCost() > 0.0 && VaultHook.hasEconomy()) {
            VaultHook.withdraw((OfflinePlayer)player, crate.getMoneyCost());
        }
        if (crate.getKey() != null) {
            this.plugin.getKeyManager().consume(player, crate, required);
        }
        this.cooldowns.put(player.getUniqueId(), System.currentTimeMillis());
        this.opening.add(player.getUniqueId());
        MessageUtil.send((CommandSender)player, this.msg("opening"), Map.of("crate", MessageUtil.plain(crate.getDisplayName())));
        this.playSound(player, "open-start");
        if (blockLoc != null) {
            this.spawnParticles(blockLoc, Particle.CRIT);
        }
        switch (anim = crate.getAnimation() == null ? "hizli-donme" : crate.getAnimation().toLowerCase(Locale.ROOT)) {
            case "secilebilir": {
                this.startSelective(player, crate);
                break;
            }
            case "yavas-donme": {
                this.startSpin(player, crate, blockLoc, 24, 6);
                break;
            }
            case "tek-atama": {
                Reward reward = crate.pickRandom(this.random);
                this.finishOpen(player, crate, reward, blockLoc);
                break;
            }
            default: {
                this.startSpin(player, crate, blockLoc, this.plugin.getConfig().getInt("animation.spin-steps", 30), this.plugin.getConfig().getInt("animation.spin-delay-ticks", 3));
            }
        }
        return true;
    }

    private void startSelective(Player player, Crate crate) {
        List<Reward> offer = crate.pickOffer(this.random, 3);
        CrateGui gui = new CrateGui(this.plugin);
        gui.setCrateId(crate.getId());
        gui.getOffer().addAll(offer);
        Bukkit.getScheduler().runTask((Plugin)this.plugin, () -> gui.open(player, CrateGui.Screen.OPENING));
    }

    public void finishSelective(Player player, Crate crate, Reward reward) {
        this.finishOpen(player, crate, reward, null);
    }

    private void startSpin(Player player, Crate crate, Location blockLoc, int steps, int delayTicks) {
        Reward winner = crate.pickRandom(this.random);
        ArrayList<Reward> poolList = new ArrayList<Reward>(crate.getRewards().values());
        if (poolList.isEmpty()) {
            poolList.add(winner);
        }
        ArrayList<Reward> pool = poolList;
        CrateGui gui = new CrateGui(this.plugin);
        gui.setCrateId(crate.getId());
        Inventory inv = Bukkit.createInventory((InventoryHolder)gui, (int)27, (String)("\u00a78" + CrateGui.strip(crate.getDisplayName()) + " \u00a77| \u00a7aAciliyor"));
        for (int i = 0; i < 27; ++i) {
            inv.setItem(i, this.GuiUtilFiller());
        }
        gui.getOffer().add(winner);
        try {
            Field field = CrateGui.class.getDeclaredField("screen");
            field.setAccessible(true);
            field.set(gui, (Object)CrateGui.Screen.OPENING);
            Field invField = CrateGui.class.getDeclaredField("inventory");
            invField.setAccessible(true);
            invField.set(gui, inv);
        }
        catch (Exception field) {
            // empty catch block
        }
        Bukkit.getScheduler().runTask((Plugin)this.plugin, () -> player.openInventory(inv));
        int[] step = new int[]{0};
        Bukkit.getScheduler().runTaskTimer((Plugin)this.plugin, task -> {
            if (!player.isOnline()) {
                task.cancel();
                this.opening.remove(player.getUniqueId());
                return;
            }
            if (step[0] >= steps) {
                task.cancel();
                inv.setItem(13, winner.toItemStack());
                this.playSound(player, "win");
                if (winner.getChance() <= this.plugin.getConfig().getDouble("rewards.broadcast-threshold", 5.0)) {
                    this.playSound(player, "win-rare");
                }
                if (blockLoc != null) {
                    this.spawnParticles(blockLoc, Particle.FIREWORK);
                }
                long displayMs = (long)this.plugin.getConfig().getInt("animation.reward-display-seconds", 3) * 1000L;
                Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
                    if (player.isOnline()) {
                        player.closeInventory();
                        this.finishOpen(player, crate, winner, blockLoc);
                    } else {
                        this.opening.remove(player.getUniqueId());
                        this.deliverRewardOffline(player, crate, winner);
                    }
                }, Math.max(20L, displayMs / 50L));
                return;
            }
            Reward showing = step[0] == steps - 1 ? winner : (Reward)pool.get(this.random.nextInt(pool.size()));
            inv.setItem(13, showing.toItemStack());
            this.playSound(player, step[0] % 3 == 0 ? "tick" : "spinning");
            if (blockLoc != null && step[0] % 4 == 0) {
                this.spawnParticles(blockLoc, Particle.ENCHANT);
            }
            step[0] = step[0] + 1;
        }, 1L, Math.max(1L, (long)delayTicks));
    }

    private ItemStack GuiUtilFiller() {
        return GuiUtil.filler(Material.GRAY_STAINED_GLASS_PANE);
    }

    public void finishOpen(Player player, Crate crate, Reward reward, Location blockLoc) {
        this.opening.remove(player.getUniqueId());
        if (reward == null) {
            return;
        }
        this.deliverReward(player, crate, reward, blockLoc);
    }

    private void deliverRewardOffline(Player player, Crate crate, Reward reward) {
        this.runRewardCommands(player.getName(), reward);
    }

    public void deliverReward(Player player, Crate crate, Reward reward, Location blockLoc) {
        boolean shouldBroadcast;
        ItemStack item = reward.toItemStack();
        HashMap leftover = player.getInventory().addItem(new ItemStack[]{item.clone()});
        boolean dropped = false;
        if (!leftover.isEmpty()) {
            for (ItemStack drop : leftover.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), drop);
            }
            dropped = true;
            if (this.plugin.getConfig().getBoolean("rewards.drop-if-full", true)) {
                MessageUtil.send((CommandSender)player, this.msg("inventory-full"));
            }
        }
        this.runRewardCommands(player.getName(), reward);
        String rewardName = MessageUtil.plain(reward.getDisplayName());
        MessageUtil.send((CommandSender)player, this.msg("won"), Map.of("reward", rewardName));
        this.playSound(player, "win");
        if (blockLoc != null) {
            this.spawnParticles(blockLoc, Particle.FIREWORK);
        }
        boolean bl = shouldBroadcast = reward.isBroadcast() || reward.getChance() <= this.plugin.getConfig().getDouble("rewards.broadcast-threshold", 5.0);
        if (shouldBroadcast) {
            String bc = this.msg("won-broadcast").replace("%player%", player.getName()).replace("%crate%", MessageUtil.plain(crate.getDisplayName())).replace("%reward%", rewardName);
            Bukkit.broadcast((Component)MessageUtil.color(bc));
        }
    }

    private void runRewardCommands(String playerName, Reward reward) {
        for (String cmd : reward.getCommands()) {
            if (cmd == null || cmd.isBlank()) continue;
            String resolved = cmd.replace("%player%", playerName);
            Bukkit.dispatchCommand((CommandSender)Bukkit.getConsoleSender(), (String)resolved);
        }
    }

    public void spawnParticles(Location blockLoc, Particle particle) {
        if (blockLoc == null || blockLoc.getWorld() == null) {
            return;
        }
        Location center = blockLoc.clone().add(0.5, 1.0, 0.5);
        try {
            blockLoc.getWorld().spawnParticle(particle, center, 25, 0.4, 0.4, 0.4, 0.1);
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    public void playSound(Player player, String key) {
        String soundName = this.plugin.getConfig().getString("sounds." + key, "");
        if (soundName == null || soundName.isBlank()) {
            return;
        }
        try {
            Sound sound = Sound.valueOf((String)soundName.toUpperCase(Locale.ROOT));
            player.playSound(player.getLocation(), sound, 1.0f, 1.0f);
        }
        catch (IllegalArgumentException illegalArgumentException) {
            // empty catch block
        }
    }

    public void playSoundAt(Location loc, String key) {
        String soundName = this.plugin.getConfig().getString("sounds." + key, "");
        if (soundName == null || soundName.isBlank()) {
            return;
        }
        try {
            Sound sound = Sound.valueOf((String)soundName.toUpperCase(Locale.ROOT));
            loc.getWorld().playSound(loc, sound, 1.0f, 1.0f);
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private String msg(String key) {
        String prefix = this.plugin.getConfig().getString("plugin-prefix", "");
        String text = this.plugin.getConfig().getString("messages." + key, key);
        return prefix + text;
    }

    public void giveReward(CommandSender executor, Player target, Crate crate, Reward reward) {
        this.deliverReward(target, crate, reward, null);
    }
}

