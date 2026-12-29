package com.avrex.crates.util;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Vanilla + ItemsAdder + Nexo + Oraxen item uretimi.
 * Plugin yoksa sessizce vanilla material'a duser, hata firlatmaz.
 */
public final class ItemUtil {
    private ItemUtil() {}

    public static boolean hasPlugin(String name) {
        return Bukkit.getPluginManager().getPlugin(name) != null;
    }

    public static ItemStack build(String materialName, String itemsAdderId, String nexoId, String oraxenId,
                                  int amount, String displayName, List<String> lore) {
        ItemStack item = null;

        // --- ItemsAdder ---
        if (itemsAdderId != null && !itemsAdderId.isBlank() && hasPlugin("ItemsAdder")) {
            item = buildItemsAdder(itemsAdderId);
        }
        // --- Nexo ---
        if (item == null && nexoId != null && !nexoId.isBlank() && hasPlugin("Nexo")) {
            item = buildNexo(nexoId);
        }
        // --- Oraxen ---
        if (item == null && oraxenId != null && !oraxenId.isBlank() && hasPlugin("Oraxen")) {
            item = buildOraxen(oraxenId);
        }
        // --- Vanilla fallback ---
        if (item == null) {
            Material mat = Material.matchMaterial(materialName == null ? "PAPER" : materialName);
            if (mat == null) mat = Material.PAPER;
            item = new ItemStack(mat);
        }
        item.setAmount(Math.max(1, amount));
        if (displayName != null && !displayName.isBlank()) {
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.displayName(MessageUtil.color(displayName));
                if (lore != null && !lore.isEmpty()) {
                    List<net.kyori.adventure.text.Component> comps = new ArrayList<>();
                    for (String line : lore) comps.add(MessageUtil.color(line));
                    meta.lore(comps);
                }
                item.setItemMeta(meta);
            }
        }
        return item;
    }

    private static ItemStack buildItemsAdder(String id) {
        try {
            Class<?> customStack = Class.forName("dev.lone.itemsadder.api.CustomStack");
            Method getInstance = customStack.getMethod("getInstance", String.class);
            Object cs = getInstance.invoke(null, id);
            if (cs == null) return null;
            Method getItemStack = customStack.getMethod("getItemStack");
            Object result = getItemStack.invoke(cs);
            if (result instanceof ItemStack is) return is.clone();
        } catch (Throwable ignored) {}
        return null;
    }

    private static ItemStack buildNexo(String id) {
        try {
            Class<?> api = Class.forName("com.nexomc.nexo.api.NexoItems");
            for (String methodName : new String[]{"itemFromId", "getItemById", "buildItem"}) {
                try {
                    Method m = api.getMethod(methodName, String.class);
                    Object result = m.invoke(null, id);
                    if (result instanceof ItemStack is) return is.clone();
                } catch (NoSuchMethodException ignored) {}
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static ItemStack buildOraxen(String id) {
        try {
            Class<?> api = Class.forName("io.th0rgal.oraxen.api.OraxenItems");
            Method m = api.getMethod("getItemById", String.class);
            Object builder = m.invoke(null, id);
            if (builder == null) return null;
            Method build = builder.getClass().getMethod("build");
            Object result = build.invoke(builder);
            if (result instanceof ItemStack is) return is.clone();
        } catch (Throwable ignored) {}
        return null;
    }

    /** Esyanin ItemsAdder/Nexo/Oraxen id'sini dondurur (yoksa ""). */
    public static String customIdOf(ItemStack item, String type) {
        if (item == null) return "";
        try {
            if ("itemsadder".equalsIgnoreCase(type) && hasPlugin("ItemsAdder")) {
                Class<?> cs = Class.forName("dev.lone.itemsadder.api.CustomStack");
                Method byItem = cs.getMethod("byItemStack", ItemStack.class);
                Object custom = byItem.invoke(null, item);
                if (custom != null) {
                    Method getId = cs.getMethod("getId");
                    Object id = getId.invoke(custom);
                    return id != null ? id.toString() : "";
                }
            }
            if ("nexo".equalsIgnoreCase(type) && hasPlugin("Nexo")) {
                Class<?> api = Class.forName("com.nexomc.nexo.api.NexoItems");
                for (String mn : new String[]{"idFromItem", "getIdFromItem"}) {
                    try {
                        Method m = api.getMethod(mn, ItemStack.class);
                        Object id = m.invoke(null, item);
                        return id != null ? id.toString() : "";
                    } catch (NoSuchMethodException ignored) {}
                }
            }
            if ("oraxen".equalsIgnoreCase(type) && hasPlugin("Oraxen")) {
                Class<?> api = Class.forName("io.th0rgal.oraxen.api.OraxenItems");
                Method m = api.getMethod("getIdByItem", ItemStack.class);
                Object id = m.invoke(null, item);
                return id != null ? id.toString() : "";
            }
        } catch (Throwable ignored) {}
        return "";
    }
}
