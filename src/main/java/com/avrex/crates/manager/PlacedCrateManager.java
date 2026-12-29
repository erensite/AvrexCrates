package com.avrex.crates.manager;

import com.avrex.crates.AvrexCrates;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Yerlestirilmis kasa bloklari: location -> crateId
 * placed.yml'de saklanir, sunucu yeniden baslasa bile korunur.
 */
public class PlacedCrateManager {

    private final AvrexCrates plugin;
    private final File file;
    private final Map<String, String> placed = new ConcurrentHashMap<>(); // "world;x;y;z" -> crateId

    public PlacedCrateManager(AvrexCrates plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "placed.yml");
    }

    public static String keyOf(Location loc) {
        return loc.getWorld().getName() + ";" + loc.getBlockX() + ";" + loc.getBlockY() + ";" + loc.getBlockZ();
    }

    public static Location parseKey(String key) {
        String[] p = key.split(";");
        if (p.length < 4) return null;
        org.bukkit.World world = Bukkit.getWorld(p[0]);
        if (world == null) return null;
        try {
            return new Location(world, Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public void load() {
        placed.clear();
        if (!file.exists()) return;
        FileConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        var section = cfg.getConfigurationSection("crates");
        if (section == null) return;
        for (String key : section.getKeys(false)) {
            String crateId = section.getString(key);
            if (crateId != null) placed.put(key, crateId);
        }
        plugin.getLogger().info(placed.size() + " yerlestirilmis kasa yuklendi.");
    }

    public synchronized void save() {
        try {
            if (!file.getParentFile().exists()) file.getParentFile().mkdirs();
            FileConfiguration cfg = new YamlConfiguration();
            for (Map.Entry<String, String> e : placed.entrySet()) {
                cfg.set("crates." + e.getKey(), e.getValue());
            }
            cfg.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("placed.yml kaydedilemedi: " + e.getMessage());
        }
    }

    public void saveAsync() {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, this::save);
    }

    public void place(Location loc, String crateId) {
        placed.put(keyOf(loc), crateId);
        saveAsync();
    }

    public void remove(Location loc) {
        placed.remove(keyOf(loc));
        saveAsync();
    }

    public String getCrateIdAt(Location loc) {
        return placed.get(keyOf(loc));
    }

    public boolean isCrateBlock(Location loc) {
        return placed.containsKey(keyOf(loc));
    }

    public Map<String, String> getAll() {
        return new HashMap<>(placed);
    }

    public int count() { return placed.size(); }

    /** Belirli kasanin tum konumlarini dondurur. */
    public List<Location> getLocationsOf(String crateId) {
        List<Location> list = new ArrayList<>();
        for (Map.Entry<String, String> e : placed.entrySet()) {
            if (e.getValue().equalsIgnoreCase(crateId)) {
                Location loc = parseKey(e.getKey());
                if (loc != null) list.add(loc);
            }
        }
        return list;
    }
}
