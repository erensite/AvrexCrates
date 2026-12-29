package com.avrex.crates.manager;

import com.avrex.crates.AvrexCrates;
import com.avrex.crates.model.Crate;
import com.avrex.crates.model.KeyDef;
import com.avrex.crates.model.Reward;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * crates/ klasorundeki tum .yml dosyalarini yukler.
 * Yeni kasa = yeni dosya. Her sey config'den degistirilebilir.
 */
public class CrateManager {

    private final AvrexCrates plugin;
    private final File cratesFolder;
    private final Map<String, Crate> crates = new ConcurrentHashMap<>();

    public CrateManager(AvrexCrates plugin) {
        this.plugin = plugin;
        this.cratesFolder = new File(plugin.getDataFolder(), "crates");
    }

    public void loadAll() {
        crates.clear();
        if (!cratesFolder.exists()) cratesFolder.mkdirs();

        // Ornek kasalar yoksa jar'dan kopyala
        for (String example : new String[]{"standart.yml", "vip.yml", "sanal.yml"}) {
            File f = new File(cratesFolder, example);
            if (!f.exists()) {
                plugin.saveResource("crates/" + example, false);
            }
        }

        File[] files = cratesFolder.listFiles((dir, name) -> name.endsWith(".yml") || name.endsWith(".yaml"));
        if (files == null) files = new File[0];
        Arrays.sort(files, Comparator.comparing(File::getName));

        for (File file : files) {
            try {
                Crate crate = loadCrate(file);
                if (crate != null) {
                    crates.put(crate.getId().toLowerCase(Locale.ROOT), crate);
                    plugin.getLogger().info("Kasa yuklendi: " + crate.getId()
                            + " (" + crate.getRewards().size() + " odul)");
                }
            } catch (Exception e) {
                plugin.getLogger().warning("Kasa yuklenemedi (" + file.getName() + "): " + e.getMessage());
            }
        }
        plugin.getLogger().info(crates.size() + " kasa aktif.");
    }

    private Crate loadCrate(File file) throws IOException {
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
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

        // Anahtar
        ConfigurationSection keySec = cfg.getConfigurationSection("key");
        if (keySec != null) {
            KeyDef key = new KeyDef(
                    id,
                    keySec.getString("type", "fiziksel"),
                    keySec.getString("display-name", id + " Anahtari"),
                    keySec.getString("material", "TRIPWIRE_HOOK"),
                    keySec.getStringList("lore"),
                    keySec.getString("itemsadder", ""),
                    keySec.getString("nexo", ""),
                    keySec.getString("oraxen", "")
            );
            crate.setKey(key);
        }

        // Hologram
        ConfigurationSection holoSec = cfg.getConfigurationSection("hologram");
        if (holoSec != null) {
            crate.setHologramEnabled(holoSec.getBoolean("enabled", true));
            List<String> lines = holoSec.getStringList("lines");
            if (!lines.isEmpty()) crate.setHologramLines(lines);
        }

        // Onizleme menusu
        ConfigurationSection prevSec = cfg.getConfigurationSection("preview-menu");
        if (prevSec != null) {
            crate.setPreviewTitle(prevSec.getString("title", crate.getDisplayName()));
            crate.setPreviewSize(clampSize(prevSec.getInt("size", 45)));
            crate.setPreviewFiller(prevSec.getString("filler-material", "GRAY_STAINED_GLASS_PANE"));
        }

        // Oduller
        ConfigurationSection rewardsSec = cfg.getConfigurationSection("rewards");
        if (rewardsSec != null) {
            for (String rewardId : rewardsSec.getKeys(false)) {
                ConfigurationSection r = rewardsSec.getConfigurationSection(rewardId);
                if (r == null) continue;
                Reward reward = new Reward(
                        rewardId,
                        r.getString("display-name", rewardId),
                        r.getDouble("chance", 1.0),
                        r.getString("material", "PAPER"),
                        r.getString("itemsadder", ""),
                        r.getString("nexo", ""),
                        r.getString("oraxen", ""),
                        r.getInt("amount", 1),
                        r.getStringList("lore"),
                        r.getStringList("commands"),
                        r.getBoolean("broadcast", false)
                );
                crate.getRewards().put(rewardId, reward);
            }
        }
        return crate;
    }

    private int clampSize(int size) {
        if (size < 9) size = 9;
        if (size > 54) size = 54;
        return ((size + 8) / 9) * 9;
    }

    public Crate getCrate(String id) {
        if (id == null) return null;
        return crates.get(id.toLowerCase(Locale.ROOT));
    }

    public Collection<Crate> getCrates() {
        return crates.values();
    }

    public List<Crate> getEnabledCrates() {
        List<Crate> list = new ArrayList<>();
        for (Crate c : crates.values()) if (c.isEnabled()) list.add(c);
        list.sort(Comparator.comparing(Crate::getId));
        return list;
    }

    public boolean crateExists(String id) {
        return id != null && crates.containsKey(id.toLowerCase(Locale.ROOT));
    }

    public boolean deleteCrate(String id) {
        Crate crate = getCrate(id);
        if (crate == null) return false;
        File file = new File(cratesFolder, crate.getId() + ".yml");
        boolean deleted = !file.exists() || file.delete();
        crates.remove(crate.getId().toLowerCase(Locale.ROOT));
        return deleted;
    }

    public boolean createCrateFile(String id, String displayName, String blockMaterial, String keyType) {
        String safeId = id.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_\\-]", "");
        if (safeId.isBlank() || crateExists(safeId)) return false;
        File file = new File(cratesFolder, safeId + ".yml");
        if (file.exists()) return false;
        String content = """
                # %s kasasi - AvrexCrates tarafindan olusturuldu
                id: "%s"
                display-name: "%s"
                enabled: true
                block-material: "%s"
                animation: "hizli-donme"
                permission: ""
                money-cost: 0.0
                cooldown-seconds: 0
                required-keys: 1

                key:
                  type: "%s"
                  display-name: "&a%s Anahtari"
                  material: "TRIPWIRE_HOOK"
                  lore:
                    - "&7Kasayi acar"
                  itemsadder: ""
                  nexo: ""
                  oraxen: ""

                hologram:
                  enabled: true
                  lines:
                    - "&a&l%%crate%%"
                    - "&7Acmak icin tikla"
                    - "&eAnahtar: %%keys%%"

                preview-menu:
                  title: "%s - Oduller"
                  size: 45
                  filler-material: "GRAY_STAINED_GLASS_PANE"

                rewards:
                  elmas:
                    display-name: "&bElmas"
                    chance: 10.0
                    material: "DIAMOND"
                    amount: 3
                  demir:
                    display-name: "&fDemir"
                    chance: 50.0
                    material: "IRON_INGOT"
                    amount: 16
                  ekmek:
                    display-name: "&6Ekmek"
                    chance: 40.0
                    material: "BREAD"
                    amount: 32
                """.formatted(safeId, safeId, displayName, blockMaterial, keyType, safeId, displayName.replace("&", "&"));
        try {
            if (!cratesFolder.exists()) cratesFolder.mkdirs();
            Files.writeString(file.toPath(), content);
            loadAll();
            return true;
        } catch (IOException e) {
            plugin.getLogger().warning("Kasa dosyasi olusturulamadi: " + e.getMessage());
            return false;
        }
    }

    public File getCratesFolder() { return cratesFolder; }
    public int size() { return crates.size(); }
}
