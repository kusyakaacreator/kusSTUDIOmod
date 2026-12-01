# kusSTUDIOmod — 1.1.1 (Minecraft 1.20.1 / Forge)

## Build requirements

- Java 17 (JDK)
- Gradle 8.1.1
- Minecraft Forge 1.20.1, Forge 47.2.0

Open this folder as a Gradle project in IntelliJ IDEA, or run:

```bash
gradle build
```

The reobfuscated mod JAR is written to `build/libs/`.

## New in 1.1.1

- Camera item: right-click toggles the viewfinder, mouse wheel changes zoom.
- Web item: left-click switches between shooting and swinging; right-click performs the selected action.
- Phone: right-click opens the phone; left-click opens contact and message-rule setup. Messenger and wallpaper themes are functional. Calendar, map, TikTok, YouTube, Instagram and Twitter currently open placeholder screens as requested for this version.
- Heart item: half-heart mode is fixed to one half-heart; death animation shows a darkened screen, a cracking heart and the Game Over title.
- 3D-style items: Milkey chocolate bar, banknotes, surfboards, skis, camera, phone, plush toy and web.
- Fortune wheel block: right-click chooses the theme and five options; left-click starts the spin animation with winner, crown and confetti.
- Added Hebrew, Greek, Danish, Georgian, Croatian, Indonesian and Japanese translations.

## Controls

| Item | Control | Action |
|---|---|---|
| Camera | Right-click | Toggle camera view |
| Camera | Mouse wheel | Zoom in/out |
| Web | Left-click | Switch shoot/swing mode |
| Web | Right-click | Use selected web mode |
| Phone | Right-click | Open phone |
| Phone | Left-click | Configure contacts and reply rules |
| Phone | In phone UI | Messenger, chat, wallpaper themes |
| Fortune wheel | Right-click | Configure theme and five slots |
| Fortune wheel | Left-click | Spin |
| Plush toy | Right-click | Show the thank-you message |
| Hearts | Right-click | Open heart settings |

Phone settings and fortune-wheel selections are stored in the local `config/` directory.
