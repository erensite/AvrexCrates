/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.Component
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package com.avrex.crates.util;

import com.avrex.crates.util.MessageUtil;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class ItemUtil {
    private ItemUtil() {
    }

    public static boolean hasPlugin(String name) {
        return Bukkit.getPluginManager().getPlugin(name) != null;
    }

    public static ItemStack build(String materialName, String itemsAdderId, String nexoId, String oraxenId, int amount, String displayName, List<String> lore) {
        ItemMeta meta;
        ItemStack item = null;
        if (itemsAdderId != null && !itemsAdderId.isBlank() && ItemUtil.hasPlugin("ItemsAdder")) {
            item = ItemUtil.buildItemsAdder(itemsAdderId);
        }
        if (item == null && nexoId != null && !nexoId.isBlank() && ItemUtil.hasPlugin("Nexo")) {
            item = ItemUtil.buildNexo(nexoId);
        }
        if (item == null && oraxenId != null && !oraxenId.isBlank() && ItemUtil.hasPlugin("Oraxen")) {
            item = ItemUtil.buildOraxen(oraxenId);
        }
        if (item == null) {
            Material mat = Material.matchMaterial((String)(materialName == null ? "PAPER" : materialName));
            if (mat == null) {
                mat = Material.PAPER;
            }
            item = new ItemStack(mat);
        }
        item.setAmount(Math.max(1, amount));
        if (displayName != null && !displayName.isBlank() && (meta = item.getItemMeta()) != null) {
            meta.displayName(MessageUtil.color(displayName));
            if (lore != null && !lore.isEmpty()) {
                ArrayList<Component> comps = new ArrayList<Component>();
                for (String line : lore) {
                    comps.add(MessageUtil.color(line));
                }
                meta.lore(comps);
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    private static ItemStack buildItemsAdder(String id) {
        try {
            Class<?> customStack = Class.forName("dev.lone.itemsadder.api.CustomStack");
            Method getInstance = customStack.getMethod("getInstance", String.class);
            Object cs = getInstance.invoke(null, id);
            if (cs == null) {
                return null;
            }
            Method getItemStack = customStack.getMethod("getItemStack", new Class[0]);
            Object result = getItemStack.invoke(cs, new Object[0]);
            if (result instanceof ItemStack) {
                ItemStack is = (ItemStack)result;
                return is.clone();
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return null;
    }

    private static ItemStack buildNexo(String id) {
        try {
            Class<?> api = Class.forName("com.nexomc.nexo.api.NexoItems");
            for (String methodName : new String[]{"itemFromId", "getItemById", "buildItem"}) {
                try {
                    Method m = api.getMethod(methodName, String.class);
                    Object result = m.invoke(null, id);
                    if (!(result instanceof ItemStack)) continue;
                    ItemStack is = (ItemStack)result;
                    return is.clone();
                }
                catch (NoSuchMethodException noSuchMethodException) {
                    // empty catch block
                }
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return null;
    }

    private static ItemStack buildOraxen(String id) {
        try {
            Class<?> api = Class.forName("io.th0rgal.oraxen.api.OraxenItems");
            Method m = api.getMethod("getItemById", String.class);
            Object builder = m.invoke(null, id);
            if (builder == null) {
                return null;
            }
            Method build = builder.getClass().getMethod("build", new Class[0]);
            Object result = build.invoke(builder, new Object[0]);
            if (result instanceof ItemStack) {
                ItemStack is = (ItemStack)result;
                return is.clone();
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return null;
    }

    public static String customIdOf(ItemStack item, String type) {
        if (item == null) {
            return "";
        }
        try {
            Class<?> api;
            Class<?> cs;
            String[] byItem;
            Object custom;
            if ("itemsadder".equalsIgnoreCase(type) && ItemUtil.hasPlugin("ItemsAdder") && (custom = (byItem = (cs = Class.forName("dev.lone.itemsadder.api.CustomStack")).getMethod("byItemStack", ItemStack.class)).invoke(null, item)) != null) {
                Method getId = cs.getMethod("getId", new Class[0]);
                Object id = getId.invoke(custom, new Object[0]);
                return id != null ? id.toString() : "";
            }
            if ("nexo".equalsIgnoreCase(type) && ItemUtil.hasPlugin("Nexo")) {
                api = Class.forName("com.nexomc.nexo.api.NexoItems");
                for (String mn : new String[]{"idFromItem", "getIdFromItem"}) {
                    try {
                        Method m = api.getMethod(mn, ItemStack.class);
                        Object id = m.invoke(null, item);
                        return id != null ? id.toString() : "";
                    }
                    catch (NoSuchMethodException noSuchMethodException) {
                    }
                }
            }
            if ("oraxen".equalsIgnoreCase(type) && ItemUtil.hasPlugin("Oraxen")) {
                api = Class.forName("io.th0rgal.oraxen.api.OraxenItems");
                Method m = api.getMethod("getIdByItem", ItemStack.class);
                Object id = m.invoke(null, item);
                return id != null ? id.toString() : "";
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return "";
    }
}

