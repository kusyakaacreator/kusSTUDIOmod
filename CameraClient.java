package com.example.rainbowmod.client;

/** Состояние режима камеры (только клиент). */
public final class CameraClient {
    public static boolean active = false;
    public static double zoom = 1.0;
    public static double zoomTarget = 1.0;
    public static long startMs = 0L;

    private CameraClient() {}

    public static void toggle() {
        active = !active;
        zoom = 1.0;
        zoomTarget = 1.0;
        startMs = System.currentTimeMillis();
    }

    public static void off() {
        active = false;
        zoom = 1.0;
        zoomTarget = 1.0;
    }
}
