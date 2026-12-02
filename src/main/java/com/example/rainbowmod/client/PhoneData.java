package com.example.rainbowmod.client;

import com.google.gson.Gson;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Локальные настройки телефона: тема, ник собеседника и его заготовленные ответы. */
public class PhoneData {
    public static final int REPLY_SLOTS = 5;
    private static final Gson GSON = new Gson();
    private static final Random RANDOM = new Random();
    private static PhoneData instance;

    public int theme = 0;
    public String nick = "Друг";
    public List<String> replies = new ArrayList<>(List.of(
            "Привет! Всё отлично, а у тебя?", "Ого, круто!", "Давай позже созвонимся", "Хаха, понял :)", ""));

    /** История чата живёт только в рамках сессии. */
    public final transient List<String[]> history = new ArrayList<>();

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("rainbowmod_phone.json");
    }

    public static PhoneData get() {
        if (instance == null) {
            try {
                instance = GSON.fromJson(Files.readString(file()), PhoneData.class);
            } catch (IOException | RuntimeException e) {
                instance = null;
            }
            if (instance == null) instance = new PhoneData();
            while (instance.replies.size() < REPLY_SLOTS) instance.replies.add("");
        }
        return instance;
    }

    public void save() {
        try {
            Files.writeString(file(), GSON.toJson(this));
        } catch (IOException ignored) {
        }
    }

    /** Случайный заготовленный ответ собеседника (null, если ничего не задано). */
    public String randomReply() {
        List<String> filled = replies.stream().filter(r -> !r.isBlank()).toList();
        return filled.isEmpty() ? null : filled.get(RANDOM.nextInt(filled.size()));
    }
}
