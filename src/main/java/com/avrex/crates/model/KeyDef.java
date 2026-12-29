package com.avrex.crates.model;

import com.avrex.crates.util.ItemUtil;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class KeyDef {
    private final String crateId;
    private final String type; // fiziksel | sanal
    private final String displayName;
    private final String material;
    private final List<String> lore;
    private final String itemsAdderId;
    private final String nexoId;
    private final String oraxenId;

    public KeyDef(String crateId, String type, String displayName, String material, List<String> lore,
                  String itemsAdderId, String nexoId, String oraxenId) {
        this.crateId = crateId;
        this.type = (type != null && type.equalsIgnoreCase("sanal")) ? "sanal" : "fiziksel";
        this.displayName = displayName != null ? displayName : (crateId + " Anahtari");
        this.material = material != null ? material : "TRIPWIRE_HOOK";
        this.lore = lore != null ? lore : new ArrayList<>();
        this.itemsAdderId = itemsAdderId != null ? itemsAdderId : "";
        this.nexoId = nexoId != null ? nexoId : "";
        this.oraxenId = oraxenId != null ? oraxenId : "";
    }

    public boolean isVirtual() { return "sanal".equalsIgnoreCase(type); }
    public boolean isPhysical() { return !isVirtual(); }

    public ItemStack toItemStack(int amount) {
        return ItemUtil.build(material, itemsAdderId, nexoId, oraxenId, amount, displayName, lore);
    }

    public String getCrateId() { return crateId; }
    public String getType() { return type; }
    public String getDisplayName() { return displayName; }
    public String getMaterial() { return material; }
    public List<String> getLore() { return lore; }
    public String getItemsAdderId() { return itemsAdderId; }
    public String getNexoId() { return nexoId; }
    public String getOraxenId() { return oraxenId; }
}
