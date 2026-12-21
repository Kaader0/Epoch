package com.epoch.epochcore.tech;

import com.epoch.epochcore.EpochCore;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** One technology of the country or player tree. All of them are listed in resources/epochcore/techs.json. */
public record Tech(String id, String name, String tree, String category, double cost, List<String> requires,
                   double intelBonus, String icon, String description) {

    /** Every tech by id, in the order of techs.json. Same on the client and the server (both read the jar). */
    public static final Map<String, Tech> ALL = load();

    public boolean isCountry() {
        return "country".equals(tree);
    }

    private static Map<String, Tech> load() {
        Map<String, Tech> map = new LinkedHashMap<>();
        try (Reader r = new InputStreamReader(Objects.requireNonNull(
                Tech.class.getResourceAsStream("/epochcore/techs.json")), StandardCharsets.UTF_8)) {
            for (var e : new Gson().fromJson(r, JsonObject.class).getAsJsonArray("techs")) {
                Tech t = new Gson().fromJson(e, Tech.class);
                map.put(t.id, new Tech(t.id, t.name, t.tree, t.category, t.cost,
                        t.requires == null ? List.of() : t.requires, t.intelBonus,
                        t.icon == null ? "minecraft:paper" : t.icon, t.description == null ? "" : t.description));
            }
        } catch (Exception e) {
            throw new IllegalStateException("Epoch: could not read epochcore/techs.json", e);
        }
        for (Tech t : map.values()) {
            for (String req : t.requires) {
                if (!map.containsKey(req)) EpochCore.LOGGER.error("Tech {} requires unknown tech {}", t.id, req);
            }
        }
        return map;
    }
}
