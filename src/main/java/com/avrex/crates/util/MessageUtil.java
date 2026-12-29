/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.Component
 *  net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
 *  net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
 *  org.bukkit.command.CommandSender
 */
package com.avrex.crates.util;

import java.util.Map;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.command.CommandSender;

public final class MessageUtil {
    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.legacyAmpersand();

    private MessageUtil() {
    }

    public static Component color(String text) {
        if (text == null) {
            return Component.empty();
        }
        return SERIALIZER.deserialize(text);
    }

    public static String strip(String text) {
        if (text == null) {
            return "";
        }
        return SERIALIZER.serialize(MessageUtil.color(text));
    }

    public static String plain(String text) {
        if (text == null) {
            return "";
        }
        return PlainTextComponentSerializer.plainText().serialize(MessageUtil.color(text));
    }

    public static Component apply(String template, Map<String, String> placeholders) {
        if (template == null) {
            return Component.empty();
        }
        String result = template;
        if (placeholders != null) {
            for (Map.Entry<String, String> e : placeholders.entrySet()) {
                result = result.replace("%" + e.getKey() + "%", e.getValue() == null ? "" : (CharSequence)e.getValue());
            }
        }
        return MessageUtil.color(result);
    }

    public static void send(CommandSender sender, String template, Map<String, String> placeholders) {
        if (sender == null || template == null) {
            return;
        }
        sender.sendMessage(MessageUtil.apply(template, placeholders));
    }

    public static void send(CommandSender sender, String template) {
        MessageUtil.send(sender, template, Map.of());
    }
}

