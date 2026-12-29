/*
 * Decompiled with CFR 0.152.
 */
package com.avrex.crates.model;

import com.avrex.crates.model.KeyDef;
import com.avrex.crates.model.Reward;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class Crate {
    private final String id;
    private String displayName;
    private boolean enabled;
    private String blockMaterial;
    private String animation;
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
    private final Map<String, Reward> rewards = new LinkedHashMap<String, Reward>();

    public Crate(String id) {
        this.id = id;
        this.displayName = id;
        this.blockMaterial = "CHEST";
        this.animation = "hizli-donme";
        this.permission = "";
        this.moneyCost = 0.0;
        this.cooldownSeconds = 0;
        this.requiredKeys = 1;
        this.hologramEnabled = true;
        this.hologramLines = new ArrayList<String>(List.of("&a&l%crate%", "&7Acmak icin tikla", "&eAnahtar: %keys%"));
        this.previewTitle = id + " - Oduller";
        this.previewSize = 45;
        this.previewFiller = "GRAY_STAINED_GLASS_PANE";
    }

    public double totalChance() {
        double total = 0.0;
        for (Reward r : this.rewards.values()) {
            total += r.getChance();
        }
        return total;
    }

    public Reward pickRandom(Random random) {
        if (this.rewards.isEmpty()) {
            return null;
        }
        double total = this.totalChance();
        if (total <= 0.0) {
            ArrayList<Reward> list = new ArrayList<Reward>(this.rewards.values());
            return (Reward)list.get(random.nextInt(list.size()));
        }
        double roll = random.nextDouble() * total;
        double acc = 0.0;
        for (Reward r : this.rewards.values()) {
            if (!(roll <= (acc += r.getChance()))) continue;
            return r;
        }
        return this.rewards.values().iterator().next();
    }

    public List<Reward> pickOffer(Random random, int count) {
        ArrayList<Reward> pool = new ArrayList<Reward>(this.rewards.values());
        Collections.shuffle(pool, random);
        return new ArrayList<Reward>(pool.subList(0, Math.min(count, pool.size())));
    }

    public String getId() {
        return this.id;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getBlockMaterial() {
        return this.blockMaterial;
    }

    public void setBlockMaterial(String blockMaterial) {
        this.blockMaterial = blockMaterial;
    }

    public String getAnimation() {
        return this.animation;
    }

    public void setAnimation(String animation) {
        this.animation = animation;
    }

    public String getPermission() {
        return this.permission;
    }

    public void setPermission(String permission) {
        this.permission = permission;
    }

    public double getMoneyCost() {
        return this.moneyCost;
    }

    public void setMoneyCost(double moneyCost) {
        this.moneyCost = moneyCost;
    }

    public int getCooldownSeconds() {
        return this.cooldownSeconds;
    }

    public void setCooldownSeconds(int cooldownSeconds) {
        this.cooldownSeconds = cooldownSeconds;
    }

    public int getRequiredKeys() {
        return this.requiredKeys;
    }

    public void setRequiredKeys(int requiredKeys) {
        this.requiredKeys = requiredKeys;
    }

    public KeyDef getKey() {
        return this.key;
    }

    public void setKey(KeyDef key) {
        this.key = key;
    }

    public boolean isHologramEnabled() {
        return this.hologramEnabled;
    }

    public void setHologramEnabled(boolean hologramEnabled) {
        this.hologramEnabled = hologramEnabled;
    }

    public List<String> getHologramLines() {
        return this.hologramLines;
    }

    public void setHologramLines(List<String> hologramLines) {
        this.hologramLines = hologramLines;
    }

    public String getPreviewTitle() {
        return this.previewTitle;
    }

    public void setPreviewTitle(String previewTitle) {
        this.previewTitle = previewTitle;
    }

    public int getPreviewSize() {
        return this.previewSize;
    }

    public void setPreviewSize(int previewSize) {
        this.previewSize = previewSize;
    }

    public String getPreviewFiller() {
        return this.previewFiller;
    }

    public void setPreviewFiller(String previewFiller) {
        this.previewFiller = previewFiller;
    }

    public Map<String, Reward> getRewards() {
        return this.rewards;
    }

    public Reward getReward(String rewardId) {
        return this.rewards.get(rewardId);
    }
}

