/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.World
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.configuration.file.YamlConfiguration
 *  org.bukkit.plugin.Plugin
 */
package com.avrex.crates.manager;

import com.avrex.crates.AvrexCrates;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

public class PlacedCrateManager {
    private final AvrexCrates plugin;
    private final File file;
    private final Map<String, String> placed = new ConcurrentHashMap<String, String>();

    public PlacedCrateManager(AvrexCrates plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "placed.yml");
    }

    public static String keyOf(Location loc) {
        return loc.getWorld().getName() + ";" + loc.getBlockX() + ";" + loc.getBlockY() + ";" + loc.getBlockZ();
    }

    public static Location parseKey(String key) {
        String[] p = key.split(";");
        if (p.length < 4) {
            return null;
        }
        World world = Bukkit.getWorld((String)p[0]);
        if (world == null) {
            return null;
        }
        try {
            return new Location(world, (double)Integer.parseInt(p[1]), (double)Integer.parseInt(p[2]), (double)Integer.parseInt(p[3]));
        }
        catch (NumberFormatException e) {
            return null;
        }
    }

    public void load() {
        this.placed.clear();
        if (!this.file.exists()) {
            return;
        }
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration((File)this.file);
        ConfigurationSection section = cfg.getConfigurationSection("crates");
        if (section == null) {
            return;
        }
        for (String key : section.getKeys(false)) {
            String crateId = section.getString(key);
            if (crateId == null) continue;
            this.placed.put(key, crateId);
        }
        this.plugin.getLogger().info(this.placed.size() + " yerlestirilmis kasa yuklendi.");
    }

    public synchronized void save() {
        try {
            if (!this.file.getParentFile().exists()) {
                this.file.getParentFile().mkdirs();
            }
            YamlConfiguration cfg = new YamlConfiguration();
            for (Map.Entry<String, String> e : this.placed.entrySet()) {
                cfg.set("crates." + e.getKey(), (Object)e.getValue());
            }
            cfg.save(this.file);
        }
        catch (IOException e) {
            this.plugin.getLogger().warning("placed.yml kaydedilemedi: " + e.getMessage());
        }
    }

    public void saveAsync() {
        Bukkit.getScheduler().runTaskAsynchronously((Plugin)this.plugin, this::save);
    }

    public void place(Location loc, String crateId) {
        this.placed.put(PlacedCrateManager.keyOf(loc), crateId);
        this.saveAsync();
    }

    public void remove(Location loc) {
        this.placed.remove(PlacedCrateManager.keyOf(loc));
        this.saveAsync();
    }

    public String getCrateIdAt(Location loc) {
        return this.placed.get(PlacedCrateManager.keyOf(loc));
    }

    public boolean isCrateBlock(Location loc) {
        return this.placed.containsKey(PlacedCrateManager.keyOf(loc));
    }

    public Map<String, String> getAll() {
        return new HashMap<String, String>(this.placed);
    }

    public int count() {
        return this.placed.size();
    }

    public List<Location> getLocationsOf(String crateId) {
        ArrayList<Location> list = new ArrayList<Location>();
        for (Map.Entry<String, String> e : this.placed.entrySet()) {
            Location loc;
            if (!e.getValue().equalsIgnoreCase(crateId) || (loc = PlacedCrateManager.parseKey(e.getKey())) == null) continue;
            list.add(loc);
        }
        return list;
    }
}

