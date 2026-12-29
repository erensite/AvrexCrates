/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Color
 *  org.bukkit.Location
 *  org.bukkit.entity.Display$Billboard
 *  org.bukkit.entity.TextDisplay
 *  org.bukkit.entity.TextDisplay$TextAlignment
 *  org.bukkit.util.Transformation
 *  org.joml.Quaternionf
 *  org.joml.Vector3f
 */
package com.avrex.crates.manager;

import com.avrex.crates.AvrexCrates;
import com.avrex.crates.manager.PlacedCrateManager;
import com.avrex.crates.model.Crate;
import com.avrex.crates.util.MessageUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.Display;
import org.bukkit.entity.TextDisplay;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class HologramManager {
    private final AvrexCrates plugin;
    private final Map<String, List<TextDisplay>> holograms = new ConcurrentHashMap<String, List<TextDisplay>>();

    public HologramManager(AvrexCrates plugin) {
        this.plugin = plugin;
    }

    public void spawnFor(Location blockLoc, Crate crate) {
        if (crate == null || !crate.isHologramEnabled()) {
            return;
        }
        this.removeFor(blockLoc);
        Location center = blockLoc.clone().add(0.5, 0.0, 0.5);
        ArrayList<TextDisplay> displays = new ArrayList<TextDisplay>();
        double y = 1.55;
        List<String> lines = crate.getHologramLines();
        for (int i = lines.size() - 1; i >= 0; --i) {
            String raw = lines.get(i);
            String text = raw.replace("%crate%", MessageUtil.plain(crate.getDisplayName())).replace("%crate_id%", crate.getId()).replace("%keys%", String.valueOf(crate.getRequiredKeys()));
            Location loc = center.clone();
            loc.setY(blockLoc.getY() + y);
            float scale = i == 0 ? 1.0f : 0.85f;
            String displayText = text;
            TextDisplay display = (TextDisplay)blockLoc.getWorld().spawn(loc, TextDisplay.class, entity -> {
                entity.text(MessageUtil.color(displayText));
                entity.setBillboard(Display.Billboard.CENTER);
                entity.setAlignment(TextDisplay.TextAlignment.CENTER);
                entity.setBackgroundColor(Color.fromARGB((int)0, (int)0, (int)0, (int)0));
                entity.setShadowed(true);
                entity.setSeeThrough(false);
                entity.setPersistent(false);
                entity.setTransformation(new Transformation(new Vector3f(0.0f, 0.0f, 0.0f), new Quaternionf(0.0f, 0.0f, 0.0f, 1.0f), new Vector3f(scale, scale, scale), new Quaternionf(0.0f, 0.0f, 0.0f, 1.0f)));
            });
            displays.add(display);
            y += 0.32;
        }
        this.holograms.put(PlacedCrateManager.keyOf(blockLoc), displays);
    }

    public void removeFor(Location blockLoc) {
        List<TextDisplay> list = this.holograms.remove(PlacedCrateManager.keyOf(blockLoc));
        if (list != null) {
            for (TextDisplay d : list) {
                if (d == null || !d.isValid()) continue;
                d.remove();
            }
        }
    }

    public void spawnAll() {
        for (Map.Entry<String, String> e : this.plugin.getPlacedManager().getAll().entrySet()) {
            Location loc = PlacedCrateManager.parseKey(e.getKey());
            Crate crate = this.plugin.getCrateManager().getCrate(e.getValue());
            if (loc == null || crate == null) continue;
            try {
                this.spawnFor(loc, crate);
            }
            catch (Exception exception) {}
        }
    }

    public void removeAll() {
        for (List<TextDisplay> list : this.holograms.values()) {
            for (TextDisplay d : list) {
                if (d == null || !d.isValid()) continue;
                d.remove();
            }
        }
        this.holograms.clear();
    }

    public void refresh(Location blockLoc, Crate crate) {
        this.removeFor(blockLoc);
        this.spawnFor(blockLoc, crate);
    }
}

