/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.configuration.file.YamlConfiguration
 */
package com.avrex.crates.manager;

import com.avrex.crates.AvrexCrates;
import com.avrex.crates.model.Crate;
import com.avrex.crates.model.KeyDef;
import com.avrex.crates.model.Reward;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

public class CrateManager {
    private final AvrexCrates plugin;
    private final File cratesFolder;
    private final Map<String, Crate> crates = new ConcurrentHashMap<String, Crate>();

    public CrateManager(AvrexCrates plugin) {
        this.plugin = plugin;
        this.cratesFolder = new File(plugin.getDataFolder(), "crates");
    }

    public void loadAll() {
        this.crates.clear();
        if (!this.cratesFolder.exists()) {
            this.cratesFolder.mkdirs();
        }
        for (String example : new String[]{"standart.yml", "vip.yml", "sanal.yml"}) {
            File f = new File(this.cratesFolder, example);
            if (f.exists()) continue;
            this.plugin.saveResource("crates/" + example, false);
        }
        File[] files = this.cratesFolder.listFiles((dir, name) -> name.endsWith(".yml") || name.endsWith(".yaml"));
        if (files == null) {
            files = new File[]{};
        }
        Arrays.sort(files, Comparator.comparing(File::getName));
        for (File file : files) {
            try {
                Crate crate = this.loadCrate(file);
                if (crate == null) continue;
                this.crates.put(crate.getId().toLowerCase(Locale.ROOT), crate);
                this.plugin.getLogger().info("Kasa yuklendi: " + crate.getId() + " (" + crate.getRewards().size() + " odul)");
            }
            catch (Exception e) {
                this.plugin.getLogger().warning("Kasa yuklenemedi (" + file.getName() + "): " + e.getMessage());
            }
        }
        this.plugin.getLogger().info(this.crates.size() + " kasa aktif.");
    }

    private Crate loadCrate(File file) throws IOException {
        ConfigurationSection rewardsSec;
        ConfigurationSection prevSec;
        ConfigurationSection holoSec;
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration((File)file);
        String fallbackId = file.getName().replaceAll("\\.ya?ml$", "");
        String id = cfg.getString("id", fallbackId);
        Crate crate = new Crate(id);
        crate.setDisplayName(cfg.getString("display-name", id));
        crate.setEnabled(cfg.getBoolean("enabled", true));
        crate.setBlockMaterial(cfg.getString("block-material", "CHEST"));
        crate.setAnimation(cfg.getString("animation", "hizli-donme"));
        crate.setPermission(cfg.getString("permission", ""));
        crate.setMoneyCost(cfg.getDouble("money-cost", 0.0));
        crate.setCooldownSeconds(cfg.getInt("cooldown-seconds", 0));
        crate.setRequiredKeys(Math.max(1, cfg.getInt("required-keys", 1)));
        ConfigurationSection keySec = cfg.getConfigurationSection("key");
        if (keySec != null) {
            KeyDef key = new KeyDef(id, keySec.getString("type", "fiziksel"), keySec.getString("display-name", id + " Anahtari"), keySec.getString("material", "TRIPWIRE_HOOK"), keySec.getStringList("lore"), keySec.getString("itemsadder", ""), keySec.getString("nexo", ""), keySec.getString("oraxen", ""));
            crate.setKey(key);
        }
        if ((holoSec = cfg.getConfigurationSection("hologram")) != null) {
            crate.setHologramEnabled(holoSec.getBoolean("enabled", true));
            List lines = holoSec.getStringList("lines");
            if (!lines.isEmpty()) {
                crate.setHologramLines(lines);
            }
        }
        if ((prevSec = cfg.getConfigurationSection("preview-menu")) != null) {
            crate.setPreviewTitle(prevSec.getString("title", crate.getDisplayName()));
            crate.setPreviewSize(this.clampSize(prevSec.getInt("size", 45)));
            crate.setPreviewFiller(prevSec.getString("filler-material", "GRAY_STAINED_GLASS_PANE"));
        }
        if ((rewardsSec = cfg.getConfigurationSection("rewards")) != null) {
            for (String rewardId : rewardsSec.getKeys(false)) {
                ConfigurationSection r = rewardsSec.getConfigurationSection(rewardId);
                if (r == null) continue;
                Reward reward = new Reward(rewardId, r.getString("display-name", rewardId), r.getDouble("chance", 1.0), r.getString("material", "PAPER"), r.getString("itemsadder", ""), r.getString("nexo", ""), r.getString("oraxen", ""), r.getInt("amount", 1), r.getStringList("lore"), r.getStringList("commands"), r.getBoolean("broadcast", false));
                crate.getRewards().put(rewardId, reward);
            }
        }
        return crate;
    }

