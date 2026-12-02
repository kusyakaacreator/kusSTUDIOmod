# kusSTUDIOmod — 1.3.1 (Minecraft 1.20.1 / Forge)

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

## New in 1.2.1

- Smaller amanita and Milkey models, updated money textures, a better-fitting worn crown, and a seated toy with a left-click thank-you message.
- Added two bilingual protest sign designs.
- Spider web now reaches farther, briefly binds hit players, displays a release timer, and removes placed web after 50 seconds.
- The propeller cap allows a slightly faster descent. Small players can remain upright while moving through low spaces.
- Added angel wings for free flight and fall protection, plus a boxing glove with selectable knockback and a short stun.
- Added a throwable 3D poop item/projectile that nauseates entities and leaves smoky splats which disappear after 35 seconds.

## New in 1.3.1

- Lightning is a throwable 3D item that calls down a lightning strike when it hits.
- The snow shooter has three left-click selectable modes: single snowballs, occasional 5-second ice-cube freezes, and a volley that can cover a player's screen in snow.
- The cage trap resembles a chest. Opening it starts a full-screen timed lock-picking challenge with three attempts; failing holds the player in place for 150 seconds.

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
| Toy | Left-click while holding | Show the thank-you message |
| Toy | Right-click when placed | Show the thank-you message |
| Protest sign | Left-click, or right-click with an empty hand | Change the picture |
| Boxing glove | Left-click | Cycle knockback distance from 1 to 30 blocks |
| Boxing glove | Right-click | Punch the targeted entity |
| Angel wings | Right-click while held | Equip in the chest slot |
| Angel wings | Double-tap jump | Toggle free flight while equipped |
| Poop | Right-click | Throw; nauseates entities and leaves a temporary splat on blocks |
| Lightning | Right-click | Throw; calls down lightning where it hits |
| Snow shooter | Left-click | Cycle between snowball, ice and volley modes |
| Snow shooter | Right-click | Fire the selected mode |
| Cage trap | Place and open | Try the three-attempt lock-picking challenge |
| Hearts | Right-click | Open heart settings |

Phone settings and fortune-wheel selections are stored in the local `config/` directory.
