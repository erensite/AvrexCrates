/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.inventory.ItemStack
 */
package com.avrex.crates.model;

import com.avrex.crates.util.ItemUtil;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.inventory.ItemStack;

public class KeyDef {
    private final String crateId;
    private final String type;
    private final String displayName;
    private final String material;
    private final List<String> lore;
    private final String itemsAdderId;
    private final String nexoId;
    private final String oraxenId;

    public KeyDef(String crateId, String type, String displayName, String material, List<String> lore, String itemsAdderId, String nexoId, String oraxenId) {
        this.crateId = crateId;
        this.type = type != null && type.equalsIgnoreCase("sanal") ? "sanal" : "fiziksel";
        this.displayName = displayName != null ? displayName : crateId + " Anahtari";
        this.material = material != null ? material : "TRIPWIRE_HOOK";
        this.lore = lore != null ? lore : new ArrayList();
        this.itemsAdderId = itemsAdderId != null ? itemsAdderId : "";
        this.nexoId = nexoId != null ? nexoId : "";
        this.oraxenId = oraxenId != null ? oraxenId : "";
    }

    public boolean isVirtual() {
        return "sanal".equalsIgnoreCase(this.type);
    }

    public boolean isPhysical() {
        return !this.isVirtual();
    }

    public ItemStack toItemStack(int amount) {
        return ItemUtil.build(this.material, this.itemsAdderId, this.nexoId, this.oraxenId, amount, this.displayName, this.lore);
    }

    public String getCrateId() {
        return this.crateId;
    }

    public String getType() {
        return this.type;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public String getMaterial() {
        return this.material;
    }

    public List<String> getLore() {
        return this.lore;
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
}