    private int clampSize(int size) {
        if (size < 9) {
            size = 9;
        }
        if (size > 54) {
            size = 54;
        }
        return (size + 8) / 9 * 9;
    }

    public Crate getCrate(String id) {
        if (id == null) {
            return null;
        }
        return this.crates.get(id.toLowerCase(Locale.ROOT));
    }

    public Collection<Crate> getCrates() {
        return this.crates.values();
    }

    public List<Crate> getEnabledCrates() {
        ArrayList<Crate> list = new ArrayList<Crate>();
        for (Crate c : this.crates.values()) {
            if (!c.isEnabled()) continue;
            list.add(c);
        }
        list.sort(Comparator.comparing(Crate::getId));
        return list;
    }

    public boolean crateExists(String id) {
        return id != null && this.crates.containsKey(id.toLowerCase(Locale.ROOT));
    }

    public boolean deleteCrate(String id) {
        Crate crate = this.getCrate(id);
        if (crate == null) {
            return false;
        }
        File file = new File(this.cratesFolder, crate.getId() + ".yml");
        boolean deleted = !file.exists() || file.delete();
        this.crates.remove(crate.getId().toLowerCase(Locale.ROOT));
        return deleted;
    }

    public boolean createCrateFile(String id, String displayName, String blockMaterial, String keyType) {
        String safeId = id.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_\\-]", "");
        if (safeId.isBlank() || this.crateExists(safeId)) {
            return false;
        }
        File file = new File(this.cratesFolder, safeId + ".yml");
        if (file.exists()) {
            return false;
        }
        String content = "# %s kasasi - AvrexCrates tarafindan olusturuldu\nid: \"%s\"\ndisplay-name: \"%s\"\nenabled: true\nblock-material: \"%s\"\nanimation: \"hizli-donme\"\npermission: \"\"\nmoney-cost: 0.0\ncooldown-seconds: 0\nrequired-keys: 1\n\nkey:\n  type: \"%s\"\n  display-name: \"&a%s Anahtari\"\n  material: \"TRIPWIRE_HOOK\"\n  lore:\n    - \"&7Kasayi acar\"\n  itemsadder: \"\"\n  nexo: \"\"\n  oraxen: \"\"\n\nhologram:\n  enabled: true\n  lines:\n    - \"&a&l%%crate%%\"\n    - \"&7Acmak icin tikla\"\n    - \"&eAnahtar: %%keys%%\"\n\npreview-menu:\n  title: \"%s - Oduller\"\n  size: 45\n  filler-material: \"GRAY_STAINED_GLASS_PANE\"\n\nrewards:\n  elmas:\n    display-name: \"&bElmas\"\n    chance: 10.0\n    material: \"DIAMOND\"\n    amount: 3\n  demir:\n    display-name: \"&fDemir\"\n    chance: 50.0\n    material: \"IRON_INGOT\"\n    amount: 16\n  ekmek:\n    display-name: \"&6Ekmek\"\n    chance: 40.0\n    material: \"BREAD\"\n    amount: 32\n".formatted(safeId, safeId, displayName, blockMaterial, keyType, safeId, displayName.replace("&", "&"));
        try {
            if (!this.cratesFolder.exists()) {
                this.cratesFolder.mkdirs();
            }
            Files.writeString(file.toPath(), (CharSequence)content, new OpenOption[0]);
            this.loadAll();
            return true;
        }
        catch (IOException e) {
            this.plugin.getLogger().warning("Kasa dosyasi olusturulamadi: " + e.getMessage());
            return false;
        }
    }

    public File getCratesFolder() {
        return this.cratesFolder;
    }

    public int size() {
        return this.crates.size();
    }
}

