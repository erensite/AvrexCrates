package com.avrex.crates.gui;

import com.avrex.crates.util.MessageUtil;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public final class GuiUtil {
    private GuiUtil() {}

    public static ItemStack item(Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(MessageUtil.color(name));
            List<net.kyori.adventure.text.Component> loreList = new ArrayList<>();
            for (String line : lore) loreList.add(MessageUtil.color(line));
            meta.lore(loreList);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack filler(Material material) {
        return item(material != null ? material : Material.GRAY_STAINED_GLASS_PANE, " ");
    }

    public static ItemStack backButton() {
        return item(Material.ARROW, "&c&lGERI DON", "&7Onceki menuye donmek icin tikla.");
    }

    public static ItemStack closeButton() {
        return item(Material.BARRIER, "&c&lKAPAT", "&7Menuyu kapatmak icin tikla.");
    }
}
