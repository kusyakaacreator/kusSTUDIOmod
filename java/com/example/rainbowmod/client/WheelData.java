package com.example.rainbowmod.client;

import com.example.rainbowmod.RainbowMod;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Настройки колёс фортуны (тема и 5 вариантов на каждое колесо). Хранится в config/rainbowmod_wheel.json. */
public final class WheelData {
    /** Цвета 5 мест: синий, красный, жёлтый, голубой, зелёный. */
    public static final int[] COLORS = {0xFF2F6BFF, 0xFFE53935, 0xFFFDD835, 0xFF4FC3F7, 0xFF43A047};

    public static final String[][] OPTIONS = {
            {"hulk", "spiderman", "ironman", "superman", "venom"},
            {"creeper", "skeleton", "golem", "warden", "enderman", "ifrit"}};

    public static class Entry {
        public int theme = 0;
        public int[] slots = {0, 1, 2, 3, 4};
    }

    private static class Store {
        public Map<String, Entry> wheels = new HashMap<>();
    }

    private static Store store;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private WheelData() {}

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("rainbowmod_wheel.json");
    }

    private static Store store() {
        if (store == null) {
            Store s = null;
            try {
                Path p = file();
                if (Files.exists(p)) {
                    try (Reader r = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
                        s = GSON.fromJson(r, Store.class);
                    }
                }
            } catch (Exception ignored) {
                s = null;
            }
            if (s == null) s = new Store();
            if (s.wheels == null) s.wheels = new HashMap<>();
            store = s;
        }
        return store;
    }

    public static void save() {
        try {
            Files.createDirectories(file().getParent());
            try (Writer w = Files.newBufferedWriter(file(), StandardCharsets.UTF_8)) {
                GSON.toJson(store(), w);
            }
        } catch (IOException ignored) {
            // не критично
        }
    }

    public static String keyFor(BlockPos pos) {
        Level lvl = Minecraft.getInstance().level;
        String dim = lvl == null ? "?" : lvl.dimension().location().toString();
        return dim + "|" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
    }

    /** Возвращает (и при необходимости исправляет) настройки колеса. */
    public static Entry get(String key) {
        Entry e = store().wheels.computeIfAbsent(key, k -> new Entry());
        e.theme = Math.max(0, Math.min(OPTIONS.length - 1, e.theme));
        if (e.slots == null || e.slots.length != 5) e.slots = new int[]{0, 1, 2, 3, 4};
        int n = OPTIONS[e.theme].length;
        for (int i = 0; i < 5; i++) {
            if (e.slots[i] < 0 || e.slots[i] >= n) e.slots[i] = i % n;
        }
        return e;
    }

    public static String optionId(Entry e, int slot) {
        return OPTIONS[e.theme][e.slots[slot]];
    }

    public static Component name(String id) {
        return switch (id) {
            case "creeper" -> Component.translatable("entity.minecraft.creeper");
            case "skeleton" -> Component.translatable("entity.minecraft.skeleton");
            case "golem" -> Component.translatable("entity.minecraft.iron_golem");
            case "warden" -> Component.translatable("entity.minecraft.warden");
            case "enderman" -> Component.translatable("entity.minecraft.enderman");
            case "ifrit" -> Component.translatable("entity.minecraft.blaze");
            default -> Component.translatable("gui.rainbowmod.hero." + id);
        };
    }

    public static ResourceLocation head(String id) {
        return new ResourceLocation(RainbowMod.MODID, "textures/gui/wheel/" + id + ".png");
    }
}
