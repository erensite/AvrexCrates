package com.avrex.crates;

import com.avrex.crates.gui.CrateGui;
import com.avrex.crates.model.Crate;
import com.avrex.crates.model.Reward;
import com.avrex.crates.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Kasa acma akisi: yetki -> para -> anahtar -> bekleme -> animasyon -> odul.
 * Animasyon tipleri: tek-atama (aninda), hizli-donme, yavas-donme, secilebilir.
 */
public class CrateService {

    private final AvrexCrates plugin;
    private final Set<UUID> opening = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Long> cooldowns = new ConcurrentHashMap<>();
    private final Random random = new Random();

    public CrateService(AvrexCrates plugin) {
        this.plugin = plugin;
    }

    public boolean isOpening(UUID uuid) { return opening.contains(uuid); }

    /**
     * Kasayi acmayi baslatir. Basarili baslatildiysa true.
     * Bloktan aciliyorsa blockLoc verilir (efekt icin), komuttan ise null.
     */
    public boolean startOpen(Player player, Crate crate, Location blockLoc) {
        if (crate == null) return false;
        if (!crate.isEnabled()) {
            MessageUtil.send(player, msg("crate-disabled"));
            return false;
        }
        if (!crate.getPermission().isBlank() && !player.hasPermission(crate.getPermission())) {
            MessageUtil.send(player, msg("no-permission"));
            return false;
        }
        if (opening.contains(player.getUniqueId())) {
            MessageUtil.send(player, msg("already-opening"));
            return false;
        }
        // Bekleme suresi
        if (crate.getCooldownSeconds() > 0) {
            long last = cooldowns.getOrDefault(player.getUniqueId(), 0L);
            long elapsed = (System.currentTimeMillis() - last) / 1000;
            long remaining = crate.getCooldownSeconds() - elapsed;
            if (remaining > 0) {
                MessageUtil.send(player, msg("cooldown"), Map.of("seconds", String.valueOf(remaining)));
                return false;
            }
        }
        // Para
        if (crate.getMoneyCost() > 0) {
            if (!VaultHook.hasEconomy()) {
                // Vault yoksa para sarti atlanir (uyari loglanir)
            } else if (!VaultHook.has(player, crate.getMoneyCost())) {
                MessageUtil.send(player, msg("need-money"),
                        Map.of("amount", String.format("%,.0f", crate.getMoneyCost())));
                return false;
            }
        }
        // Anahtar
        int required = Math.max(1, crate.getRequiredKeys());
        if (crate.getKey() != null && !plugin.getKeyManager().hasKeys(player, crate, required)) {
            int have = plugin.getKeyManager().getKeys(player, crate);
            MessageUtil.send(player, msg("no-key"), Map.of(
                    "amount", String.valueOf(required),
                    "key", MessageUtil.plain(crate.getKey().getDisplayName()),
                    "have", String.valueOf(have)));
            playSound(player, "no-key");
            return false;
        }
        if (crate.getRewards().isEmpty()) {
            MessageUtil.send(player, "&cBu kasada odul yok! (Yoneticiye bildir)");
            return false;
        }

        // Maliyeti kes
        if (crate.getMoneyCost() > 0 && VaultHook.hasEconomy()) {
            VaultHook.withdraw(player, crate.getMoneyCost());
        }
        if (crate.getKey() != null) {
            plugin.getKeyManager().consume(player, crate, required);
        }
        cooldowns.put(player.getUniqueId(), System.currentTimeMillis());
        opening.add(player.getUniqueId());

        MessageUtil.send(player, msg("opening"), Map.of("crate", MessageUtil.plain(crate.getDisplayName())));
        playSound(player, "open-start");
        if (blockLoc != null) spawnParticles(blockLoc, Particle.CRIT);

        String anim = crate.getAnimation() == null ? "hizli-donme" : crate.getAnimation().toLowerCase(Locale.ROOT);
        switch (anim) {
            case "secilebilir" -> startSelective(player, crate);
            case "yavas-donme" -> startSpin(player, crate, blockLoc, 24, 6);
            case "tek-atama" -> {
                Reward reward = crate.pickRandom(random);
                finishOpen(player, crate, reward, blockLoc);
            }
            default -> startSpin(player, crate, blockLoc, plugin.getConfig().getInt("animation.spin-steps", 30),
                    plugin.getConfig().getInt("animation.spin-delay-ticks", 3));
        }
        return true;
    }

