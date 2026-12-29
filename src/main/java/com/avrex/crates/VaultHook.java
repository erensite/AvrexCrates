/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.milkbowl.vault.economy.Economy
 *  org.bukkit.Bukkit
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.plugin.RegisteredServiceProvider
 */
package com.avrex.crates;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.RegisteredServiceProvider;

public final class VaultHook {
    private static Economy economy;
    private static boolean tried;

    private VaultHook() {
    }

    public static Economy getEconomy() {
        if (economy != null) {
            return economy;
        }
        if (tried) {
            return null;
        }
        tried = true;
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            return null;
        }
        RegisteredServiceProvider rsp = Bukkit.getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return null;
        }
        economy = (Economy)rsp.getProvider();
        return economy;
    }

    public static boolean hasEconomy() {
        return VaultHook.getEconomy() != null;
    }

    public static boolean has(OfflinePlayer player, double amount) {
        Economy eco = VaultHook.getEconomy();
        if (eco == null) {
            return true;
        }
        return eco.has(player, amount);
    }

    public static boolean withdraw(OfflinePlayer player, double amount) {
        Economy eco = VaultHook.getEconomy();
        if (eco == null) {
            return true;
        }
        return eco.withdrawPlayer(player, amount).transactionSuccess();
    }

    public static boolean deposit(OfflinePlayer player, double amount) {
        Economy eco = VaultHook.getEconomy();
        if (eco == null) {
            return false;
        }
        return eco.depositPlayer(player, amount).transactionSuccess();
    }

    static {
        tried = false;
    }
}

