package com.avrex.crates.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;

import java.util.Map;

public final class MessageUtil {
    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.legacyAmpersand();
    private MessageUtil() {}

    public static Component color(String text) {
        if (text == null) return Component.empty();
        return SERIALIZER.deserialize(text);
    }

    public static String strip(String text) {
        if (text == null) return "";
        return SERIALIZER.serialize(color(text));
    }

    public static String plain(String text) {
        if (text == null) return "";
        return net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(color(text));
    }

    public static Component apply(String template, Map<String, String> placeholders) {
        if (template == null) return Component.empty();
        String result = template;
        if (placeholders != null) {
            for (Map.Entry<String, String> e : placeholders.entrySet()) {
                result = result.replace("%" + e.getKey() + "%", e.getValue() == null ? "" : e.getValue());
            }
        }
        return color(result);
    }

    public static void send(CommandSender sender, String template, Map<String, String> placeholders) {
        if (sender == null || template == null) return;
        sender.sendMessage(apply(template, placeholders));
    }

    public static void send(CommandSender sender, String template) {
        send(sender, template, Map.of());
    }
}
