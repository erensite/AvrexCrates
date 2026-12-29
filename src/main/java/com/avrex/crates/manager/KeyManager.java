/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.configuration.file.YamlConfiguration
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.plugin.Plugin
 */
package com.avrex.crates.manager;

import com.avrex.crates.AvrexCrates;
import com.avrex.crates.model.Crate;
import com.avrex.crates.model.KeyDef;
import com.avrex.crates.util.ItemUtil;
import com.avrex.crates.util.MessageUtil;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

public class KeyManager {
    private final AvrexCrates plugin;
    private final File dataFile;
    private final Map<UUID, Map<String, Integer>> virtualKeys = new ConcurrentHashMap<UUID, Map<String, Integer>>();

    public KeyManager(AvrexCrates plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "data.yml");
    }

    public void load() {
        this.virtualKeys.clear();
        if (!this.dataFile.exists()) {
            return;
        }
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration((File)this.dataFile);
        ConfigurationSection section = cfg.getConfigurationSection("virtual-keys");
        if (section == null) {
            return;
        }
        for (String uuidStr : section.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(uuidStr);
                ConcurrentHashMap<String, Integer> map = new ConcurrentHashMap<String, Integer>();
                ConfigurationSection sub = section.getConfigurationSection(uuidStr);
                if (sub != null) {
                    for (String crateId : sub.getKeys(false)) {
                        map.put(crateId, sub.getInt(crateId, 0));
                    }
                }
                this.virtualKeys.put(uuid, map);
            }
            catch (IllegalArgumentException illegalArgumentException) {}
        }
    }

    public synchronized void save() {
        try {
            if (!this.dataFile.getParentFile().exists()) {
                this.dataFile.getParentFile().mkdirs();
            }
            YamlConfiguration cfg = YamlConfiguration.loadConfiguration((File)this.dataFile);
            cfg.set("virtual-keys", null);
            for (Map.Entry<UUID, Map<String, Integer>> e : this.virtualKeys.entrySet()) {
                for (Map.Entry<String, Integer> k : e.getValue().entrySet()) {
                    if (k.getValue() <= 0) continue;
                    cfg.set("virtual-keys." + String.valueOf(e.getKey()) + "." + k.getKey(), (Object)k.getValue());
                }
            }
            cfg.save(this.dataFile);
        }
        catch (IOException ex) {
            this.plugin.getLogger().warning("data.yml kaydedilemedi: " + ex.getMessage());
        }
    }

    public void saveAsync() {
        Bukkit.getScheduler().runTaskAsynchronously((Plugin)this.plugin, this::save);
    }

    public int getVirtual(UUID uuid, String crateId) {
        Map<String, Integer> map = this.virtualKeys.get(uuid);
        return map == null ? 0 : map.getOrDefault(crateId, 0);
    }

    public void setVirtual(UUID uuid, String crateId, int amount) {
        this.virtualKeys.computeIfAbsent(uuid, k -> new ConcurrentHashMap()).put(crateId, Math.max(0, amount));
        this.saveAsync();
    }

    public void addVirtual(UUID uuid, String crateId, int amount) {
        this.setVirtual(uuid, crateId, this.getVirtual(uuid, crateId) + amount);
    }

    public void removeVirtual(UUID uuid, String crateId, int amount) {
        this.setVirtual(uuid, crateId, this.getVirtual(uuid, crateId) - amount);
    }

    public Map<String, Integer> getAllVirtual(UUID uuid) {
        Map<String, Integer> map = this.virtualKeys.get(uuid);
        return map == null ? Map.of() : new HashMap<String, Integer>(map);
    }

    public void resetAll(UUID uuid) {
        this.virtualKeys.remove(uuid);
        this.saveAsync();
    }

    public boolean matchesKey(ItemStack item, KeyDef key) {
        String id;
        if (item == null || key == null) {
            return false;
        }
        if (item.getType().isAir()) {
            return false;
        }
        if (!key.getItemsAdderId().isBlank() && (id = ItemUtil.customIdOf(item, "itemsadder")).equals(key.getItemsAdderId())) {
            return true;
        }
        if (!key.getNexoId().isBlank() && (id = ItemUtil.customIdOf(item, "nexo")).equals(key.getNexoId())) {
            return true;
        }
        if (!key.getOraxenId().isBlank() && (id = ItemUtil.customIdOf(item, "oraxen")).equals(key.getOraxenId())) {
            return true;
        }
        Material mat = Material.matchMaterial((String)key.getMaterial());
        if (mat != null && item.getType() == mat) {
            if (key.getItemsAdderId().isBlank() && key.getNexoId().isBlank() && key.getOraxenId().isBlank()) {
                String plainName = this.getPlainName(item);
                String expected = MessageUtil.plain(key.getDisplayName());
                return plainName.equalsIgnoreCase(expected);
            }
            return false;
        }
        return false;
    }

    private String getPlainName(ItemStack item) {
        if (!item.hasItemMeta() || item.getItemMeta() == null) {
            return "";
        }
        ItemMeta meta = item.getItemMeta();
        if (meta.displayName() != null) {
            return PlainTextComponentSerializer.plainText().serialize(meta.displayName());
        }
        return "";
    }

    public int countPhysical(Player player, KeyDef key) {
        int total = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (!this.matchesKey(item, key)) continue;
            total += item.getAmount();
        }
        return total;
    }

    public boolean takePhysical(Player player, KeyDef key, int amount) {
        int remaining = amount;
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length && remaining > 0; ++i) {
            ItemStack item = contents[i];
            if (!this.matchesKey(item, key)) continue;
            if (item.getAmount() <= remaining) {
                remaining -= item.getAmount();
                player.getInventory().setItem(i, null);
                continue;
            }
            item.setAmount(item.getAmount() - remaining);
            remaining = 0;
        }
        player.updateInventory();
        return remaining <= 0;
    }

    public boolean givePhysical(Player player, KeyDef key, int amount) {
        ItemStack stack = key.toItemStack(amount);
        HashMap leftover = player.getInventory().addItem(new ItemStack[]{stack});
        boolean full = leftover.isEmpty();
        if (!full) {
            for (ItemStack drop : leftover.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), drop);
            }
        }
        return full;
    }

    public int getKeys(Player player, Crate crate) {
        if (crate.getKey() == null) {
            return 0;
        }
        if (crate.getKey().isVirtual()) {
            return this.getVirtual(player.getUniqueId(), crate.getId());
        }
        return this.countPhysical(player, crate.getKey());
    }

    public int getKeys(OfflinePlayer player, Crate crate) {
        if (player.getPlayer() != null) {
            return this.getKeys(player.getPlayer(), crate);
        }
        if (crate.getKey() != null && crate.getKey().isVirtual()) {
            return this.getVirtual(player.getUniqueId(), crate.getId());
        }
        return 0;
    }

    public boolean hasKeys(Player player, Crate crate, int amount) {
        return this.getKeys(player, crate) >= amount;
    }

    public boolean consume(Player player, Crate crate, int amount) {
        if (!this.hasKeys(player, crate, amount)) {
            return false;
        }
        if (crate.getKey().isVirtual()) {
            this.removeVirtual(player.getUniqueId(), crate.getId(), amount);
        } else {
            this.takePhysical(player, crate.getKey(), amount);
        }
        return true;
    }

    public void give(Player player, Crate crate, int amount) {
        if (crate.getKey() == null) {
            return;
        }
        if (crate.getKey().isVirtual()) {
            this.addVirtual(player.getUniqueId(), crate.getId(), amount);
        } else {
            this.givePhysical(player, crate.getKey(), amount);
        }
    }

    public void give(OfflinePlayer player, Crate crate, int amount) {
        if (player.getPlayer() != null) {
            this.give(player.getPlayer(), crate, amount);
        } else if (crate.getKey() != null && crate.getKey().isVirtual()) {
            this.addVirtual(player.getUniqueId(), crate.getId(), amount);
        }
    }

    public boolean take(Player player, Crate crate, int amount) {
        if (crate.getKey() == null) {
            return false;
        }
        if (crate.getKey().isVirtual()) {
            if (this.getVirtual(player.getUniqueId(), crate.getId()) < amount) {
                return false;
            }
            this.removeVirtual(player.getUniqueId(), crate.getId(), amount);
            return true;
        }
        return this.takePhysical(player, crate.getKey(), amount);
    }

    public void set(Player player, Crate crate, int amount) {
        if (crate.getKey() == null) {
            return;
        }
        if (crate.getKey().isVirtual()) {
            this.setVirtual(player.getUniqueId(), crate.getId(), amount);
        } else {
            int current = this.countPhysical(player, crate.getKey());
            if (amount > current) {
                this.givePhysical(player, crate.getKey(), amount - current);
            } else if (amount < current) {
                this.takePhysical(player, crate.getKey(), current - amount);
            }
        }
    }
}

