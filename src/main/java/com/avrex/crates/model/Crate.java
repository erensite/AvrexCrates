package com.avrex.crates.model;

import java.util.*;

public class Crate {
    private final String id;
    private String displayName;
    private boolean enabled;
    private String blockMaterial;
    private String animation; // secilebilir | hizli-donme | yavas-donme | tek-atama
    private String permission;
    private double moneyCost;
    private int cooldownSeconds;
    private int requiredKeys;
    private KeyDef key;
    private boolean hologramEnabled;
    private List<String> hologramLines;
    private String previewTitle;
    private int previewSize;
    private String previewFiller;
    private final Map<String, Reward> rewards = new LinkedHashMap<>();

    public Crate(String id) {
        this.id = id;
        this.displayName = id;
        this.blockMaterial = "CHEST";
        this.animation = "hizli-donme";
        this.permission = "";
        this.moneyCost = 0;
        this.cooldownSeconds = 0;
        this.requiredKeys = 1;
        this.hologramEnabled = true;
        this.hologramLines = new ArrayList<>(List.of("&a&l%crate%", "&7Acmak icin tikla", "&eAnahtar: %keys%"));
        this.previewTitle = id + " - Oduller";
        this.previewSize = 45;
        this.previewFiller = "GRAY_STAINED_GLASS_PANE";
    }

    public double totalChance() {
        double total = 0;
        for (Reward r : rewards.values()) total += r.getChance();
        return total;
    }

    /** Sanslara gore agirlikli rastgele odul secer. */
    public Reward pickRandom(Random random) {
        if (rewards.isEmpty()) return null;
        double total = totalChance();
        if (total <= 0) {
            List<Reward> list = new ArrayList<>(rewards.values());
            return list.get(random.nextInt(list.size()));
        }
        double roll = random.nextDouble() * total;
        double acc = 0;
        for (Reward r : rewards.values()) {
            acc += r.getChance();
            if (roll <= acc) return r;
        }
        return rewards.values().iterator().next();
    }

    /** Secilebilir mod icin agirliksiz 3 farkli odul onerir. */
    public List<Reward> pickOffer(Random random, int count) {
        List<Reward> pool = new ArrayList<>(rewards.values());
        Collections.shuffle(pool, random);
        return new ArrayList<>(pool.subList(0, Math.min(count, pool.size())));
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getBlockMaterial() { return blockMaterial; }
    public void setBlockMaterial(String blockMaterial) { this.blockMaterial = blockMaterial; }
    public String getAnimation() { return animation; }
    public void setAnimation(String animation) { this.animation = animation; }
    public String getPermission() { return permission; }
    public void setPermission(String permission) { this.permission = permission; }
    public double getMoneyCost() { return moneyCost; }
    public void setMoneyCost(double moneyCost) { this.moneyCost = moneyCost; }
    public int getCooldownSeconds() { return cooldownSeconds; }
    public void setCooldownSeconds(int cooldownSeconds) { this.cooldownSeconds = cooldownSeconds; }
    public int getRequiredKeys() { return requiredKeys; }
    public void setRequiredKeys(int requiredKeys) { this.requiredKeys = requiredKeys; }
    public KeyDef getKey() { return key; }
    public void setKey(KeyDef key) { this.key = key; }
    public boolean isHologramEnabled() { return hologramEnabled; }
    public void setHologramEnabled(boolean hologramEnabled) { this.hologramEnabled = hologramEnabled; }
    public List<String> getHologramLines() { return hologramLines; }
    public void setHologramLines(List<String> hologramLines) { this.hologramLines = hologramLines; }
    public String getPreviewTitle() { return previewTitle; }
    public void setPreviewTitle(String previewTitle) { this.previewTitle = previewTitle; }
    public int getPreviewSize() { return previewSize; }
    public void setPreviewSize(int previewSize) { this.previewSize = previewSize; }
    public String getPreviewFiller() { return previewFiller; }
    public void setPreviewFiller(String previewFiller) { this.previewFiller = previewFiller; }
    public Map<String, Reward> getRewards() { return rewards; }
    public Reward getReward(String rewardId) { return rewards.get(rewardId); }
}
