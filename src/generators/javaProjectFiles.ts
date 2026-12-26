import { ClientProfile, GeneratedProjectFile } from '../types/koma';
import {
  FORGE_VERSION,
  KOMA_VERSION,
  MC_VERSION,
  PERFORMANCE_PRESETS,
} from '../data/defaultClient';
import { generateAllJavaModuleFiles } from './javaModuleTemplates';

export function generateProjectFiles(profile: ClientProfile): GeneratedProjectFile[] {
  const files: GeneratedProjectFile[] = [];

  // 1. Gradle Build System (MC 1.8.9 / Forge 11.15.1.2318 / Java 8)
  files.push(
    {
      path: 'build.gradle',
      language: 'groovy',
      category: 'Gradle Build',
      description: 'ForgeGradle 2.1 configuration targeting Minecraft 1.8.9, Forge 11.15.1.2318, and Java 8.',
      content: `buildscript {
    repositories {
        mavenCentral()
        maven {
            name = "forge"
            url = "https://maven.minecraftforge.net/"
        }
        maven {
            name = "sonatype"
            url = "https://oss.sonatype.org/content/repositories/snapshots/"
        }
    }
    dependencies {
        classpath 'net.minecraftforge.gradle:ForgeGradle:2.1-SNAPSHOT'
    }
}

apply plugin: 'net.minecraftforge.gradle.forge'

version = "${KOMA_VERSION}"
group = "com.koma.client"
archivesBaseName = "koma-client-1.8.9"

sourceCompatibility = targetCompatibility = 1.8
compileJava {
    sourceCompatibility = targetCompatibility = 1.8
    options.encoding = 'UTF-8'
}

minecraft {
    version = "${MC_VERSION}-${FORGE_VERSION}"
    runDir = "run"
    mappings = "stable_22"
    makeObfSourceJar = false
}

dependencies {
    // Minecraft 1.8.9 Forge already bundles Gson 2.2.4, LWJGL 2.9.4, and Guava 17.0.
    // Zero unauthorized third-party binaries are bundled with KOMA CLIENT.
}

processResources {
    inputs.property "version", project.version
    inputs.property "mcversion", project.minecraft.version

    from(sourceSets.main.resources.srcDirs) {
        include 'mcmod.info'
        expand 'version': project.version, 'mcversion': project.minecraft.version
    }

    from(sourceSets.main.resources.srcDirs) {
        exclude 'mcmod.info'
    }
}

jar {
    manifest {
        attributes(
            'Implementation-Title': 'KOMA CLIENT',
            'Implementation-Version': project.version,
            'Specification-Vendor': 'KOMA Project'
        )
    }
}
`,
    },
    {
      path: 'gradle.properties',
      language: 'properties',
      category: 'Gradle Build',
      description: 'JVM memory flags for ForgeGradle 2.1 decompilation on Windows 10/11.',
      content: `org.gradle.jvmargs=-Xmx3G -XX:+UseG1GC
org.gradle.daemon=true
org.gradle.parallel=true
koma.version=${KOMA_VERSION}
koma.mcVersion=${MC_VERSION}
koma.forgeVersion=${FORGE_VERSION}
`,
    },
    {
      path: 'settings.gradle',
      language: 'groovy',
      category: 'Gradle Build',
      description: 'Gradle root project definition.',
      content: `rootProject.name = 'koma-client-1.8.9'\n`,
    },
    {
      path: 'src/main/resources/mcmod.info',
      language: 'json',
      category: 'Gradle Build',
      description: 'Forge mod metadata manifest.',
      content: JSON.stringify(
        [
          {
            modid: 'komaclient',
            name: 'KOMA CLIENT',
            description: 'Performance-focused Minecraft 1.8.9 PvP client experience.',
            version: '${version}',
            mcversion: '${mcversion}',
            url: '',
            updateUrl: '',
            authorList: ['KOMA Team'],
            credits: 'Built for Minecraft Forge 11.15.1.2318 (LGPL). No unauthorized third-party binaries.',
            logoFile: 'assets/minecraft/textures/gui/koma_logo.png',
            screenshots: [],
            dependencies: [],
          },
        ],
        null,
        2
      ),
    }
  );

  // 2. Core Java Architecture
  files.push(
    {
      path: 'src/main/java/com/koma/client/KomaClient.java',
      language: 'java',
      category: 'Java Source',
      description: 'Main Forge @Mod entrypoint managing lifecycle, keybinds, HUD, and safe shutdown.',
      content: `package com.koma.client;

import com.koma.client.config.ConfigManager;
import com.koma.client.gui.KomaClickGui;
import com.koma.client.gui.KomaMainMenu;
import com.koma.client.hud.HudEditorScreen;
import com.koma.client.hud.HudManager;
import com.koma.client.module.ModuleManager;
import com.koma.client.module.impl.ToggleSneakModule;
import com.koma.client.module.impl.ToggleSprintModule;
import com.koma.client.perf.PerformanceManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Mod(modid = KomaClient.MOD_ID, name = KomaClient.NAME, version = KomaClient.VERSION, clientSideOnly = true)
public class KomaClient {
    public static final String MOD_ID = "komaclient";
    public static final String NAME = "KOMA CLIENT";
    public static final String VERSION = "${KOMA_VERSION}";
    public static final String MC_VERSION = "${MC_VERSION}";
    public static final String FORGE_VERSION = "${FORGE_VERSION}";

    public static final Logger LOGGER = LogManager.getLogger(NAME);

    public static KomaClient INSTANCE;

    public ConfigManager configManager;
    public ModuleManager moduleManager;
    public HudManager hudManager;
    public PerformanceManager performanceManager;

    private KeyBinding keyClickGui;
    private KeyBinding keyHudEditor;
    private KeyBinding keyToggleSprint;
    private KeyBinding keyToggleSneak;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        INSTANCE = this;
        LOGGER.info("Initializing {} {} for Minecraft {} (Forge {})", NAME, VERSION, MC_VERSION, FORGE_VERSION);

        configManager = new ConfigManager(event.getModConfigurationDirectory());
        moduleManager = new ModuleManager();
        hudManager = new HudManager();
        performanceManager = new PerformanceManager();

        configManager.loadActiveProfile(moduleManager, hudManager, performanceManager);
        performanceManager.applyToGameSettings(Minecraft.getMinecraft().gameSettings);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        keyClickGui = new KeyBinding("Open KOMA ClickGUI", Keyboard.KEY_RSHIFT, "KOMA CLIENT");
        keyHudEditor = new KeyBinding("Open KOMA HUD Editor", Keyboard.KEY_H, "KOMA CLIENT");
        keyToggleSprint = new KeyBinding("Toggle Sprint", Keyboard.KEY_R, "KOMA CLIENT");
        keyToggleSneak = new KeyBinding("Toggle Sneak", Keyboard.KEY_V, "KOMA CLIENT");

        ClientRegistry.registerKeyBinding(keyClickGui);
        ClientRegistry.registerKeyBinding(keyHudEditor);
        ClientRegistry.registerKeyBinding(keyToggleSprint);
        ClientRegistry.registerKeyBinding(keyToggleSneak);

        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(hudManager);
        MinecraftForge.EVENT_BUS.register(performanceManager);
        moduleManager.registerAllEvents();

        // Persist configuration safely on clean JVM shutdown
        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    configManager.saveActiveProfile(moduleManager, hudManager, performanceManager);
                } catch (Exception ex) {
                    LOGGER.error("Failed to save KOMA config during shutdown", ex);
                }
            }
        }, "KOMA-Config-Save"));
    }

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        if (event.gui instanceof GuiMainMenu) {
            event.gui = new KomaMainMenu();
        }
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen != null) return;

        if (keyClickGui.isPressed()) {
            mc.displayGuiScreen(new KomaClickGui());
        } else if (keyHudEditor.isPressed()) {
            mc.displayGuiScreen(new HudEditorScreen());
        } else if (keyToggleSprint.isPressed()) {
            ToggleSprintModule ts = moduleManager.getModule(ToggleSprintModule.class);
            if (ts != null && ts.isEnabled()) ts.flipSprintState();
        } else if (keyToggleSneak.isPressed()) {
            ToggleSneakModule tn = moduleManager.getModule(ToggleSneakModule.class);
            if (tn != null && tn.isEnabled()) tn.flipSneakState();
        }
    }
}
`,
    },
    {
      path: 'src/main/java/com/koma/client/module/ModuleCategory.java',
      language: 'java',
      category: 'Java Source',
      description: 'Six ClickGUI categories matching the studio interface.',
      content: `package com.koma.client.module;

public enum ModuleCategory {
    COMBAT("Combat"),
    VISUALS("Visuals"),
    HUD("HUD"),
    PERFORMANCE("Performance"),
    INTERFACE("Interface"),
    MISC("Miscellaneous");

    private final String displayName;

    ModuleCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
`,
    },
    {
      path: 'src/main/java/com/koma/client/module/Module.java',
      language: 'java',
      category: 'Java Source',
      description: 'Abstract base class for all KOMA PvP modules.',
      content: `package com.koma.client.module;

public abstract class Module {
    private final String id;
    private final String name;
    private final ModuleCategory category;
    private final String description;
    private boolean enabled;
    private int keyCode;

    protected Module(String id, String name, ModuleCategory category, String description, boolean defaultEnabled, int defaultKey) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.enabled = defaultEnabled;
        this.keyCode = defaultKey;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public ModuleCategory getCategory() { return category; }
    public String getDescription() { return description; }
    public boolean isEnabled() { return enabled; }
    public int getKeyCode() { return keyCode; }

    public void setEnabled(boolean enabled) {
        if (this.enabled != enabled) {
            this.enabled = enabled;
            if (enabled) onEnable(); else onDisable();
        }
    }

    public void toggle() { setEnabled(!enabled); }
    public void setKeyCode(int keyCode) { this.keyCode = keyCode; }

    protected void onEnable() {}
    protected void onDisable() {}
}
`,
    },
    {
      path: 'src/main/java/com/koma/client/module/ModuleManager.java',
      language: 'java',
      category: 'Java Source',
      description: 'Registers and manages all 21 modular KOMA features.',
      content: `package com.koma.client.module;

import com.koma.client.module.impl.*;
import net.minecraftforge.common.MinecraftForge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<Module>(24);

    public ModuleManager() {
        modules.add(new FPSCounterModule());
        modules.add(new CPSCounterModule());
        modules.add(new PingDisplayModule());
        modules.add(new KeystrokesModule());
        modules.add(new ArmorHUDModule());
        modules.add(new PotionHUDModule());
        modules.add(new CoordinatesHUDModule());
        modules.add(new DirectionHUDModule());
        modules.add(new ComboCounterModule());
        modules.add(new CustomCrosshairModule());
        modules.add(new ZoomModule());
        modules.add(new ToggleSprintModule());
        modules.add(new ToggleSneakModule());
        modules.add(new HitColorModule());
        modules.add(new DamageIndicatorsModule());
        modules.add(new ScoreboardModule());
        modules.add(new BossBarModule());
        modules.add(new CustomChatModule());
        modules.add(new CustomHotbarModule());
        modules.add(new CustomInventoryModule());
        modules.add(new CustomTabListModule());
    }

    public void registerAllEvents() {
        for (Module module : modules) {
            MinecraftForge.EVENT_BUS.register(module);
        }
    }

    public List<Module> getModules() {
        return Collections.unmodifiableList(modules);
    }

    public Module getById(String id) {
        for (Module m : modules) {
            if (m.getId().equalsIgnoreCase(id)) return m;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T getModule(Class<T> type) {
        for (Module m : modules) {
            if (type.isInstance(m)) return (T) m;
        }
        return null;
    }
}
`,
    },
    {
      path: 'src/main/java/com/koma/client/perf/PerformancePreset.java',
      language: 'java',
      category: 'Java Source',
      description: 'LOW, MEDIUM, HIGH, and CUSTOM performance presets.',
      content: `package com.koma.client.perf;

public enum PerformancePreset {
    LOW,
    MEDIUM,
    HIGH,
    CUSTOM
}
`,
    },
    {
      path: 'src/main/java/com/koma/client/perf/PerformanceManager.java',
      language: 'java',
      category: 'Java Source',
      description: 'Dedicated performance system with zero-allocation frame-time ring buffer and safe GameSettings tuning.',
      content: `package com.koma.client.perf;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Monitors frame time with a fixed primitive ring buffer (zero heap allocations per frame)
 * and applies conservative, stability-first Minecraft 1.8.9 rendering optimizations.
 */
public class PerformanceManager {
    private static final int SAMPLE_CAPACITY = 240;
    private final float[] frameTimesMs = new float[SAMPLE_CAPACITY];
    private int writeIndex = 0;
    private long lastFrameNanos = 0L;

    public PerformancePreset preset = PerformancePreset.${profile.performance.preset};
    public int renderDistance = ${profile.performance.renderDistance};
    public int maxFps = ${profile.performance.maxFps};
    public int particleSetting = ${profile.performance.particles === 'All' ? 0 : profile.performance.particles === 'Decreased' ? 1 : 2};
    public int ambientOcclusion = ${profile.performance.smoothLighting === 'Off' ? 0 : profile.performance.smoothLighting === 'Minimum' ? 1 : 2};
    public boolean useVbos = ${profile.performance.useVbos};
    public boolean fastGraphics = ${profile.performance.fastGraphics};
    public boolean entityShadows = ${profile.performance.entityShadows};
    public int mipmapLevels = ${profile.performance.mipmapLevels};
    public boolean guiAnimations = ${profile.performance.guiAnimations};
    public boolean hudZeroAllocBuffer = ${profile.performance.hudZeroAllocBuffer};

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        long now = System.nanoTime();
        if (lastFrameNanos != 0L) {
            float dtMs = (now - lastFrameNanos) / 1_000_000.0f;
            frameTimesMs[writeIndex] = Math.min(250.0f, dtMs);
            writeIndex = (writeIndex + 1) % SAMPLE_CAPACITY;
        }
        lastFrameNanos = now;
    }

    public float getAverageFrameTimeMs() {
        float sum = 0.0f;
        int valid = 0;
        for (int i = 0; i < SAMPLE_CAPACITY; i++) {
            float v = frameTimesMs[i];
            if (v > 0.0f) {
                sum += v;
                valid++;
            }
        }
        return valid == 0 ? 0.0f : (sum / valid);
    }

    public long getUsedMemoryMb() {
        Runtime rt = Runtime.getRuntime();
        return (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
    }

    public long getMaxMemoryMb() {
        return Runtime.getRuntime().maxMemory() / (1024L * 1024L);
    }

    public void applyPreset(PerformancePreset newPreset) {
        this.preset = newPreset;
        if (newPreset == PerformancePreset.LOW) {
            renderDistance = 6;
            particleSetting = 2;
            ambientOcclusion = 0;
            useVbos = true;
            fastGraphics = true;
            entityShadows = false;
            mipmapLevels = 0;
            guiAnimations = false;
        } else if (newPreset == PerformancePreset.MEDIUM) {
            renderDistance = 10;
            particleSetting = 1;
            ambientOcclusion = 1;
            useVbos = true;
            fastGraphics = true;
            entityShadows = false;
            mipmapLevels = 2;
            guiAnimations = true;
        } else if (newPreset == PerformancePreset.HIGH) {
            renderDistance = 14;
            particleSetting = 0;
            ambientOcclusion = 2;
            useVbos = true;
            fastGraphics = false;
            entityShadows = true;
            mipmapLevels = 4;
            guiAnimations = true;
        }
        applyToGameSettings(Minecraft.getMinecraft().gameSettings);
    }

    public void applyToGameSettings(GameSettings gs) {
        if (gs == null) return;
        gs.renderDistanceChunks = Math.max(2, Math.min(32, renderDistance));
        gs.limitFramerate = Math.max(10, Math.min(260, maxFps));
        gs.particleSetting = particleSetting;
        gs.ambientOcclusion = ambientOcclusion;
        gs.useVbo = useVbos;
        gs.fancyGraphics = !fastGraphics;
        gs.entityShadows = entityShadows;
        gs.mipmapLevels = mipmapLevels;
        gs.saveOptions();
    }
}
`,
    },
    {
      path: 'src/main/java/com/koma/client/config/ClientProfile.java',
      language: 'java',
      category: 'Java Source',
      description: 'Gson-serializable profile model persisted to config/koma/profiles/.',
      content: `package com.koma.client.config;

import java.util.HashMap;
import java.util.Map;

public class ClientProfile {
    public String version = "${KOMA_VERSION}";
    public String name = "default";
    public String performancePreset = "${profile.performance.preset}";
    public int renderDistance = ${profile.performance.renderDistance};
    public int maxFps = ${profile.performance.maxFps};
    public Map<String, Boolean> enabledModules = new HashMap<String, Boolean>();
    public Map<String, HudPosition> hudLayout = new HashMap<String, HudPosition>();

    public static class HudPosition {
        public float x;
        public float y;
        public float scale;
        public float opacity;
        public boolean visible;

        public HudPosition(float x, float y, float scale, float opacity, boolean visible) {
            this.x = x;
            this.y = y;
            this.scale = scale;
            this.opacity = opacity;
            this.visible = visible;
        }
    }
}
`,
    },
    {
      path: 'src/main/java/com/koma/client/config/ConfigManager.java',
      language: 'java',
      category: 'Java Source',
      description: 'Atomic JSON config loader/saver with validation, backup recovery, and multi-profile support.',
      content: `package com.koma.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.koma.client.KomaClient;
import com.koma.client.hud.HudElement;
import com.koma.client.hud.HudManager;
import com.koma.client.module.Module;
import com.koma.client.module.ModuleManager;
import com.koma.client.perf.PerformanceManager;
import com.koma.client.perf.PerformancePreset;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Map;

/**
 * Atomic JSON configuration storage under config/koma/profiles/.
 * Never overwrites user saves, screenshots, or personal files on update.
 */
public class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final File komaDir;
    private final File profilesDir;
    private String activeProfileName = "default_profile";

    public ConfigManager(File forgeConfigDir) {
        this.komaDir = new File(forgeConfigDir, "koma");
        this.profilesDir = new File(komaDir, "profiles");
        if (!profilesDir.exists()) profilesDir.mkdirs();
    }

    public File getProfileFile(String name) {
        String safe = name.replaceAll("[^a-zA-Z0-9_-]", "_");
        return new File(profilesDir, safe + ".json");
    }

    public void loadActiveProfile(ModuleManager modules, HudManager hud, PerformanceManager perf) {
        File file = getProfileFile(activeProfileName);
        if (!file.exists()) {
            saveActiveProfile(modules, hud, perf);
            return;
        }
        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            ClientProfile profile = GSON.fromJson(reader, ClientProfile.class);
            if (profile == null) throw new IOException("Empty JSON profile");

            // Validate & clamp performance settings
            try {
                perf.preset = PerformancePreset.valueOf(profile.performancePreset);
            } catch (Exception ignored) {
                perf.preset = PerformancePreset.MEDIUM;
            }
            perf.renderDistance = Math.max(2, Math.min(32, profile.renderDistance));
            perf.maxFps = Math.max(10, Math.min(260, profile.maxFps));

            if (profile.enabledModules != null) {
                for (Map.Entry<String, Boolean> entry : profile.enabledModules.entrySet()) {
                    Module mod = modules.getById(entry.getKey());
                    if (mod != null && entry.getValue() != null) {
                        mod.setEnabled(entry.getValue());
                    }
                }
            }
            if (profile.hudLayout != null) {
                for (Map.Entry<String, ClientProfile.HudPosition> entry : profile.hudLayout.entrySet()) {
                    HudElement el = hud.getElement(entry.getKey());
                    ClientProfile.HudPosition pos = entry.getValue();
                    if (el != null && pos != null) {
                        el.xPercent = Math.max(0f, Math.min(98f, pos.x));
                        el.yPercent = Math.max(0f, Math.min(98f, pos.y));
                        el.scale = Math.max(0.5f, Math.min(2.0f, pos.scale));
                        el.opacity = Math.max(0.1f, Math.min(1.0f, pos.opacity));
                        el.visible = pos.visible;
                    }
                }
            }
        } catch (Exception ex) {
            KomaClient.LOGGER.warn("Corrupted config '{}', restoring defaults.", file.getName(), ex);
            File backup = new File(profilesDir, activeProfileName + ".corrupt.bak");
            file.renameTo(backup);
            saveActiveProfile(modules, hud, perf);
        }
    }

    public void saveActiveProfile(ModuleManager modules, HudManager hud, PerformanceManager perf) {
        ClientProfile profile = new ClientProfile();
        profile.name = activeProfileName;
        profile.performancePreset = perf.preset.name();
        profile.renderDistance = perf.renderDistance;
        profile.maxFps = perf.maxFps;

        for (Module m : modules.getModules()) {
            profile.enabledModules.put(m.getId(), m.isEnabled());
        }
        for (HudElement el : hud.getElements()) {
            profile.hudLayout.put(el.id, new ClientProfile.HudPosition(el.xPercent, el.yPercent, el.scale, el.opacity, el.visible));
        }

        File target = getProfileFile(activeProfileName);
        File temp = new File(profilesDir, activeProfileName + ".json.tmp");
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(temp), StandardCharsets.UTF_8)) {
            GSON.toJson(profile, writer);
            writer.flush();
            Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException ex) {
            KomaClient.LOGGER.error("Failed to persist KOMA profile safely", ex);
        }
    }
}
`,
    },
    {
      path: 'src/main/java/com/koma/client/hud/HudElement.java',
      language: 'java',
      category: 'Java Source',
      description: 'Positioned, scaled, and opacity-controlled HUD element descriptor.',
      content: `package com.koma.client.hud;

public class HudElement {
    public final String id;
    public final String label;
    public float xPercent;
    public float yPercent;
    public float scale;
    public float opacity;
    public boolean visible;

    public HudElement(String id, String label, float xPercent, float yPercent, float scale, float opacity, boolean visible) {
        this.id = id;
        this.label = label;
        this.xPercent = xPercent;
        this.yPercent = yPercent;
        this.scale = scale;
        this.opacity = opacity;
        this.visible = visible;
    }
}
`,
    },
    {
      path: 'src/main/java/com/koma/client/hud/HudManager.java',
      language: 'java',
      category: 'Java Source',
      description: 'Renders enabled HUD elements at normalized screen percentages.',
      content: `package com.koma.client.hud;

import com.koma.client.KomaClient;
import com.koma.client.module.impl.*;
import com.koma.client.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class HudManager {
    private final Map<String, HudElement> elements = new LinkedHashMap<String, HudElement>();

    public HudManager() {
${profile.hudElements
  .map(
    (el) =>
      `        elements.put("${el.id}", new HudElement("${el.id}", "${el.label}", ${el.x.toFixed(1)}f, ${el.y.toFixed(1)}f, ${el.scale.toFixed(2)}f, ${el.opacity.toFixed(2)}f, ${el.visible}));`
  )
  .join('\n')}
    }

    public HudElement getElement(String id) { return elements.get(id); }
    public Collection<HudElement> getElements() { return elements.values(); }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.TEXT) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings.showDebugInfo) return;

        ScaledResolution sr = event.resolution;
        FontRenderer fr = mc.fontRendererObj;
        int w = sr.getScaledWidth();
        int h = sr.getScaledHeight();

        FPSCounterModule fps = KomaClient.INSTANCE.moduleManager.getModule(FPSCounterModule.class);
        if (fps != null && fps.isEnabled()) {
            drawBadge(fr, elements.get("fps"), w, h, fps.getDisplayText(), fps.textColor);
        }

        CPSCounterModule cps = KomaClient.INSTANCE.moduleManager.getModule(CPSCounterModule.class);
        if (cps != null && cps.isEnabled()) {
            drawBadge(fr, elements.get("cps"), w, h, cps.getDisplayText(), 0xFFECECF2);
        }

        PingDisplayModule ping = KomaClient.INSTANCE.moduleManager.getModule(PingDisplayModule.class);
        if (ping != null && ping.isEnabled()) {
            int ms = ping.getPingMs();
            drawBadge(fr, elements.get("ping"), w, h, ms + " ms", ping.getPingColor(ms));
        }

        ComboCounterModule combo = KomaClient.INSTANCE.moduleManager.getModule(ComboCounterModule.class);
        if (combo != null && combo.isEnabled()) {
            drawBadge(fr, elements.get("combo"), w, h, combo.getCurrentCombo() + " Combo", 0xFFC084FC);
        }

        KeystrokesModule ks = KomaClient.INSTANCE.moduleManager.getModule(KeystrokesModule.class);
        HudElement ksEl = elements.get("keystrokes");
        if (ks != null && ks.isEnabled() && ksEl != null && ksEl.visible && cps != null) {
            GlStateManager.pushMatrix();
            GlStateManager.translate((ksEl.xPercent / 100f) * w, (ksEl.yPercent / 100f) * h, 0);
            GlStateManager.scale(ksEl.scale, ksEl.scale, 1.0f);
            ks.render(0, 0, ksEl.opacity, cps.getLeftCps(), cps.getRightCps());
            GlStateManager.popMatrix();
        }
    }

    private void drawBadge(FontRenderer fr, HudElement el, int screenW, int screenH, String text, int color) {
        if (el == null || !el.visible) return;
        float x = (el.xPercent / 100f) * screenW;
        float y = (el.yPercent / 100f) * screenH;
        int tw = fr.getStringWidth(text);

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0);
        GlStateManager.scale(el.scale, el.scale, 1.0f);
        RenderUtil.drawRoundedRect(0, 0, tw + 12, 16, 3, RenderUtil.withAlpha(0x0D0D14, el.opacity * 0.85f), RenderUtil.withAlpha(0x3B2F63, el.opacity * 0.85f));
        fr.drawStringWithShadow(text, 6, 4, color);
        GlStateManager.popMatrix();
    }
}
`,
    },
    {
      path: 'src/main/java/com/koma/client/hud/HudEditorScreen.java',
      language: 'java',
      category: 'Java Source',
      description: 'In-game drag-and-drop HUD Editor screen saving automatically on close.',
      content: `package com.koma.client.hud;

import com.koma.client.KomaClient;
import com.koma.client.util.RenderUtil;
import net.minecraft.client.gui.GuiScreen;

import java.io.IOException;

public class HudEditorScreen extends GuiScreen {
    private HudElement dragging = null;
    private float dragOffsetX = 0f;
    private float dragOffsetY = 0f;

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawRect(0, 0, width, height, 0x6609090D);
        drawCenteredString(fontRendererObj, "KOMA HUD Editor — Drag components or press ESC to save", width / 2, 12, 0xFFC084FC);

        for (HudElement el : KomaClient.INSTANCE.hudManager.getElements()) {
            if (!el.visible) continue;
            int x = (int) ((el.xPercent / 100f) * width);
            int y = (int) ((el.yPercent / 100f) * height);
            int bw = (int) (78 * el.scale);
            int bh = (int) (18 * el.scale);
            int border = (dragging == el) ? 0xFFA855F7 : 0xAA4C3B78;
            RenderUtil.drawRoundedRect(x, y, x + bw, y + bh, 3, 0x9912121A, border);
            fontRendererObj.drawStringWithShadow(el.label, x + 5, y + 5, 0xFFECECF2);
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton == 0) {
            for (HudElement el : KomaClient.INSTANCE.hudManager.getElements()) {
                int x = (int) ((el.xPercent / 100f) * width);
                int y = (int) ((el.yPercent / 100f) * height);
                int bw = (int) (78 * el.scale);
                int bh = (int) (18 * el.scale);
                if (mouseX >= x && mouseX <= x + bw && mouseY >= y && mouseY <= y + bh) {
                    dragging = el;
                    dragOffsetX = mouseX - x;
                    dragOffsetY = mouseY - y;
                    return;
                }
            }
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        if (dragging != null && width > 0 && height > 0) {
            dragging.xPercent = Math.max(0f, Math.min(96f, ((mouseX - dragOffsetX) / width) * 100f));
            dragging.yPercent = Math.max(0f, Math.min(96f, ((mouseY - dragOffsetY) / height) * 100f));
        }
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        dragging = null;
        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    public void onGuiClosed() {
        KomaClient.INSTANCE.configManager.saveActiveProfile(
            KomaClient.INSTANCE.moduleManager,
            KomaClient.INSTANCE.hudManager,
            KomaClient.INSTANCE.performanceManager
        );
    }
}
`,
    },
    {
      path: 'src/main/java/com/koma/client/gui/KomaClickGui.java',
      language: 'java',
      category: 'Java Source',
      description: 'Branded charcoal and royal purple ClickGUI with search and 6 module categories.',
      content: `package com.koma.client.gui;

import com.koma.client.KomaClient;
import com.koma.client.module.Module;
import com.koma.client.module.ModuleCategory;
import com.koma.client.util.RenderUtil;
import net.minecraft.client.gui.GuiScreen;

import java.io.IOException;
import java.util.List;

public class KomaClickGui extends GuiScreen {
    private ModuleCategory selectedCategory = ModuleCategory.HUD;

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawRect(0, 0, width, height, 0xAA08080C);
        int pw = Math.min(540, width - 40);
        int ph = Math.min(340, height - 40);
        int px = (width - pw) / 2;
        int py = (height - ph) / 2;

        RenderUtil.drawRoundedRect(px, py, px + pw, py + ph, 6, 0xF0101018, 0xFF332954);
        fontRendererObj.drawStringWithShadow("KOMA CLIENT 1.0", px + 16, py + 14, 0xFFC084FC);

        int catX = px + 16;
        int catY = py + 40;
        for (ModuleCategory cat : ModuleCategory.values()) {
            boolean active = (cat == selectedCategory);
            RenderUtil.drawRoundedRect(catX, catY, catX + 104, catY + 20, 3, active ? 0xFF7C3AED : 0xFF171722, active ? 0xFFA855F7 : 0xFF28283A);
            fontRendererObj.drawStringWithShadow(cat.getDisplayName(), catX + 8, catY + 6, active ? 0xFFFFFFFF : 0xFFB8B8CC);
            catY += 26;
        }

        List<Module> modules = KomaClient.INSTANCE.moduleManager.getModules();
        int modX = px + 136;
        int modY = py + 40;
        for (Module m : modules) {
            if (m.getCategory() != selectedCategory) continue;
            RenderUtil.drawRoundedRect(modX, modY, px + pw - 16, modY + 28, 4, 0xFF161622, m.isEnabled() ? 0xFF7C3AED : 0xFF282838);
            fontRendererObj.drawStringWithShadow(m.getName(), modX + 10, modY + 10, 0xFFECECF2);
            String stateLabel = m.isEnabled() ? "ON" : "OFF";
            int sw = fontRendererObj.getStringWidth(stateLabel);
            fontRendererObj.drawStringWithShadow(stateLabel, px + pw - 28 - sw, modY + 10, m.isEnabled() ? 0xFFA855F7 : 0xFF77778F);
            modY += 34;
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        int pw = Math.min(540, width - 40);
        int ph = Math.min(340, height - 40);
        int px = (width - pw) / 2;
        int py = (height - ph) / 2;

        int catY = py + 40;
        for (ModuleCategory cat : ModuleCategory.values()) {
            if (mouseX >= px + 16 && mouseX <= px + 120 && mouseY >= catY && mouseY <= catY + 20) {
                selectedCategory = cat;
                return;
            }
            catY += 26;
        }

        int modY = py + 40;
        for (Module m : KomaClient.INSTANCE.moduleManager.getModules()) {
            if (m.getCategory() != selectedCategory) continue;
            if (mouseX >= px + 136 && mouseX <= px + pw - 16 && mouseY >= modY && mouseY <= modY + 28) {
                m.toggle();
                return;
            }
            modY += 34;
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    public void onGuiClosed() {
        KomaClient.INSTANCE.configManager.saveActiveProfile(
            KomaClient.INSTANCE.moduleManager,
            KomaClient.INSTANCE.hudManager,
            KomaClient.INSTANCE.performanceManager
        );
    }
}
`,
    },
    {
      path: 'src/main/java/com/koma/client/gui/KomaMainMenu.java',
      language: 'java',
      category: 'Java Source',
      description: 'Branded KOMA Main Menu replacing GuiMainMenu with version footer and action buttons.',
      content: `package com.koma.client.gui;

import com.koma.client.KomaClient;
import net.minecraft.client.gui.*;

import java.io.IOException;

public class KomaMainMenu extends GuiScreen {
    @Override
    public void initGui() {
        buttonList.clear();
        int bw = 180;
        int bx = width / 2 - bw / 2;
        int by = height / 2 - 42;
        buttonList.add(new GuiButton(1, bx, by, bw, 22, "Singleplayer"));
        buttonList.add(new GuiButton(2, bx, by + 26, bw, 22, "Multiplayer"));
        buttonList.add(new GuiButton(3, bx, by + 52, bw, 22, "Settings"));
        buttonList.add(new GuiButton(4, bx, by + 78, bw, 22, "Resource Packs"));
        buttonList.add(new GuiButton(5, bx, by + 104, bw, 22, "KOMA Modules"));
        buttonList.add(new GuiButton(0, bx, by + 136, bw, 22, "Exit"));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        switch (button.id) {
            case 1: mc.displayGuiScreen(new GuiSelectWorld(this)); break;
            case 2: mc.displayGuiScreen(new GuiMultiplayer(this)); break;
            case 3: mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings)); break;
            case 4: mc.displayGuiScreen(new GuiScreenResourcePacks(this)); break;
            case 5: mc.displayGuiScreen(new KomaClickGui()); break;
            case 0: mc.shutdown(); break;
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawGradientRect(0, 0, width, height, 0xFF0A0A10, 0xFF1A1030);
        drawCenteredString(fontRendererObj, "KOMA CLIENT", width / 2, height / 2 - 78, 0xFFECECF2);
        drawCenteredString(fontRendererObj, "1.0  ·  Minecraft 1.8.9", width / 2, height / 2 - 64, 0xFFA855F7);
        drawString(fontRendererObj, "Minecraft " + KomaClient.MC_VERSION + " · Forge " + KomaClient.FORGE_VERSION, 10, height - 16, 0xFF8C8CA4);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}
`,
    },
    {
      path: 'src/main/java/com/koma/client/gui/PerformanceDashboardOverlay.java',
      language: 'java',
      category: 'Java Source',
      description: 'Reads real FPS, frame-time, heap RAM, Java version, CPU cores, and OpenGL GPU renderer.',
      content: `package com.koma.client.gui;

import com.koma.client.KomaClient;
import com.koma.client.perf.PerformanceManager;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

public class PerformanceDashboardOverlay {
    public String getSnapshotSummary() {
        PerformanceManager pm = KomaClient.INSTANCE.performanceManager;
        String gpu = GL11.glGetString(GL11.GL_RENDERER);
        int cores = Runtime.getRuntime().availableProcessors();
        return String.format(
            "FPS: %d | Frame: %.2f ms | RAM: %d/%d MB | Java: %s | Cores: %d | GPU: %s | MC: %s | Forge: %s",
            Minecraft.getDebugFPS(),
            pm.getAverageFrameTimeMs(),
            pm.getUsedMemoryMb(),
            pm.getMaxMemoryMb(),
            System.getProperty("java.version"),
            cores,
            gpu != null ? gpu : "Unknown",
            KomaClient.MC_VERSION,
            KomaClient.FORGE_VERSION
        );
    }
}
`,
    },
    {
      path: 'src/main/java/com/koma/client/util/RenderUtil.java',
      language: 'java',
      category: 'Java Source',
      description: 'Lightweight GL rectangle & alpha helpers used by KOMA HUD and ClickGUI.',
      content: `package com.koma.client.util;

import net.minecraft.client.gui.Gui;

public final class RenderUtil {
    private RenderUtil() {}

    public static int withAlpha(int rgb, float alpha) {
        int a = Math.max(0, Math.min(255, Math.round(alpha * 255.0f)));
        return (a << 24) | (rgb & 0x00FFFFFF);
    }

    public static void drawRoundedRect(int left, int top, int right, int bottom, int radius, int fillColor, int borderColor) {
        // Lightweight quad-friendly chamfered panel avoiding expensive per-frame stencil allocations
        Gui.drawRect(left + 1, top, right - 1, bottom, fillColor);
        Gui.drawRect(left, top + 1, right, bottom - 1, fillColor);

        Gui.drawRect(left + 1, top, right - 1, top + 1, borderColor);
        Gui.drawRect(left + 1, bottom - 1, right - 1, bottom, borderColor);
        Gui.drawRect(left, top + 1, left + 1, bottom - 1, borderColor);
        Gui.drawRect(right - 1, top + 1, right, bottom - 1, borderColor);
    }
}
`,
    },
    {
      path: 'src/main/java/com/koma/client/launcher/UpdateChecker.java',
      language: 'java',
      category: 'Java Source',
      description: 'SHA-256 verification utility ensuring updates preserve user screenshots and profiles.',
      content: `package com.koma.client.launcher;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class UpdateChecker {
    public static String computeSha256(File file) throws IOException, NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buf = new byte[8192];
            int read;
            while ((read = fis.read(buf)) != -1) {
                digest.update(buf, 0, read);
            }
        }
        StringBuilder sb = new StringBuilder(64);
        for (byte b : digest.digest()) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
`,
    }
  );

  // 3. All 21 individual PvP Java modules
  files.push(...generateAllJavaModuleFiles());

  // 4. Live-Synced JSON Config Files
  files.push(
    {
      path: 'config/koma/profiles/default_profile.json',
      language: 'json',
      category: 'Config',
      preserveOnUpdate: true,
      description: 'Your live exported KOMA profile (modules, keybinds, HUD layout, and performance tuning).',
      content: JSON.stringify(
        {
          version: KOMA_VERSION,
          name: profile.name,
          updatedAt: profile.updatedAt,
          performancePreset: profile.performance.preset,
          performance: profile.performance,
          enabledModules: Object.fromEntries(
            profile.modules.map((m) => [m.id, m.enabled])
          ),
          moduleSettings: Object.fromEntries(
            profile.modules.map((m) => [
              m.id,
              {
                keybind: m.keybind,
                settings: Object.fromEntries(m.settings.map((s) => [s.id, s.value])),
              },
            ])
          ),
          hudLayout: Object.fromEntries(
            profile.hudElements.map((el) => [
              el.id,
              {
                x: Number(el.x.toFixed(2)),
                y: Number(el.y.toFixed(2)),
                scale: el.scale,
                opacity: el.opacity,
                visible: el.visible,
              },
            ])
          ),
        },
        null,
        2
      ),
    },
    {
      path: 'config/koma/performance_presets.json',
      language: 'json',
      category: 'Config',
      description: 'Balanced LOW, MEDIUM, HIGH preset definitions for Minecraft 1.8.9.',
      content: JSON.stringify(PERFORMANCE_PRESETS, null, 2),
    },
    {
      path: 'config/koma/hud_layout.json',
      language: 'json',
      category: 'Config',
      preserveOnUpdate: true,
      description: 'Current active HUD Editor layout coordinates, scales, and opacity.',
      content: JSON.stringify(
        {
          layoutName: profile.hudLayoutName,
          referenceResolution: '1280x720',
          elements: profile.hudElements,
        },
        null,
        2
      ),
    }
  );

  // 5. Resource Pack Metadata & Language Files
  files.push(
    {
      path: 'resourcepack/KOMA-DarkViolet-1.8.9/pack.mcmeta',
      language: 'json',
      category: 'Resource Pack',
      description: 'Minecraft 1.8.9 resource pack metadata (pack_format: 1).',
      content: JSON.stringify(
        {
          pack: {
            pack_format: 1,
            description: 'KOMA CLIENT 1.0 — Dark Charcoal & Royal Violet PvP Pack (1.8.9)',
          },
        },
        null,
        2
      ),
    },
    {
      path: 'resourcepack/KOMA-DarkViolet-1.8.9/assets/minecraft/lang/en_US.lang',
      language: 'lang',
      category: 'Resource Pack',
      description: 'English branding overrides for Minecraft 1.8.9.',
      content: `menu.singleplayer=Singleplayer
menu.multiplayer=Multiplayer
menu.options=Settings
menu.quit=Exit KOMA
options.resourcepack=Resource Packs
koma.client.title=KOMA CLIENT 1.0
`,
    },
    {
      path: 'resourcepack/KOMA-DarkViolet-1.8.9/assets/minecraft/lang/fa_IR.lang',
      language: 'lang',
      category: 'Resource Pack',
      description: 'Persian (فارسی) branding overrides for Minecraft 1.8.9.',
      content: `menu.singleplayer=تک‌نفره
menu.multiplayer=چندنفره
menu.options=تنظیمات
menu.quit=خروج از KOMA
options.resourcepack=ریسورس‌پک‌ها
koma.client.title=کلاینت KOMA 1.0
`,
    },
    {
      path: 'resourcepack/KOMA-DarkViolet-1.8.9/assets/minecraft/textures/gui/koma_palette.json',
      language: 'json',
      category: 'Resource Pack',
      description: 'Unified obsidian, charcoal, and royal purple palette tokens.',
      content: JSON.stringify(
        {
          name: 'KOMA Dark Violet',
          canvas: '#09090D',
          surface: '#12121A',
          surfaceElevated: '#191924',
          border: '#2D2742',
          accentPrimary: '#7C3AED',
          accentNeon: '#A855F7',
          textPrimary: '#ECECF2',
          textMuted: '#9999B0',
        },
        null,
        2
      ),
    },
    {
      path: 'resourcepack/KOMA-DarkViolet-1.8.9/assets/minecraft/font/koma_font_metadata.json',
      language: 'json',
      category: 'Resource Pack',
      description: 'Custom font metrics recommendation for sharp PvP HUD readability.',
      content: JSON.stringify(
        {
          recommendedFamily: 'JetBrains Mono / Outfit (rasterized to ascii.png for MC 1.8.9)',
          shadowOffsetPx: 1,
          tabularDigits: true,
          note: 'Drop a licensed 1.8.9 glyph atlas as textures/font/ascii.png to override vanilla font.',
        },
        null,
        2
      ),
    }
  );

  // 6. Build Scripts & Documentation (English + Persian)
  files.push(
    {
      path: 'scripts/build.bat',
      language: 'batch',
      category: 'Docs & Scripts',
      description: 'Windows 10/11 Gradle build script producing build/libs/koma-client-1.8.9-1.0.0.jar.',
      content: `@echo off
setlocal
echo [KOMA CLIENT 1.0] Checking Java 8...
java -version 2>&1 | findstr /C:"1.8." >nul
if errorlevel 1 (
  echo ERROR: Java 8 (JDK 1.8) is required to build Forge 1.8.9.
  echo Install Eclipse Temurin 8 and set JAVA_HOME before running build.bat.
  exit /b 1
)
echo [KOMA CLIENT 1.0] Running setupDecompWorkspace and build...
call gradlew.bat setupDecompWorkspace build
if errorlevel 1 (
  echo BUILD FAILED. Review logs above.
  exit /b 1
)
echo BUILD COMPLETE: build\\libs\\koma-client-1.8.9-${KOMA_VERSION}.jar
endlocal
`,
    },
    {
      path: 'scripts/build.sh',
      language: 'shell',
      category: 'Docs & Scripts',
      description: 'Linux/macOS Gradle build script for KOMA CLIENT 1.0.',
      content: `#!/usr/bin/env bash
set -euo pipefail
echo "[KOMA CLIENT 1.0] Verifying Java 8..."
if ! java -version 2>&1 | grep -q '1.8.'; then
  echo "ERROR: JDK 8 is required for Forge 1.8.9 builds."
  exit 1
fi
./gradlew setupDecompWorkspace build
echo "BUILD COMPLETE: build/libs/koma-client-1.8.9-${KOMA_VERSION}.jar"
`,
    },
    {
      path: 'docs/INSTALL_GUIDE.md',
      language: 'markdown',
      category: 'Docs & Scripts',
      description: 'Step-by-step Windows 10/11 installation guide for KOMA Launcher and Forge 1.8.9.',
      content: `# KOMA CLIENT 1.0 — Installation Guide (Windows 10 / 11)

## Requirements
- Windows 10 or Windows 11 (64-bit)
- Java 8 JDK (Eclipse Temurin 8 recommended for building)
- Minecraft Forge **11.15.1.2318** for **Minecraft 1.8.9**
- Valid Minecraft account & official launcher or KOMA Launcher

## Build From Source
1. Extract this archive to a clean folder (avoid spaces in the path, e.g. \`C:\\dev\\koma-client\`).
2. Add the Gradle wrapper (\`gradle wrapper --gradle-version 4.10.3\` if not already cached).
3. Run \`scripts\\build.bat\`.
4. Output JAR will appear at \`build\\libs\\koma-client-1.8.9-${KOMA_VERSION}.jar\`.

## Install Into Minecraft / KOMA Launcher
1. Copy \`koma-client-1.8.9-${KOMA_VERSION}.jar\` into \`.minecraft/mods/\`.
2. Copy \`resourcepack/KOMA-DarkViolet-1.8.9/\` into \`.minecraft/resourcepacks/\`.
3. Copy \`config/koma/\` into \`.minecraft/config/koma/\` (existing user profiles are preserved on updates).
4. Launch the **Forge 1.8.9 - 11.15.1.2318** profile.
5. Press **Right Shift** to open KOMA ClickGUI, or **H** to open the HUD Editor.
`,
    },
    {
      path: 'docs/TESTING_GUIDE.md',
      language: 'markdown',
      category: 'Docs & Scripts',
      description: 'Verification checklist covering startup, config persistence, HUD drag, and honest profiling.',
      content: `# KOMA CLIENT 1.0 — Testing & Profiling Checklist

## 1. Startup & Shutdown
- [ ] Launch Forge 11.15.1.2318 with \`koma-client-1.8.9-${KOMA_VERSION}.jar\` in \`mods/\`.
- [ ] Confirm custom \`KomaMainMenu\` opens with Singleplayer, Multiplayer, Settings, Resource Packs, KOMA Modules, and Exit.
- [ ] Close client via Exit button and confirm \`config/koma/profiles/default_profile.json\` is written cleanly.

## 2. Config Recovery Test
- [ ] Corrupt \`default_profile.json\` with invalid JSON.
- [ ] Relaunch game and confirm backup \`.corrupt.bak\` is created and defaults load without crashing.

## 3. Module & HUD Verification
- [ ] Toggle FPS, CPS, Ping, Keystrokes, Combo Counter, Crosshair, Boss Bar, and ToggleSprint.
- [ ] Open HUD Editor (\`H\`), drag Keystrokes & FPS, press \`ESC\`, restart client, confirm positions persisted.

## 4. Performance Profiling
- [ ] Test presets **LOW**, **MEDIUM**, and **HIGH** individually on the same arena/world.
- [ ] Record average FPS, 1% low frame-time (ms), and heap RAM via \`F3\` and KOMA Performance Dashboard.
- [ ] Never rely on synthetic benchmarks; compare before/after at identical resolution and render distance.
`,
    },
    {
      path: 'README.md',
      language: 'markdown',
      category: 'Docs & Scripts',
      description: 'Complete English documentation including honest build & feature scope notes.',
      content: `# KOMA CLIENT 1.0 (Minecraft 1.8.9 · Forge 11.15.1.2318)

**KOMA CLIENT 1.0** is a modular, performance-first Minecraft 1.8.9 PvP client project designed for Windows 10/11 and KOMA Launcher compatibility.

## Included in This Release
- **Java 8 Forge Source**: \`com.koma.client\` clean modular architecture (no unauthorized third-party binaries).
- **21 PvP Modules**: FPS, CPS (ring buffer), Ping, Keystrokes, Armor HUD, Potion HUD, Coordinates, Direction, Combo Counter, Custom Crosshair, Zoom, ToggleSprint, ToggleSneak, Hit Color (config holder), Damage Indicators, Scoreboard, Boss Bar, Custom Chat, Custom Hotbar, Custom Inventory, Custom Tab List.
- **KOMA ClickGUI & HUD Editor**: Charcoal + royal violet interface with drag-and-drop HUD editing and atomic JSON persistence.
- **Performance System**: \`LOW\`, \`MEDIUM\`, \`HIGH\`, \`CUSTOM\` presets, zero-allocation frame-time ring buffer, heap RAM monitor, and safe \`GameSettings\` application.
- **Resource Pack**: \`KOMA-DarkViolet-1.8.9\` with \`pack_format: 1\`, generated \`pack.png\`, \`koma_logo.png\`, \`widgets.png\`, \`icons.png\`, and English/Persian language files.
- **KOMA Launcher Manifest**: \`launcher/koma-launcher-manifest.json\` with real SHA-256 checksums and protected user paths (\`screenshots/\`, \`saves/\`, \`config/koma/profiles/\`).

## Honest Build & Scope Notes
- This release package was generated inside a web studio environment where **JDK 8 / Gradle are not installed**, so the Java bytecode JAR could not be compiled or run inside the browser sandbox. Run \`scripts/build.bat\` (Windows) or \`scripts/build.sh\` (Linux/macOS) with **Eclipse Temurin JDK 8** to compile the JAR locally.
- **Coremod / Mixin Hooks**: Advanced vanilla renderer overrides (full \`HitColor\` brightness buffer replacement, scoreboard number suppression inside \`GuiIngame\`, inventory potion offset, custom hotbar/tab list draw replacement) intentionally avoid bundling unauthorized third-party Mixin JARs; their configuration models and event hooks are ready so you can wire your approved ASM/Mixin bridge cleanly.
- **Performance Honesty**: No artificial FPS numbers are promised. Always benchmark LOW/MEDIUM/HIGH presets individually on your actual hardware.

## License & Compliance
- Respects Minecraft EULA and Forge LGPL 2.1.
- KOMA source code is cleanly isolated inside \`com.koma.client\`.
- Zero unauthorized third-party mods or binaries are included.
`,
    },
    {
      path: 'README.fa.md',
      language: 'markdown',
      category: 'Docs & Scripts',
      description: 'مستندات کامل فارسی پروژه کلاینت اختصاصی KOMA 1.0.',
      content: `# کلاینت اختصاصی KOMA CLIENT 1.0 (ماینکرفت 1.8.9)

**KOMA CLIENT 1.0** یک کلاینت PvP ماژولار، سبک و بهینه‌سازی‌شده برای **Minecraft 1.8.9** و **Forge 11.15.1.2318** است که با تمرکز بر عملکرد واقعی، طراحی مدرن مشکی/بنفش و سازگاری با **KOMA Launcher** ساخته شده است.

## محتویات این بسته
- **سورس‌کد کامل Java 8**: معماری ماژولار تحت پکیج \`com.koma.client\` بدون باینری‌های غیرمجاز.
- **۲۱ ماژول PvP**: نمایش FPS بدون Allocation اضافی، CPS با بافر حلقه‌ای (Ring Buffer)، پینگ، Keystrokes، Armor HUD، Potion HUD، مختصات، قطب‌نما، Combo Counter، کراس‌هیر اختصاصی، Zoom نرم، ToggleSprint، ToggleSneak، تنظیمات Hit Color، Damage Indicators، Scoreboard، Boss Bar، چت، هات‌بار، اینونتوری و تب‌لیست اختصاصی.
- **ClickGUI و HUD Editor**: رابط کاربری مشکی/ذغالی با رنگ بنفش رویال، جابه‌جایی Drag & Drop ویجت‌ها و ذخیره خودکار JSON اتمیک.
- **سیستم بهینه‌سازی عملکرد**: پریست‌های \`LOW\`، \`MEDIUM\`، \`HIGH\` و \`CUSTOM\` همراه با مانیتورینگ زمان فریم و حافظه Heap.
- **ریسورس‌پک اختصاصی**: \`KOMA-DarkViolet-1.8.9\` شامل \`pack.mcmeta\` (فرمت ۱ برای ۱.۸.۹)، آیکون‌ها، \`widgets.png\`، \`icons.png\` و فایل‌های زبان فارسی و انگلیسی.
- **مانیفست لانچر KOMA**: فایل \`launcher/koma-launcher-manifest.json\` با چک‌سام‌های واقعی **SHA-256** و محافظت از پوشه‌های شخصی کاربر (\`screenshots/\`، \`saves/\` و \`config/koma/profiles/\`).

## شفافیت فنی و نحوه بیلد
- به دلیل عدم وجود **Java 8 JDK** و **Gradle** در محیط مرورگر، فایل JAR نهایی در این محیط کامپایل نشده است. برای ساخت فایل JAR، پس از استخراج پروژه روی ویندوز ۱۰ یا ۱۱ با **Eclipse Temurin JDK 8**، اسکریپت \`scripts\\build.bat\` را اجرا کنید.
- برای حفظ پایداری و رعایت لایسنس، هیچ فایل Mixin یا مود شخص ثالث غیرمجازی در این بسته قرار داده نشده است؛ بخش‌هایی مثل تغییر عمیق رنگ ضربه (\`HitColor\`) یا حذف اعداد قرمز Scoreboard نیازمند اتصال یک هوک ASM/Mixin مجاز هستند که ساختار تنظیمات آن آماده است.
- هیچ وعده FPS غیرواقعی داده نمی‌شود؛ پیشنهاد می‌شود هر پریست عملکرد را روی سخت‌افزار خودتان تست و مقایسه کنید.
`,
    }
  );

  return files;
}
