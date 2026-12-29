package com.avrex.crates.manager;

import com.avrex.crates.AvrexCrates;
import com.avrex.crates.model.Crate;
import com.avrex.crates.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Display;
import org.bukkit.entity.TextDisplay;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Kasa bloklari ustunde TextDisplay hologramlari.
 * Paper 1.21 native Display entity kullanir, ekstra plugin gerekmez.
 */
public class HologramManager {

    private final AvrexCrates plugin;
    private final Map<String, List<TextDisplay>> holograms = new ConcurrentHashMap<>();

    public HologramManager(AvrexCrates plugin) {
        this.plugin = plugin;
    }

    public void spawnFor(Location blockLoc, Crate crate) {
        if (crate == null || !crate.isHologramEnabled()) return;
        removeFor(blockLoc);
        Location center = blockLoc.clone().add(0.5, 0, 0.5);
        List<TextDisplay> displays = new ArrayList<>();

        double y = 1.55;
        List<String> lines = crate.getHologramLines();
        // Satirlari ters sirada yukari diz (ilk satir en ustte)
        for (int i = lines.size() - 1; i >= 0; i--) {
            String raw = lines.get(i);
            String text = raw.replace("%crate%", MessageUtil.plain(crate.getDisplayName()))
                    .replace("%crate_id%", crate.getId())
                    .replace("%keys%", String.valueOf(crate.getRequiredKeys()));
            Location loc = center.clone();
            loc.setY(blockLoc.getY() + y);
            final float scale = (i == 0) ? 1.0f : 0.85f;
            final String displayText = text;
            TextDisplay display = blockLoc.getWorld().spawn(loc, TextDisplay.class, entity -> {
                entity.text(MessageUtil.color(displayText));
                entity.setBillboard(Display.Billboard.CENTER);
                entity.setAlignment(TextDisplay.TextAlignment.CENTER);
                entity.setBackgroundColor(org.bukkit.Color.fromARGB(0, 0, 0, 0));
                entity.setShadowed(true);
                entity.setSeeThrough(false);
                entity.setPersistent(false);
                entity.setTransformation(new Transformation(
                        new Vector3f(0, 0, 0),
                        new Quaternionf(0, 0, 0, 1),
                        new Vector3f(scale, scale, scale),
                        new Quaternionf(0, 0, 0, 1)));
            });
            displays.add(display);
            y += 0.32;
        }
        holograms.put(PlacedCrateManager.keyOf(blockLoc), displays);
    }

    public void removeFor(Location blockLoc) {
        List<TextDisplay> list = holograms.remove(PlacedCrateManager.keyOf(blockLoc));
        if (list != null) {
            for (TextDisplay d : list) if (d != null && d.isValid()) d.remove();
        }
    }

    public void spawnAll() {
        for (Map.Entry<String, String> e : plugin.getPlacedManager().getAll().entrySet()) {
            Location loc = PlacedCrateManager.parseKey(e.getKey());
            Crate crate = plugin.getCrateManager().getCrate(e.getValue());
            if (loc != null && crate != null) {
                // Chunk yuklu degilse spawn basarisiz olabilir, hata firlatma
                try {
                    spawnFor(loc, crate);
                } catch (Exception ignored) {}
            }
        }
    }

    public void removeAll() {
        for (List<TextDisplay> list : holograms.values()) {
            for (TextDisplay d : list) if (d != null && d.isValid()) d.remove();
        }
        holograms.clear();
    }

    public void refresh(Location blockLoc, Crate crate) {
        removeFor(blockLoc);
        spawnFor(blockLoc, crate);
    }
}
