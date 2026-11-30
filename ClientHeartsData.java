package com.example.rainbowmod.client;

/** Что сервер сообщил клиенту о выбранных сердцах. */
public final class ClientHeartsData {
    public static boolean active = false;
    public static int variant = 0;
    public static int count = 10;

    private ClientHeartsData() {}

    public static void set(boolean a, int v, int c) {
        active = a;
        variant = v;
        count = c;
    }
}
