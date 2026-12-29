/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.Component
 *  org.bukkit.Material
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package com.avrex.crates.gui;

import com.avrex.crates.util.MessageUtil;
import java.util.ArrayList;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class GuiUtil {
    private GuiUtil() {
    }

    public static ItemStack item(Material material, String name, String ... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(MessageUtil.color(name));
            ArrayList<Component> loreList = new ArrayList<Component>();
            for (String line : lore) {
                loreList.add(MessageUtil.color(line));
            }
            meta.lore(loreList);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack filler(Material material) {
        return GuiUtil.item(material != null ? material : Material.GRAY_STAINED_GLASS_PANE, " ", new String[0]);
    }

    public static ItemStack backButton() {
        return GuiUtil.item(Material.ARROW, "&c&lGERI DON", "&7Onceki menuye donmek icin tikla.");
    }

    public static ItemStack closeButton() {
        return GuiUtil.item(Material.BARRIER, "&c&lKAPAT", "&7Menuyu kapatmak icin tikla.");
    }
}