    // ------------------------------------------------------------
    private void startSelective(Player player, Crate crate) {
        List<Reward> offer = crate.pickOffer(random, 3);
        CrateGui gui = new CrateGui(plugin);
        gui.setCrateId(crate.getId());
        gui.getOffer().addAll(offer);
        // Oyuncu secene kadar opening'de kalir; secince GuiListener finish cagirir
        Bukkit.getScheduler().runTask(plugin, () -> gui.open(player, CrateGui.Screen.OPENING));
    }

    public void finishSelective(Player player, Crate crate, Reward reward) {
        finishOpen(player, crate, reward, null);
    }

    // ------------------------------------------------------------
    private void startSpin(Player player, Crate crate, Location blockLoc, int steps, int delayTicks) {
        Reward winner = crate.pickRandom(random);
        List<Reward> poolList = new ArrayList<>(crate.getRewards().values());
        if (poolList.isEmpty()) poolList.add(winner);
        final List<Reward> pool = poolList;

        // Animasyon GUI'si: 27 slot, ortada gosterilen odul doner
        CrateGui gui = new CrateGui(plugin);
        gui.setCrateId(crate.getId());
        org.bukkit.inventory.Inventory inv = Bukkit.createInventory(gui, 27,
                "§8" + CrateGui.strip(crate.getDisplayName()) + " §7| §aAciliyor");
        for (int i = 0; i < 27; i++) inv.setItem(i, GuiUtilFiller());
        gui.getOffer().add(winner);
        // Holder screen'i OPENING olarak isaretle (tick sesleri icin)
        try {
            var field = CrateGui.class.getDeclaredField("screen");
            field.setAccessible(true);
            field.set(gui, CrateGui.Screen.OPENING);
            var invField = CrateGui.class.getDeclaredField("inventory");
            invField.setAccessible(true);
            invField.set(gui, inv);
        } catch (Exception ignored) {}

        Bukkit.getScheduler().runTask(plugin, () -> player.openInventory(inv));

        final int[] step = {0};
        Bukkit.getScheduler().runTaskTimer(plugin, task -> {
            if (!player.isOnline()) { task.cancel(); opening.remove(player.getUniqueId()); return; }
            if (step[0] >= steps) {
                task.cancel();
                // Son odulu ortada goster ve bitir
                inv.setItem(13, winner.toItemStack());
                playSound(player, "win");
                if (winner.getChance() <= plugin.getConfig().getDouble("rewards.broadcast-threshold", 5.0)) {
                    playSound(player, "win-rare");
                }
                if (blockLoc != null) spawnParticles(blockLoc, Particle.FIREWORK);
                long displayMs = plugin.getConfig().getInt("animation.reward-display-seconds", 3) * 1000L;
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    if (player.isOnline()) {
                        player.closeInventory();
                        finishOpen(player, crate, winner, blockLoc);
                    } else {
                        opening.remove(player.getUniqueId());
                        deliverRewardOffline(player, crate, winner);
                    }
                }, Math.max(20L, displayMs / 50));
                return;
            }
            Reward showing;
            if (step[0] == steps - 1) showing = winner;
            else showing = pool.get(random.nextInt(pool.size()));
            inv.setItem(13, showing.toItemStack());
            playSound(player, step[0] % 3 == 0 ? "tick" : "spinning");
            if (blockLoc != null && step[0] % 4 == 0) spawnParticles(blockLoc, Particle.ENCHANT);
            step[0]++;
        }, 1L, Math.max(1L, delayTicks));
    }

    private ItemStack GuiUtilFiller() {
        return com.avrex.crates.gui.GuiUtil.filler(org.bukkit.Material.GRAY_STAINED_GLASS_PANE);
    }

    // ------------------------------------------------------------
    public void finishOpen(Player player, Crate crate, Reward reward, Location blockLoc) {
        opening.remove(player.getUniqueId());
        if (reward == null) return;
        deliverReward(player, crate, reward, blockLoc);
    }

    private void deliverRewardOffline(Player player, Crate crate, Reward reward) {
        // Oyuncu animasyon sirasinda ciktiysa odul kaybolmasin: komutlari konsoldan calistir
        runRewardCommands(player.getName(), reward);
    }

    public void deliverReward(Player player, Crate crate, Reward reward, Location blockLoc) {
        // Esyayi ver
        ItemStack item = reward.toItemStack();
        Map<Integer, ItemStack> leftover = player.getInventory().addItem(item.clone());
        boolean dropped = false;
        if (!leftover.isEmpty()) {
            for (ItemStack drop : leftover.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), drop);
            }
            dropped = true;
            if (plugin.getConfig().getBoolean("rewards.drop-if-full", true)) {
                MessageUtil.send(player, msg("inventory-full"));
            }
        }
        // Komut odulleri
        runRewardCommands(player.getName(), reward);

        String rewardName = MessageUtil.plain(reward.getDisplayName());
        MessageUtil.send(player, msg("won"), Map.of("reward", rewardName));
        playSound(player, "win");
        if (blockLoc != null) spawnParticles(blockLoc, Particle.FIREWORK);

        boolean shouldBroadcast = reward.isBroadcast()
                || reward.getChance() <= plugin.getConfig().getDouble("rewards.broadcast-threshold", 5.0);
        if (shouldBroadcast) {
            String bc = msg("won-broadcast")
                    .replace("%player%", player.getName())
                    .replace("%crate%", MessageUtil.plain(crate.getDisplayName()))
                    .replace("%reward%", rewardName);
            Bukkit.broadcast(MessageUtil.color(bc));
        }
    }

    private void runRewardCommands(String playerName, Reward reward) {
        for (String cmd : reward.getCommands()) {
            if (cmd == null || cmd.isBlank()) continue;
            String resolved = cmd.replace("%player%", playerName);
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), resolved);
        }
    }

    // ------------------------------------------------------------
    public void spawnParticles(Location blockLoc, Particle particle) {
        if (blockLoc == null || blockLoc.getWorld() == null) return;
        Location center = blockLoc.clone().add(0.5, 1.0, 0.5);
        try {
            blockLoc.getWorld().spawnParticle(particle, center, 25, 0.4, 0.4, 0.4, 0.1);
        } catch (Exception ignored) {}
    }

    public void playSound(Player player, String key) {
        String soundName = plugin.getConfig().getString("sounds." + key, "");
        if (soundName == null || soundName.isBlank()) return;
        try {
            Sound sound = Sound.valueOf(soundName.toUpperCase(Locale.ROOT));
            player.playSound(player.getLocation(), sound, 1.0f, 1.0f);
        } catch (IllegalArgumentException ignored) {}
    }

    public void playSoundAt(Location loc, String key) {
        String soundName = plugin.getConfig().getString("sounds." + key, "");
        if (soundName == null || soundName.isBlank()) return;
        try {
            Sound sound = Sound.valueOf(soundName.toUpperCase(Locale.ROOT));
            loc.getWorld().playSound(loc, sound, 1.0f, 1.0f);
        } catch (Exception ignored) {}
    }

    private String msg(String key) {
        String prefix = plugin.getConfig().getString("plugin-prefix", "");
        String text = plugin.getConfig().getString("messages." + key, key);
        return prefix + text;
    }

    /** Komutla dogrudan odul ver (admin /kasadm odulver) */
    public void giveReward(CommandSender executor, Player target, Crate crate, Reward reward) {
        deliverReward(target, crate, reward, null);
    }
}
