/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.file.YamlConfiguration
 */
package com.avrex.crates.manager;

import com.avrex.crates.AvrexCrates;
import com.avrex.crates.model.Crate;
import java.io.File;
import java.io.IOException;
import org.bukkit.configuration.file.YamlConfiguration;

public class AdminEditor {
    private final AvrexCrates plugin;

    public AdminEditor(AvrexCrates plugin) {
        this.plugin = plugin;
    }

    private File fileOf(Crate crate) {
        return new File(this.plugin.getCrateManager().getCratesFolder(), crate.getId() + ".yml");
    }

    private YamlConfiguration load(Crate crate) {
        return YamlConfiguration.loadConfiguration((File)this.fileOf(crate));
    }

    private boolean save(Crate crate, YamlConfiguration cfg) {
        try {
            cfg.save(this.fileOf(crate));
            this.plugin.getCrateManager().loadAll();
            this.plugin.getHologramManager().removeAll();
            this.plugin.getHologramManager().spawnAll();
            return true;
        }
        catch (IOException e) {
            this.plugin.getLogger().warning("Kasa dosyasi kaydedilemedi: " + e.getMessage());
            return false;
        }
    }

    public boolean setEnabled(Crate crate, boolean enabled) {
        YamlConfiguration cfg = this.load(crate);
        cfg.set("enabled", (Object)enabled);
        return this.save(crate, cfg);
    }

    public boolean setDisplayName(Crate crate, String name) {
        YamlConfiguration cfg = this.load(crate);
        cfg.set("display-name", (Object)name);
        return this.save(crate, cfg);
    }

    public boolean setBlockMaterial(Crate crate, String material) {
        YamlConfiguration cfg = this.load(crate);
        cfg.set("block-material", (Object)material.toUpperCase());
        return this.save(crate, cfg);
    }

    public boolean setAnimation(Crate crate, String animation) {
        YamlConfiguration cfg = this.load(crate);
        cfg.set("animation", (Object)animation.toLowerCase());
        return this.save(crate, cfg);
    }

    public boolean setCost(Crate crate, double money, int cooldown) {
        YamlConfiguration cfg = this.load(crate);
        cfg.set("money-cost", (Object)money);
        cfg.set("cooldown-seconds", (Object)cooldown);
        return this.save(crate, cfg);
    }

    public boolean setRequiredKeys(Crate crate, int amount) {
        YamlConfiguration cfg = this.load(crate);
        cfg.set("required-keys", (Object)Math.max(1, amount));
        return this.save(crate, cfg);
    }

    public boolean setHologram(Crate crate, boolean enabled) {
        YamlConfiguration cfg = this.load(crate);
        cfg.set("hologram.enabled", (Object)enabled);
        return this.save(crate, cfg);
    }

    public boolean setKey(Crate crate, String type, String displayName, String material, String itemsAdder, String nexo, String oraxen) {
        YamlConfiguration cfg = this.load(crate);
        cfg.set("key.type", (Object)type);
        if (displayName != null && !displayName.isBlank()) {
            cfg.set("key.display-name", (Object)displayName);
        }
        if (material != null && !material.isBlank()) {
            cfg.set("key.material", (Object)material.toUpperCase());
        }
        if (itemsAdder != null) {
            cfg.set("key.itemsadder", (Object)itemsAdder);
        }
        if (nexo != null) {
            cfg.set("key.nexo", (Object)nexo);
        }
        if (oraxen != null) {
            cfg.set("key.oraxen", (Object)oraxen);
        }
        return this.save(crate, cfg);
    }

    public boolean addReward(Crate crate, String rewardId, double chance, String material, int amount) {
        YamlConfiguration cfg = this.load(crate);
        String path = "rewards." + rewardId;
        cfg.set(path + ".display-name", (Object)rewardId);
        cfg.set(path + ".chance", (Object)chance);
        cfg.set(path + ".material", (Object)material.toUpperCase());
        cfg.set(path + ".amount", (Object)Math.max(1, amount));
        return this.save(crate, cfg);
    }

    public boolean setRewardField(Crate crate, String rewardId, String field, String value) {
        YamlConfiguration cfg = this.load(crate);
        String path = "rewards." + rewardId + ".";
        switch (field.toLowerCase()) {
            case "ad": 
            case "name": 
            case "display-name": {
                cfg.set(path + "display-name", (Object)value);
                break;
            }
            case "sans": 
            case "chance": {
                try {
                    cfg.set(path + "chance", (Object)Double.parseDouble(value));
                    break;
                }
                catch (NumberFormatException e) {
                    return false;
                }
            }
            case "miktar": 
            case "amount": {
                try {
                    cfg.set(path + "amount", (Object)Integer.parseInt(value));
                    break;
                }
                catch (NumberFormatException e) {
                    return false;
                }
            }
            case "material": {
                cfg.set(path + "material", (Object)value.toUpperCase());
                break;
            }
            case "itemsadder": {
                cfg.set(path + "itemsadder", (Object)value);
                break;
            }
            case "nexo": {
                cfg.set(path + "nexo", (Object)value);
                break;
            }
            case "oraxen": {
                cfg.set(path + "oraxen", (Object)value);
                break;
            }
            default: {
                return false;
            }
        }
        return this.save(crate, cfg);
    }

    public boolean deleteReward(String crateId, String rewardId) {
        Crate crate = this.plugin.getCrateManager().getCrate(crateId);
        if (crate == null || rewardId == null) {
            return false;
        }
        YamlConfiguration cfg = this.load(crate);
        cfg.set("rewards." + rewardId, null);
        return this.save(crate, cfg);
    }
}

