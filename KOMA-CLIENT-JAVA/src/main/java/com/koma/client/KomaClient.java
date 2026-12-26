package com.koma.client;

import com.koma.client.chat.ChatManager;
import com.koma.client.chat.KomaChatScreen;
import com.koma.client.config.ConfigManager;
import com.koma.client.gui.KomaClickGui;
import com.koma.client.gui.KomaMainMenu;
import com.koma.client.gui.NotificationManager;
import com.koma.client.hud.HudEditorScreen;
import com.koma.client.hud.HudManager;
import com.koma.client.module.Module;
import com.koma.client.module.ModuleManager;
import com.koma.client.module.impl.CustomChatModule;
import com.koma.client.module.impl.ToggleSneakModule;
import com.koma.client.module.impl.ToggleSprintModule;
import com.koma.client.perf.PerformanceManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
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

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Main entrypoint for KOMA CLIENT 4.0 — Universal Minecraft 1.8.9 Edition.
 * Compatible with all Minecraft 1.8.9 Forge builds (11.15.1.1764 - 11.15.1.2318),
 * flat crisp 2D ClickGUI, Persian RTL support, tabbed chat, and 43 real modules.
 */
@Mod(
    modid = KomaClient.MOD_ID,
    name = KomaClient.NAME,
    version = KomaClient.VERSION,
    clientSideOnly = true,
    acceptedMinecraftVersions = "[1.8.8,1.8.9]",
    acceptableRemoteVersions = "*"
)
public class KomaClient {
    public static final String MOD_ID = "komaclient";
    public static final String NAME = "KOMA CLIENT";
    public static final String VERSION = "4.0.0";
    public static final String MC_VERSION = "1.8.9";
    public static final String FORGE_VERSION = "11.15.1.1764+";

    public static final Logger LOGGER = LogManager.getLogger(NAME);
    public static KomaClient INSTANCE;

    public ConfigManager configManager;
    public ModuleManager moduleManager;
    public HudManager hudManager;
    public PerformanceManager performanceManager;
    public ChatManager chatManager;
    public NotificationManager notifications;
    public boolean enable3dPanel = false;

    private final Set<String> favorites = new LinkedHashSet<String>();

    private KeyBinding keyClickGui;
    private KeyBinding keyHudEditor;
    private KeyBinding keyPerfOverlay;

    private Field chatDefaultTextField = null;
    private boolean chatFieldLookedUp = false;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        INSTANCE = this;
        LOGGER.info("Loading {} {} (Universal MC 1.8.9)", NAME, VERSION);

        configManager = new ConfigManager(event.getModConfigurationDirectory());
        moduleManager = new ModuleManager();
        hudManager = new HudManager();
        performanceManager = new PerformanceManager();
        chatManager = new ChatManager();
        notifications = new NotificationManager();

        configManager.load(moduleManager, hudManager, performanceManager);
        performanceManager.applyToGameSettings(Minecraft.getMinecraft().gameSettings);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        keyClickGui = new KeyBinding("Open KOMA ClickGUI", Keyboard.KEY_RSHIFT, "KOMA CLIENT");
        keyHudEditor = new KeyBinding("Open KOMA HUD Editor", Keyboard.KEY_H, "KOMA CLIENT");
        keyPerfOverlay = new KeyBinding("Toggle Perf Overlay", Keyboard.KEY_F8, "KOMA CLIENT");

        ClientRegistry.registerKeyBinding(keyClickGui);
        ClientRegistry.registerKeyBinding(keyHudEditor);
        ClientRegistry.registerKeyBinding(keyPerfOverlay);

        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(hudManager);
        MinecraftForge.EVENT_BUS.register(performanceManager);
        moduleManager.registerEvents();

        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    configManager.save(moduleManager, hudManager, performanceManager);
                } catch (Exception ex) {
                    LOGGER.error("Error saving KOMA config on shutdown", ex);
                }
            }
        }, "KOMA-Config-Save"));
    }

    public boolean isFavorite(String moduleId) {
        return favorites.contains(moduleId);
    }

    public void toggleFavorite(String moduleId) {
        if (!favorites.remove(moduleId)) {
            favorites.add(moduleId);
        }
    }

    public int getFavoriteCount() {
        return favorites.size();
    }

    public List<String> getFavorites() {
        return new ArrayList<String>(favorites);
    }

    public void setFavorites(Collection<String> ids) {
        favorites.clear();
        if (ids != null) {
            favorites.addAll(ids);
        }
    }

    private String readChatDefaultText(GuiChat gui) {
        if (!chatFieldLookedUp) {
            chatFieldLookedUp = true;
            String[] names = new String[] { "defaultInputFieldText", "field_146409_v" };
            for (String n : names) {
                try {
                    Field f = GuiChat.class.getDeclaredField(n);
                    f.setAccessible(true);
                    chatDefaultTextField = f;
                    break;
                } catch (Throwable ignored) {}
            }
        }
        if (chatDefaultTextField == null) return "";
        try {
            Object v = chatDefaultTextField.get(gui);
            return v instanceof String ? (String) v : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        if (event.gui instanceof GuiMainMenu) {
            event.gui = new KomaMainMenu();
        } else if (event.gui instanceof GuiChat && !(event.gui instanceof KomaChatScreen)) {
            CustomChatModule chatMod = moduleManager.getModule(CustomChatModule.class);
            if (chatMod != null && chatMod.isEnabled() && chatMod.showTabs.getBoolean()) {
                String def = readChatDefaultText((GuiChat) event.gui);
                event.gui = new KomaChatScreen(def);
            }
        }
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen != null) return;

        if (keyClickGui.isPressed()) {
            mc.displayGuiScreen(new KomaClickGui());
            return;
        }
        if (keyHudEditor.isPressed()) {
            mc.displayGuiScreen(new HudEditorScreen());
            return;
        }
        if (keyPerfOverlay.isPressed()) {
            performanceManager.showPerfOverlay = !performanceManager.showPerfOverlay;
            return;
        }

        if (!Keyboard.getEventKeyState()) return;
        int pressedKey = Keyboard.getEventKey();
        if (pressedKey == Keyboard.KEY_NONE) return;

        ToggleSprintModule ts = moduleManager.getModule(ToggleSprintModule.class);
        if (ts != null && ts.isEnabled() && ts.getKeyCode() == pressedKey) {
            ts.flipState();
            return;
        }
        ToggleSneakModule tn = moduleManager.getModule(ToggleSneakModule.class);
        if (tn != null && tn.isEnabled() && tn.getKeyCode() == pressedKey) {
            tn.flipState();
            return;
        }

        for (Module m : moduleManager.getModules()) {
            if ("zoom".equals(m.getId()) || "toggle_sprint".equals(m.getId())
                    || "toggle_sneak".equals(m.getId()) || "auto_text".equals(m.getId())) {
                continue;
            }
            if (m.getKeyCode() == pressedKey) {
                m.toggle();
            }
        }
    }
}
