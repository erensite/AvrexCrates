package com.avrex.crates.manager;

import com.avrex.crates.AvrexCrates;
import com.avrex.crates.model.Crate;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;

/**
 * crates/*.yml dosyalarini Bukkit YamlConfiguration ile guvenli gunceller.
 * Her degisiklikten sonra CrateManager.loadAll() cagrilir.
 */
public class AdminEditor {

    private final AvrexCrates plugin;

    public AdminEditor(AvrexCrates plugin) {
        this.plugin = plugin;
    }

    private File fileOf(Crate crate) {
        return new File(plugin.getCrateManager().getCratesFolder(), crate.getId() + ".yml");
    }

    private YamlConfiguration load(Crate crate) {
        return YamlConfiguration.loadConfiguration(fileOf(crate));
    }

    private boolean save(Crate crate, YamlConfiguration cfg) {
        try {
            cfg.save(fileOf(crate));
            plugin.getCrateManager().loadAll();
            // Hologramlari yenile
            plugin.getHologramManager().removeAll();
            plugin.getHologramManager().spawnAll();
            return true;
        } catch (IOException e) {
            plugin.getLogger().warning("Kasa dosyasi kaydedilemedi: " + e.getMessage());
            return false;
        }
    }

    public boolean setEnabled(Crate crate, boolean enabled) {
        YamlConfiguration cfg = load(crate);
        cfg.set("enabled", enabled);
        return save(crate, cfg);
    }

    public boolean setDisplayName(Crate crate, String name) {
        YamlConfiguration cfg = load(crate);
        cfg.set("display-name", name);
        return save(crate, cfg);
    }

    public boolean setBlockMaterial(Crate crate, String material) {
        YamlConfiguration cfg = load(crate);
        cfg.set("block-material", material.toUpperCase());
        return save(crate, cfg);
    }

    public boolean setAnimation(Crate crate, String animation) {
        YamlConfiguration cfg = load(crate);
        cfg.set("animation", animation.toLowerCase());
        return save(crate, cfg);
    }

    public boolean setCost(Crate crate, double money, int cooldown) {
        YamlConfiguration cfg = load(crate);
        cfg.set("money-cost", money);
        cfg.set("cooldown-seconds", cooldown);
        return save(crate, cfg);
    }

    public boolean setRequiredKeys(Crate crate, int amount) {
        YamlConfiguration cfg = load(crate);
        cfg.set("required-keys", Math.max(1, amount));
        return save(crate, cfg);
    }

    public boolean setHologram(Crate crate, boolean enabled) {
        YamlConfiguration cfg = load(crate);
        cfg.set("hologram.enabled", enabled);
        return save(crate, cfg);
    }

    public boolean setKey(Crate crate, String type, String displayName, String material,
                          String itemsAdder, String nexo, String oraxen) {
        YamlConfiguration cfg = load(crate);
        cfg.set("key.type", type);
        if (displayName != null && !displayName.isBlank()) cfg.set("key.display-name", displayName);
        if (material != null && !material.isBlank()) cfg.set("key.material", material.toUpperCase());
        if (itemsAdder != null) cfg.set("key.itemsadder", itemsAdder);
        if (nexo != null) cfg.set("key.nexo", nexo);
        if (oraxen != null) cfg.set("key.oraxen", oraxen);
        return save(crate, cfg);
    }

    public boolean addReward(Crate crate, String rewardId, double chance, String material, int amount) {
        YamlConfiguration cfg = load(crate);
        String path = "rewards." + rewardId;
        cfg.set(path + ".display-name", rewardId);
        cfg.set(path + ".chance", chance);
        cfg.set(path + ".material", material.toUpperCase());
        cfg.set(path + ".amount", Math.max(1, amount));
        return save(crate, cfg);
    }

    public boolean setRewardField(Crate crate, String rewardId, String field, String value) {
        YamlConfiguration cfg = load(crate);
        String path = "rewards." + rewardId + ".";
        switch (field.toLowerCase()) {
            case "ad", "name", "display-name" -> cfg.set(path + "display-name", value);
            case "sans", "chance" -> {
                try { cfg.set(path + "chance", Double.parseDouble(value)); }
                catch (NumberFormatException e) { return false; }
            }
            case "miktar", "amount" -> {
                try { cfg.set(path + "amount", Integer.parseInt(value)); }
                catch (NumberFormatException e) { return false; }
            }
            case "material" -> cfg.set(path + "material", value.toUpperCase());
            case "itemsadder" -> cfg.set(path + "itemsadder", value);
            case "nexo" -> cfg.set(path + "nexo", value);
            case "oraxen" -> cfg.set(path + "oraxen", value);
            default -> { return false; }
        }
        return save(crate, cfg);
    }

    public boolean deleteReward(String crateId, String rewardId) {
        Crate crate = plugin.getCrateManager().getCrate(crateId);
        if (crate == null || rewardId == null) return false;
        YamlConfiguration cfg = load(crate);
        cfg.set("rewards." + rewardId, null);
        return save(crate, cfg);
    }
}
