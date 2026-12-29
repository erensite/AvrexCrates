package com.avrex.crates.manager;

import com.avrex.crates.AvrexCrates;
import com.avrex.crates.model.Crate;
import com.avrex.crates.model.KeyDef;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sanal anahtarlar data.yml'de saklanir.
 * Fiziksel anahtarlar oyuncunun envanterinden sayilir.
 */
public class KeyManager {

    private final AvrexCrates plugin;
    private final File dataFile;
    private final Map<UUID, Map<String, Integer>> virtualKeys = new ConcurrentHashMap<>();

    public KeyManager(AvrexCrates plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "data.yml");
    }

    public void load() {
        virtualKeys.clear();
        if (!dataFile.exists()) return;
        FileConfiguration cfg = YamlConfiguration.loadConfiguration(dataFile);
        var section = cfg.getConfigurationSection("virtual-keys");
        if (section == null) return;
        for (String uuidStr : section.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(uuidStr);
                Map<String, Integer> map = new ConcurrentHashMap<>();
                var sub = section.getConfigurationSection(uuidStr);
                if (sub != null) {
                    for (String crateId : sub.getKeys(false)) {
                        map.put(crateId, sub.getInt(crateId, 0));
                    }
                }
                virtualKeys.put(uuid, map);
            } catch (IllegalArgumentException ignored) {}
        }
    }

    public synchronized void save() {
        try {
            if (!dataFile.getParentFile().exists()) dataFile.getParentFile().mkdirs();
            FileConfiguration cfg = YamlConfiguration.loadConfiguration(dataFile);
            cfg.set("virtual-keys", null);
            for (Map.Entry<UUID, Map<String, Integer>> e : virtualKeys.entrySet()) {
                for (Map.Entry<String, Integer> k : e.getValue().entrySet()) {
                    if (k.getValue() > 0) {
                        cfg.set("virtual-keys." + e.getKey() + "." + k.getKey(), k.getValue());
                    }
                }
            }
            cfg.save(dataFile);
        } catch (IOException ex) {
            plugin.getLogger().warning("data.yml kaydedilemedi: " + ex.getMessage());
        }
    }

    public void saveAsync() {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, this::save);
    }

    // ------------------------------------------------------------
    //  SANAL ANAHTAR
    // ------------------------------------------------------------
    public int getVirtual(UUID uuid, String crateId) {
        Map<String, Integer> map = virtualKeys.get(uuid);
        return map == null ? 0 : map.getOrDefault(crateId, 0);
    }

    public void setVirtual(UUID uuid, String crateId, int amount) {
        virtualKeys.computeIfAbsent(uuid, k -> new ConcurrentHashMap<>())
                .put(crateId, Math.max(0, amount));
        saveAsync();
    }

    public void addVirtual(UUID uuid, String crateId, int amount) {
        setVirtual(uuid, crateId, getVirtual(uuid, crateId) + amount);
    }

    public void removeVirtual(UUID uuid, String crateId, int amount) {
        setVirtual(uuid, crateId, getVirtual(uuid, crateId) - amount);
    }

    public Map<String, Integer> getAllVirtual(UUID uuid) {
        Map<String, Integer> map = virtualKeys.get(uuid);
        return map == null ? Map.of() : new HashMap<>(map);
    }

    public void resetAll(UUID uuid) {
        virtualKeys.remove(uuid);
        saveAsync();
    }

    // ------------------------------------------------------------
    //  FIZIKSEL ANAHTAR (envanter sayimi)
    // ------------------------------------------------------------
    public boolean matchesKey(ItemStack item, KeyDef key) {
        if (item == null || key == null) return false;
        if (item.getType().isAir()) return false;

        // ItemsAdder / Nexo / Oraxen id eslesmesi
        if (!key.getItemsAdderId().isBlank()) {
            String id = com.avrex.crates.util.ItemUtil.customIdOf(item, "itemsadder");
            if (id.equals(key.getItemsAdderId())) return true;
        }
        if (!key.getNexoId().isBlank()) {
            String id = com.avrex.crates.util.ItemUtil.customIdOf(item, "nexo");
            if (id.equals(key.getNexoId())) return true;
        }
        if (!key.getOraxenId().isBlank()) {
            String id = com.avrex.crates.util.ItemUtil.customIdOf(item, "oraxen");
            if (id.equals(key.getOraxenId())) return true;
        }
        // Vanilla: material + isim eslesmesi
        org.bukkit.Material mat = org.bukkit.Material.matchMaterial(key.getMaterial());
        if (mat != null && item.getType() == mat) {
            if (key.getItemsAdderId().isBlank() && key.getNexoId().isBlank() && key.getOraxenId().isBlank()) {
                String plainName = getPlainName(item);
                String expected = com.avrex.crates.util.MessageUtil.plain(key.getDisplayName());
                return plainName.equalsIgnoreCase(expected);
            }
            // Custom esya varsa vanilla sayilmaz
            return false;
        }
        return false;
    }

    private String getPlainName(ItemStack item) {
        if (!item.hasItemMeta() || item.getItemMeta() == null) return "";
        var meta = item.getItemMeta();
        if (meta.displayName() != null) {
            return net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(meta.displayName());
        }
        return "";
    }

    public int countPhysical(Player player, KeyDef key) {
        int total = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (matchesKey(item, key)) total += item.getAmount();
        }
        return total;
    }

    /** Envanterden belirtilen adet anahtari siler. */
    public boolean takePhysical(Player player, KeyDef key, int amount) {
        int remaining = amount;
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length; i++) {
            if (remaining <= 0) break;
            ItemStack item = contents[i];
            if (!matchesKey(item, key)) continue;
            if (item.getAmount() <= remaining) {
                remaining -= item.getAmount();
                player.getInventory().setItem(i, null);
            } else {
                item.setAmount(item.getAmount() - remaining);
                remaining = 0;
            }
        }
        player.updateInventory();
        return remaining <= 0;
    }

    public boolean givePhysical(Player player, KeyDef key, int amount) {
        ItemStack stack = key.toItemStack(amount);
        Map<Integer, ItemStack> leftover = player.getInventory().addItem(stack);
        boolean full = leftover.isEmpty();
        if (!full) {
            for (ItemStack drop : leftover.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), drop);
            }
        }
        return full;
    }

    // ------------------------------------------------------------
    //  BIRLESTIK API
    // ------------------------------------------------------------
    public int getKeys(Player player, Crate crate) {
        if (crate.getKey() == null) return 0;
        if (crate.getKey().isVirtual()) return getVirtual(player.getUniqueId(), crate.getId());
        return countPhysical(player, crate.getKey());
    }

    public int getKeys(OfflinePlayer player, Crate crate) {
        if (player.getPlayer() != null) return getKeys(player.getPlayer(), crate);
        if (crate.getKey() != null && crate.getKey().isVirtual()) {
            return getVirtual(player.getUniqueId(), crate.getId());
        }
        return 0;
    }

    public boolean hasKeys(Player player, Crate crate, int amount) {
        return getKeys(player, crate) >= amount;
    }

    /** Anahtari tuketir. Basariliysa true. */
    public boolean consume(Player player, Crate crate, int amount) {
        if (!hasKeys(player, crate, amount)) return false;
        if (crate.getKey().isVirtual()) {
            removeVirtual(player.getUniqueId(), crate.getId(), amount);
        } else {
            takePhysical(player, crate.getKey(), amount);
        }
        return true;
    }

    public void give(Player player, Crate crate, int amount) {
        if (crate.getKey() == null) return;
        if (crate.getKey().isVirtual()) {
            addVirtual(player.getUniqueId(), crate.getId(), amount);
        } else {
            givePhysical(player, crate.getKey(), amount);
        }
    }

    public void give(OfflinePlayer player, Crate crate, int amount) {
        if (player.getPlayer() != null) {
            give(player.getPlayer(), crate, amount);
        } else if (crate.getKey() != null && crate.getKey().isVirtual()) {
            addVirtual(player.getUniqueId(), crate.getId(), amount);
        }
    }

    public boolean take(Player player, Crate crate, int amount) {
        if (crate.getKey() == null) return false;
        if (crate.getKey().isVirtual()) {
            if (getVirtual(player.getUniqueId(), crate.getId()) < amount) return false;
            removeVirtual(player.getUniqueId(), crate.getId(), amount);
            return true;
        }
        return takePhysical(player, crate.getKey(), amount);
    }

    public void set(Player player, Crate crate, int amount) {
        if (crate.getKey() == null) return;
        if (crate.getKey().isVirtual()) {
            setVirtual(player.getUniqueId(), crate.getId(), amount);
        } else {
            int current = countPhysical(player, crate.getKey());
            if (amount > current) givePhysical(player, crate.getKey(), amount - current);
            else if (amount < current) takePhysical(player, crate.getKey(), current - amount);
        }
    }
}
