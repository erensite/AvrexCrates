package com.avrex.crates.command;

import com.avrex.crates.AvrexCrates;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class KasaTabCompleter implements TabCompleter {

    private final AvrexCrates plugin;

    public KasaTabCompleter(AvrexCrates plugin) {
        this.plugin = plugin;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                      @NotNull String alias, @NotNull String[] args) {
        String cmd = command.getName().toLowerCase(Locale.ROOT);
        List<String> out = new ArrayList<>();
        String last = args.length > 0 ? args[args.length - 1] : "";

        if (cmd.equals("kasa")) {
            if (args.length == 1) {
                out.addAll(List.of("menu", "ac", "onizleme", "info"));
                plugin.getCrateManager().getEnabledCrates().forEach(c -> out.add(c.getId()));
            } else if (args.length == 2 && (args[0].equalsIgnoreCase("ac") || args[0].equalsIgnoreCase("onizleme"))) {
                plugin.getCrateManager().getEnabledCrates().forEach(c -> out.add(c.getId()));
            }
        } else if (cmd.equals("anahtar")) {
            if (args.length == 1) {
                out.addAll(List.of("bak", "ver", "al", "ayarla", "tumunever", "sifirla"));
            } else if (args.length == 2 && (args[0].equalsIgnoreCase("ver") || args[0].equalsIgnoreCase("al")
                    || args[0].equalsIgnoreCase("ayarla") || args[0].equalsIgnoreCase("bak") || args[0].equalsIgnoreCase("sifirla"))) {
                org.bukkit.Bukkit.getOnlinePlayers().forEach(p -> out.add(p.getName()));
            } else if (args.length == 3 && (args[0].equalsIgnoreCase("ver") || args[0].equalsIgnoreCase("al") || args[0].equalsIgnoreCase("ayarla"))) {
                plugin.getCrateManager().getCrates().forEach(c -> out.add(c.getId()));
            } else if (args.length == 2 && args[0].equalsIgnoreCase("tumunever")) {
                plugin.getCrateManager().getCrates().forEach(c -> out.add(c.getId()));
            }
        } else if (cmd.equals("kasadm")) {
            if (args.length == 1) {
                out.addAll(List.of("menu", "reload", "liste", "olustur", "sil", "yerlestir", "kaldir",
                        "setname", "setblockmaterial", "setanim", "setcost", "setkeys", "setholo", "setenabled",
                        "setkey", "odul-ekle", "odul-set", "odul-sil", "odulver", "yardim"));
            } else if (args.length == 2) {
                String sub = args[0].toLowerCase(Locale.ROOT);
                if (List.of("sil", "yerlestir", "setname", "setblockmaterial", "setanim", "setcost", "setkeys",
                        "setholo", "setenabled", "setkey", "odul-ekle", "odul-set", "odul-sil").contains(sub)) {
                    plugin.getCrateManager().getCrates().forEach(c -> out.add(c.getId()));
                } else if (sub.equals("odulver")) {
                    org.bukkit.Bukkit.getOnlinePlayers().forEach(p -> out.add(p.getName()));
                }
            } else if (args.length == 3) {
                String sub = args[0].toLowerCase(Locale.ROOT);
                if (sub.equals("setanim")) out.addAll(List.of("secilebilir", "hizli-donme", "yavas-donme", "tek-atama"));
                else if (sub.equals("setkey")) out.addAll(List.of("fiziksel", "sanal"));
                else if (sub.equals("setholo") || sub.equals("setenabled")) out.addAll(List.of("on", "off"));
                else if (sub.equals("odul-set")) {
                    var crate = plugin.getCrateManager().getCrate(args[1]);
                    if (crate != null) crate.getRewards().keySet().forEach(out::add);
                } else if (sub.equals("odul-sil")) {
                    var crate = plugin.getCrateManager().getCrate(args[1]);
                    if (crate != null) crate.getRewards().keySet().forEach(out::add);
                } else if (sub.equals("odulver")) {
                    plugin.getCrateManager().getCrates().forEach(c -> out.add(c.getId()));
                }
            } else if (args.length == 4 && args[0].equalsIgnoreCase("odul-set")) {
                out.addAll(List.of("ad", "sans", "miktar", "material", "itemsadder", "nexo", "oraxen"));
            }
        }
        return StringUtil.copyPartialMatches(last, out, new ArrayList<>());
    }
}
