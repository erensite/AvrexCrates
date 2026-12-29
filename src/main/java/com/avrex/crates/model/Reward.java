package com.avrex.crates.model;

import com.avrex.crates.util.ItemUtil;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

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

    public Reward(String id, String displayName, double chance, String material,
                  String itemsAdderId, String nexoId, String oraxenId, int amount,
                  List<String> lore, List<String> commands, boolean broadcast) {
        this.id = id;
        this.displayName = displayName != null ? displayName : id;
        this.chance = chance;
        this.material = material != null ? material : "PAPER";
        this.itemsAdderId = itemsAdderId != null ? itemsAdderId : "";
        this.nexoId = nexoId != null ? nexoId : "";
        this.oraxenId = oraxenId != null ? oraxenId : "";
        this.amount = Math.max(1, amount);
        this.lore = lore != null ? lore : new ArrayList<>();
        this.commands = commands != null ? commands : new ArrayList<>();
        this.broadcast = broadcast;
    }

    public ItemStack toItemStack() {
        return ItemUtil.build(material, itemsAdderId, nexoId, oraxenId, amount, displayName, lore);
    }

    public ItemStack toPreviewItem(double totalChance) {
        ItemStack item = toItemStack();
        double percent = totalChance > 0 ? (chance / totalChance * 100.0) : chance;
        org.bukkit.inventory.meta.ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            List<net.kyori.adventure.text.Component> loreList = new ArrayList<>();
            for (String line : lore) loreList.add(com.avrex.crates.util.MessageUtil.color(line));
            loreList.add(com.avrex.crates.util.MessageUtil.color("&8&m------------------"));
            loreList.add(com.avrex.crates.util.MessageUtil.color("&7Sans: &e" + String.format("%.1f", chance) + "%"));
            loreList.add(com.avrex.crates.util.MessageUtil.color("&7Ihtimal: &f" + String.format("%.2f", percent) + "%"));
            loreList.add(com.avrex.crates.util.MessageUtil.color("&7Miktar: &f" + amount));
            meta.lore(loreList);
            item.setItemMeta(meta);
        }
        return item;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public double getChance() { return chance; }
    public String getMaterial() { return material; }
    public String getItemsAdderId() { return itemsAdderId; }
    public String getNexoId() { return nexoId; }
    public String getOraxenId() { return oraxenId; }
    public int getAmount() { return amount; }
    public List<String> getLore() { return lore; }
    public List<String> getCommands() { return commands; }
    public boolean isBroadcast() { return broadcast; }
}
