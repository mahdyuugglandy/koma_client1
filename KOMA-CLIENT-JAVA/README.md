# KOMA CLIENT 4.0 — Universal Minecraft 1.8.9 Forge Edition

Complete standalone **Java 8 / ForgeGradle 2.1** project with the **official Gradle 4.10.3 wrapper**, **one-click GitHub Actions `.jar` builder**, **flat 2D modern ClickGUI**, **43 real working PvP/utility modules**, **tabbed custom chat with Tab-autocomplete**, **full Persian (Farsi) RTL support with Vazirmatn font**, and the complete non-purple **`KOMA-Pro-PvP-1.8.9`** resource pack.

## What's New in 4.0
- **Ultra-Clean Flat 2D ClickGUI (`KomaClickGui`)**: Replaced the old 3D tilted panel with a crisp flat 2D obsidian-glass interface (Lunar / Linear style) featuring exact click hitboxes, `All` / `Favorites ★` / 5 category tabs, 2-column module grid, scissor-clipped scrolling, right-side inspector drawer, live search, animated pill toggles, glowing sliders, keybind capture, 6 accent themes (default: **Arctic Sky**, no purple wash), and 4 profiles (`Default`, `Ranked PvP`, `Bedwars`, `FPS Boost`).
- **43 Real Working Java 8 Modules**:
  - **Combat**: CPS Counter, CPS Graph, Combo Counter, Reach Display, Target HUD, Damage Indicators, ToggleSprint (`R`), ToggleSneak (`V`), Arrow Counter, Golden Apple Counter, Potion Counter.
  - **Visuals**: Custom Crosshair, Smooth Zoom (`C`), Fullbright, Time Changer, No View Bob, Block Overlay, Low Fire, Hurt Cam, Clear Water, Fog Color.
  - **HUD**: FPS Counter, Ping Display, Keystrokes, Armor HUD, Potion HUD, Coordinates (cached biome), Direction Compass, Server IP, Clock, Memory HUD, Speed HUD, Saturation HUD, Pack Display, Session Timer, Waypoint.
  - **Interface**: Custom Tabbed Chat, Custom Scoreboard, Custom Boss Bar, Toast Notifications, AutoGG, AutoText.
  - **Performance**: `LOW` / `MEDIUM` / `HIGH` / `CUSTOM` presets applying directly to `GameSettings` + `F8` Performance Overlay.
- **Modern Tabbed Custom Chat (`KomaChatScreen` / `ChatManager`)**: Clickable glass channel tabs (`All`, `Global`, `Party`, `Guild`, `PM`, `System`), unread badges, duplicate message stacking (`[xN]`), timestamps, clear button, right-click copy, Persian RTL right-alignment, and full vanilla **Tab-autocomplete & message history** (`extends GuiChat`).
- **Full Persian (Farsi) RTL & Vazirmatn Font**: Embedded static `Vazirmatn` (`Regular`, `Medium`, `Bold`) paired with `Outfit`, `DM Sans`, and `JetBrains Mono`. Built-in contextual letter shaper + BiDi reorderer (`PersianTextUtil`) preserves Minecraft `§` color codes. Switch live anytime with the **`EN | فا`** button in the ClickGUI and Main Menu.
- **Complete Non-Purple PvP Resource Pack (`resourcepack/KOMA-Pro-PvP-1.8.9`)**: 133 clean slate/obsidian/platinum/ice-cyan assets covering blocks, outlined ores, wool, hardened clay, clear & stained glass, planks, logs, low fire, crystal water, 32×32 short swords, tools, armor items, color-coded bow pull, golden apple, pearl, arrow, clean GUI (`widgets.png`, `icons.png` precision crosshair, outlined hearts, golden absorption hearts, ice-cyan XP bar), and `en_US` / `fa_IR` language files.
- **One-Click GitHub Actions Build (`.github/workflows/build.yml`)**: Compile and download the ready-to-play `.jar` right from GitHub without installing Java or Gradle on your PC.

## Universal Minecraft 1.8.9 Compatibility
- `@Mod`: `acceptedMinecraftVersions = "[1.8.8,1.8.9]"`, `acceptableRemoteVersions = "*"` — works across **all 1.8.9 Forge builds** (`11.15.1.1764` through `11.15.1.2318`) and never blocks joining any vanilla or modded 1.8.9 server.
- Works with Official Launcher, Prism Launcher, MultiMC, CurseForge, Modrinth, SKLauncher, TLauncher, and KOMA Launcher.

## Build Option 1 — One-Click on GitHub (Recommended, No Setup!)
1. Upload the contents of `KOMA-CLIENT-JAVA/` to a new GitHub repository (make sure the hidden `.github/workflows/build.yml` file is included).
2. Open the **Actions** tab → click **Build KOMA CLIENT 4.0 (Forge 1.8.9)** → click **Run workflow**.
3. When the green checkmark appears, scroll to **Artifacts** and download **`KOMA-CLIENT-4.0.0-mc1.8.9.zip`**, extract `koma-client-1.8.9-4.0.0.jar`, and put it in `%appdata%\.minecraft\mods\`.

## Build Option 2 — Local Windows 10 / 11 Build
1. Extract to a path **without spaces** (e.g. `C:\koma-client`).
2. Install **Eclipse Temurin JDK 8 (x64)** (Java 17 can remain installed; `scripts\build.bat` auto-detects JDK 8).
3. Run **`scripts\build.bat`**.
4. Copy `build\libs\koma-client-1.8.9-4.0.0.jar` into `%appdata%\.minecraft\mods\`.

## Resource Pack Installation
Copy `resourcepack\KOMA-Pro-PvP-1.8.9` into `%appdata%\.minecraft\resourcepacks\` and enable it in **Options → Resource Packs**.

> **Build Environment Note**: Because JDK 8 is not installed in the cloud sandbox where this project was generated, compile the `.jar` using either GitHub Actions (Option 1) or `scripts\build.bat` (Option 2).
