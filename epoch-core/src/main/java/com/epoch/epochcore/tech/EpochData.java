package com.epoch.epochcore.tech;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Intelligence, technologies and nations of one world (saved in data/epoch_tech.dat).
 * Kept per UUID rather than on the player entity, so offline members still count toward their nation.
 */
public class EpochData extends SavedData {

    /** Nation intelligence per second = sum of its members' intelligence / K. */
    public static final double K = 5000;

    public static class PlayerInfo {
        public double intel;
        public final Set<String> techs = new LinkedHashSet<>();
        public String nation = "";
    }

    public static class Nation {
        public final String name;
        public final Set<UUID> members = new LinkedHashSet<>();
        public final Set<String> techs = new LinkedHashSet<>();
        public String researching = "";
        public double progress;

        Nation(String name) {
            this.name = name;
        }
    }

    public final Map<UUID, PlayerInfo> players = new HashMap<>();
    /** By lower-case name. */
    public final Map<String, Nation> nations = new HashMap<>();

    public static EpochData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new Factory<>(EpochData::new, EpochData::load, null), "epoch_tech");
    }

    public PlayerInfo player(UUID id) {
        return players.computeIfAbsent(id, k -> new PlayerInfo());
    }

    public Nation nationOf(UUID id) {
        PlayerInfo p = players.get(id);
        return p == null ? null : nations.get(p.nation.toLowerCase());
    }

    public double rate(Nation n) {
        double sum = 0;
        for (UUID m : n.members) sum += player(m).intel;
        return sum / K;
    }

    /** Adds intelligence for some work, raised by the intelBonus of the techs the player's nation has. */
    public void addIntel(UUID id, double amount) {
        Nation n = nationOf(id);
        double bonus = 0;
        if (n != null) for (String t : n.techs) bonus += Tech.ALL.containsKey(t) ? Tech.ALL.get(t).intelBonus() : 0;
        player(id).intel += amount * (1 + bonus);
        setDirty();
    }

    /** Whether the player (and their nation) has a tech, whichever tree it is in. */
    public boolean has(UUID id, String tech) {
        Tech t = Tech.ALL.get(tech);
        if (t == null) return false;
        if (!t.isCountry()) return player(id).techs.contains(tech);
        Nation n = nationOf(id);
        return n != null && n.techs.contains(tech);
    }

    /**
     * Player tech: learns it. Country tech: starts researching it for the player's nation.
     * Returns null on success, otherwise why not.
     */
    public String start(UUID id, String techId) {
        Tech t = Tech.ALL.get(techId);
        if (t == null) return "Unknown technology.";
        if (has(id, techId)) return "Already done.";
        for (String req : t.requires()) {
            if (!has(id, req)) return "Needs " + Tech.ALL.get(req).name() + " first.";
        }
        if (t.isCountry()) {
            Nation n = nationOf(id);
            if (n == null) return "Join a nation first.";
            if (!n.researching.isEmpty()) return "Already researching " + Tech.ALL.get(n.researching).name() + ".";
            n.researching = techId;
            n.progress = 0;
        } else {
            PlayerInfo p = player(id);
            if (p.intel < t.cost()) return "Needs " + (int) t.cost() + " intelligence.";
            p.intel -= t.cost();
            p.techs.add(techId);
        }
        setDirty();
        return null;
    }

    /** One second of research for every nation. Returns the techs that finished, as "nation:tech". */
    public List<String> tickSecond() {
        List<String> done = new ArrayList<>();
        for (Nation n : nations.values()) {
            Tech t = Tech.ALL.get(n.researching);
            if (t == null) {
                n.researching = "";
                continue;
            }
            n.progress += rate(n);
            if (n.progress >= t.cost()) {
                n.techs.add(t.id());
                n.researching = "";
                n.progress = 0;
                done.add(n.name + ":" + t.id());
            }
            setDirty();
        }
        return done;
    }

    // ------------------------------------------------------------------ save / load

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag ps = new CompoundTag();
        players.forEach((id, p) -> {
            CompoundTag c = new CompoundTag();
            c.putDouble("intel", p.intel);
            c.put("techs", strings(p.techs));
            c.putString("nation", p.nation);
            ps.put(id.toString(), c);
        });
        tag.put("players", ps);
        ListTag ns = new ListTag();
        for (Nation n : nations.values()) {
            CompoundTag c = new CompoundTag();
            c.putString("name", n.name);
            c.put("members", strings(n.members.stream().map(UUID::toString).toList()));
            c.put("techs", strings(n.techs));
            c.putString("researching", n.researching);
            c.putDouble("progress", n.progress);
            ns.add(c);
        }
        tag.put("nations", ns);
        return tag;
    }

    private static EpochData load(CompoundTag tag, HolderLookup.Provider registries) {
        EpochData d = new EpochData();
        CompoundTag ps = tag.getCompound("players");
        for (String key : ps.getAllKeys()) {
            CompoundTag c = ps.getCompound(key);
            PlayerInfo p = d.player(UUID.fromString(key));
            p.intel = c.getDouble("intel");
            p.techs.addAll(list(c, "techs"));
            p.nation = c.getString("nation");
        }
        for (Tag t : tag.getList("nations", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            Nation n = new Nation(c.getString("name"));
            list(c, "members").forEach(m -> n.members.add(UUID.fromString(m)));
            n.techs.addAll(list(c, "techs"));
            n.researching = c.getString("researching");
            n.progress = c.getDouble("progress");
            d.nations.put(n.name.toLowerCase(), n);
        }
        return d;
    }

    private static ListTag strings(Iterable<String> values) {
        ListTag l = new ListTag();
        values.forEach(v -> l.add(StringTag.valueOf(v)));
        return l;
    }

    private static Set<String> list(CompoundTag c, String key) {
        Set<String> s = new HashSet<>();
        for (Tag t : c.getList(key, Tag.TAG_STRING)) s.add(t.getAsString());
        return s;
    }

    public Nation createNation(String name) {
        Nation n = new Nation(name);
        nations.put(name.toLowerCase(), n);
        setDirty();
        return n;
    }
}
