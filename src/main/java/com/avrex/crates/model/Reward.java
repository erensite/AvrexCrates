/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.Component
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package com.avrex.crates.model;

import com.avrex.crates.util.ItemUtil;
import com.avrex.crates.util.MessageUtil;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class Reward {
    private final String id;
    private final String displayName;
    private final double chance;
    private final String material;
    private final String itemsAdderId;
    private final String nexoId;
    private final String oraxenId;
    private final int amount;
    private final List<String> lore;
    private final List<String> commands;
    private final boolean broadcast;

    public Reward(String id, String displayName, double chance, String material, String itemsAdderId, String nexoId, String oraxenId, int amount, List<String> lore, List<String> commands, boolean broadcast) {
        this.id = id;
        this.displayName = displayName != null ? displayName : id;
        this.chance = chance;
        this.material = material != null ? material : "PAPER";
        this.itemsAdderId = itemsAdderId != null ? itemsAdderId : "";
        this.nexoId = nexoId != null ? nexoId : "";
        this.oraxenId = oraxenId != null ? oraxenId : "";
        this.amount = Math.max(1, amount);
        this.lore = lore != null ? lore : new ArrayList();
        this.commands = commands != null ? commands : new ArrayList();
        this.broadcast = broadcast;
    }

    public ItemStack toItemStack() {
        return ItemUtil.build(this.material, this.itemsAdderId, this.nexoId, this.oraxenId, this.amount, this.displayName, this.lore);
    }

    public ItemStack toPreviewItem(double totalChance) {
        ItemStack item = this.toItemStack();
        double percent = totalChance > 0.0 ? this.chance / totalChance * 100.0 : this.chance;
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            ArrayList<Component> loreList = new ArrayList<Component>();
            for (String line : this.lore) {
                loreList.add(MessageUtil.color(line));
            }
            loreList.add(MessageUtil.color("&8&m------------------"));
            loreList.add(MessageUtil.color("&7Sans: &e" + String.format("%.1f", this.chance) + "%"));
            loreList.add(MessageUtil.color("&7Ihtimal: &f" + String.format("%.2f", percent) + "%"));
            loreList.add(MessageUtil.color("&7Miktar: &f" + this.amount));
            meta.lore(loreList);
            item.setItemMeta(meta);
        }
        return item;
    }

    public String getId() {
        return this.id;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public double getChance() {
        return this.chance;
    }

    public String getMaterial() {
        return this.material;
    }

    public String getItemsAdderId() {
        return this.itemsAdderId;
    }

    public String getNexoId() {
        return this.nexoId;
    }

    public String getOraxenId() {
        return this.oraxenId;
    }

    public int getAmount() {
        return this.amount;
    }

    public List<String> getLore() {
        return this.lore;
    }

    public List<String> getCommands() {
        return this.commands;
    }

    public boolean isBroadcast() {
        return this.broadcast;
    }
}

