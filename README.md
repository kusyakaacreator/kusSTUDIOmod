# kusSTUDIOmod — 1.4.3 (Minecraft 1.20.1 / Forge)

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
- Spider web now reaches farther, briefly binds hit players, displays a release timer, and removes placed web after 50 seconds.
- The propeller cap allows a slightly faster descent. Small players can remain upright while moving through low spaces.
- Added angel wings for free flight and fall protection, plus a boxing glove with selectable knockback and a short stun.
- Added a throwable 3D poop item/projectile that nauseates entities and leaves smoky splats which disappear after 35 seconds.

## New in 1.4.3

- Cooldowns are now 1.5 s; cage imprisonment lasts 100 s; poop splats have a pressure-plate hitbox.
- Right-click on the web, snow shooter and glove opens a mode window with an icon per option.
- Reworked chest, banknote, cage, snow shooter, wings, spell, poop and lightning models.
- New: King's Sword, Fallen King's Sword (summons two Fallen Knights, infection), Fallen King's Helmet, Jester's Staff (minions, confetti volley, deadly joke).
- New mobs: Fallen Knight (two death animations) and Jester's minions (pig, toad, lizard).

- Phone: right-click opens it (slides up); arrows select apps, Enter opens. Messenger and wallpaper themes (incl. cornfield) work, other apps show "Not available yet". Left-click sets the contact nickname and canned replies.

## New in 1.3.2

- Removed the protest sign. Left and right mouse buttons are swapped for the web, boxing glove, snow shooter, poop and lightning.
- 5-second cooldown for the snow shooter, poop, boxing glove and lightning.
- New 3D models: poop, lightning, boxing glove, Brawl Stars style snow shooter, banknote bundle, cage-trap chest.
- Poop splats have three random brown smear variants; the web now renders with transparency.
- Ice shots always place a large ice block on the target; the volley fires as a queue of snowballs.
- Angel wings render with a flap animation; Shift takes off.
- Lightning flies briefly and strikes on contact; lock-picking marker is faster.
- New item: Spell (hold right-click for 5 seconds; blindness + burning on hit).

## New in 1.3.1

- Lightning is a throwable 3D item that calls down a lightning strike when it hits.
- The snow shooter has three left-click selectable modes: single snowballs, occasional 5-second ice-cube freezes, and a volley that can cover a player's screen in snow.
- The cage trap resembles a chest. Opening it starts a full-screen timed lock-picking challenge with three attempts; failing holds the player in place for 150 seconds.

## Controls

| Item | Control | Action |
|---|---|---|
| Camera | Right-click | Toggle camera view |
| Camera | Mouse wheel | Zoom in/out |
| Web | Right-click | Switch shoot/swing mode |
| Web | Left-click | Use selected web mode |
| Phone | Right-click | Open phone |
| Phone | Left-click | Configure contacts and reply rules |
| Phone | In phone UI | Messenger, chat, wallpaper themes |
| Fortune wheel | Right-click | Configure theme and five slots |
| Fortune wheel | Left-click | Spin |
| Toy | Left-click while holding | Show the thank-you message |
| Toy | Right-click when placed | Show the thank-you message |
| Boxing glove | Right-click | Cycle knockback distance from 1 to 30 blocks |
| Boxing glove | Left-click | Punch the targeted entity (5 s cooldown) |
| Angel wings | Right-click while held | Equip in the chest slot |
| Angel wings | Shift / double-tap jump | Take off and fly while equipped |
| Poop | Left-click | Throw; nauseates entities and leaves a temporary splat on blocks (5 s cooldown) |
| Lightning | Left-click | Throw a short-range bolt that strikes on contact (5 s cooldown) |
| Snow shooter | Right-click | Cycle between snowball, ice and queued volley modes |
| Snow shooter | Left-click | Fire the selected mode (5 s cooldown) |
| King's sword | Right-click | Royal Decree: Strength and Resistance for 10 s (30 s cooldown) |
| Fallen King's sword | Right-click | Choose Summon knights / Infection |
| Fallen King's sword | Left-click | Use it (summon cooldown 50 s) |
| Jester's staff | Right-click | Choose Minions / Confetti volley / Deadly joke |
| Jester's staff | Left-click | Use it |
| Spell | Hold right-click 5 s, release | Fire a purple spell that blinds and ignites |
| Cage trap | Place and open | Try the three-attempt lock-picking challenge |
| Hearts | Right-click | Open heart settings |

Phone settings and fortune-wheel selections are stored in the local `config/` directory.
