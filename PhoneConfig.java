package com.example.rainbowmod.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Настройки телефона: тема, контакты, заготовленные ответы и история переписки. Хранится в config/rainbowmod_phone.json. */
public final class PhoneConfig {
    public static class Rule {
        public String trigger = "";
        public String reply = "";
    }

    public static class Msg {
        public boolean mine;
        public String text = "";

        public Msg() {}

        public Msg(boolean mine, String text) {
            this.mine = mine;
            this.text = text;
        }
    }

    public static class Contact {
        public String nick = "Friend";
        public List<Rule> rules = new ArrayList<>();
        public List<Msg> history = new ArrayList<>();
    }

    public int theme = 0;
    public List<Contact> contacts = new ArrayList<>();

    private static PhoneConfig instance;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("rainbowmod_phone.json");
    }

    public static PhoneConfig get() {
        if (instance == null) instance = load();
        return instance;
    }

    private static PhoneConfig load() {
        PhoneConfig c = null;
        try {
            Path p = file();
            if (Files.exists(p)) {
                try (Reader r = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
                    c = GSON.fromJson(r, PhoneConfig.class);
                }
            }
        } catch (Exception ignored) {
            c = null;
        }
        if (c == null) c = new PhoneConfig();
        if (c.contacts == null) c.contacts = new ArrayList<>();
        for (Contact ct : c.contacts) {
            if (ct.nick == null) ct.nick = "";
            if (ct.rules == null) ct.rules = new ArrayList<>();
            if (ct.history == null) ct.history = new ArrayList<>();
        }
        if (c.contacts.isEmpty()) {
            Contact f = new Contact();
            Rule r = new Rule();
            r.trigger = "hi";
            r.reply = "Hello!";
            f.rules.add(r);
            c.contacts.add(f);
        }
        c.theme = Math.max(0, Math.min(4, c.theme));
        return c;
    }

    public void save() {
        try {
            Files.createDirectories(file().getParent());
            try (Writer w = Files.newBufferedWriter(file(), StandardCharsets.UTF_8)) {
                GSON.toJson(this, w);
            }
        } catch (IOException ignored) {
            // не критично
        }
    }

    private static String norm(String s) {
        return s.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }

    /** Ответ собеседника на сообщение: точное совпадение, иначе правило с пустым «если пишешь». */
    public String findReply(Contact c, String text) {
        String n = norm(text);
        String fallback = null;
        for (Rule r : c.rules) {
            if (r.reply == null || r.reply.isBlank()) continue;
            String t = norm(r.trigger == null ? "" : r.trigger);
            if (t.isEmpty()) {
                if (fallback == null) fallback = r.reply;
            } else if (t.equals(n)) {
                return r.reply;
            }
        }
        return fallback;
    }
}
