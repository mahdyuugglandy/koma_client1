import {
  ClientProfile,
  HudElementConfig,
  KomaModuleConfig,
  ModuleCategory,
  PerformancePresetId,
  PerformanceSettings,
  StudioState,
} from '../types/koma';

export const KOMA_VERSION = '1.0.0';
export const MC_VERSION = '1.8.9';
export const FORGE_VERSION = '11.15.1.2318-1.8.9';
export const JAVA_VERSION = 'Java 8 (1.8.0_202+ / Temurin 8)';

export const MENU_BACKDROP_SRC = '/src/assets/images/koma_menu_backdrop_1797709738156.jpg';
export const ARENA_PREVIEW_SRC = '/src/assets/images/koma_arena_preview_1797709739753.jpg';
export const PACK_BANNER_SRC = '/src/assets/images/koma_pack_banner_1797709740241.jpg';

export const MODULE_CATEGORIES: ModuleCategory[] = [
  'Combat',
  'Visuals',
  'HUD',
  'Performance',
  'Interface',
  'Miscellaneous',
];

export const PERFORMANCE_PRESETS: Record<
  Exclude<PerformancePresetId, 'CUSTOM'>,
  PerformanceSettings
> = {
  LOW: {
    preset: 'LOW',
    renderDistance: 6,
    maxFps: 260,
    particles: 'Minimal',
    smoothLighting: 'Off',
    useVbos: true,
    fastGraphics: true,
    entityShadows: false,
    entityRenderDistance: 60,
    tileEntityCulling: true,
    animationThrottling: 'Aggressive',
    chunkUpdatesPerFrame: 1,
    lazyChunkLoading: true,
    fogMode: 'Off',
    clouds: 'Off',
    guiAnimations: false,
    hudZeroAllocBuffer: true,
    mipmapLevels: 0,
  },
  MEDIUM: {
    preset: 'MEDIUM',
    renderDistance: 10,
    maxFps: 260,
    particles: 'Decreased',
    smoothLighting: 'Minimum',
    useVbos: true,
    fastGraphics: true,
    entityShadows: false,
    entityRenderDistance: 80,
    tileEntityCulling: true,
    animationThrottling: 'Moderate',
    chunkUpdatesPerFrame: 2,
    lazyChunkLoading: true,
    fogMode: 'Fast',
    clouds: 'Off',
    guiAnimations: true,
    hudZeroAllocBuffer: true,
    mipmapLevels: 2,
  },
  HIGH: {
    preset: 'HIGH',
    renderDistance: 14,
    maxFps: 260,
    particles: 'All',
    smoothLighting: 'Maximum',
    useVbos: true,
    fastGraphics: false,
    entityShadows: true,
    entityRenderDistance: 100,
    tileEntityCulling: false,
    animationThrottling: 'Off',
    chunkUpdatesPerFrame: 3,
    lazyChunkLoading: false,
    fogMode: 'Fancy',
    clouds: 'Fast',
    guiAnimations: true,
    hudZeroAllocBuffer: true,
    mipmapLevels: 4,
  },
};

export function createDefaultModules(): KomaModuleConfig[] {
  return [
    {
      id: 'fps_counter',
      className: 'FPSCounterModule',
      name: 'FPS Counter',
      category: 'HUD',
      description: 'Displays real-time frames per second using zero-allocation text caching.',
      enabled: true,
      keybind: 'NONE',
      hudElementId: 'fps',
      implementationNote: 'Reads Minecraft.getDebugFPS() and caches formatted text only when the value changes.',
      settings: [
        { id: 'showLabel', label: 'Show Suffix', type: 'boolean', value: true },
        { id: 'background', label: 'Background Box', type: 'boolean', value: true },
        { id: 'textColor', label: 'Text Color', type: 'color', value: '#ECECF2' },
        { id: 'accentLabel', label: 'Violet Label', type: 'boolean', value: true },
      ],
    },
    {
      id: 'cps_counter',
      className: 'CPSCounterModule',
      name: 'CPS Counter',
      category: 'Combat',
      description: 'Tracks left and right clicks per second over a 1000ms circular ring buffer.',
      enabled: true,
      keybind: 'NONE',
      hudElementId: 'cps',
      implementationNote: 'Uses fixed long[128] ring buffers instead of ArrayList<Long> to avoid GC spikes during jitter/butterfly clicking.',
      settings: [
        { id: 'showRightClick', label: 'Show RMB', type: 'boolean', value: true },
        { id: 'background', label: 'Background Box', type: 'boolean', value: true },
        { id: 'separator', label: 'Separator', type: 'select', value: ' | ', options: [' | ', ' / ', ' · '] },
      ],
    },
    {
      id: 'ping_display',
      className: 'PingDisplayModule',
      name: 'Ping Display',
      category: 'HUD',
      description: 'Shows current multiplayer server latency reported by the player tab info packet.',
      enabled: true,
      keybind: 'NONE',
      hudElementId: 'ping',
      implementationNote: 'Queries NetHandlerPlayClient.getPlayerInfo(uuid).getResponseTime() safely with singleplayer fallback.',
      settings: [
        { id: 'dynamicColor', label: 'Latency Color', type: 'boolean', value: true },
        { id: 'background', label: 'Background Box', type: 'boolean', value: true },
      ],
    },
    {
      id: 'keystrokes',
      className: 'KeystrokesModule',
      name: 'Keystrokes',
      category: 'HUD',
      description: 'Renders WASD, Spacebar, and LMB/RMB input states with smooth press transitions.',
      enabled: true,
      keybind: 'NONE',
      hudElementId: 'keystrokes',
      implementationNote: 'Reads LWJGL Keyboard/Mouse state synced with GameSettings keybinds so remapped keys work automatically.',
      settings: [
        { id: 'showMouse', label: 'Show LMB / RMB', type: 'boolean', value: true },
        { id: 'showSpace', label: 'Show Space Bar', type: 'boolean', value: true },
        { id: 'showCpsInside', label: 'CPS Inside Keys', type: 'boolean', value: true },
        { id: 'accentColor', label: 'Active Color', type: 'color', value: '#8B5CF6' },
      ],
    },
    {
      id: 'armor_hud',
      className: 'ArmorHUDModule',
      name: 'Armor HUD',
      category: 'HUD',
      description: 'Displays equipped armor pieces, held item, and numeric durability bars.',
      enabled: true,
      keybind: 'NONE',
      hudElementId: 'armor',
      implementationNote: 'Uses RenderItem.renderItemAndEffectIntoGUI with proper GlStateManager lighting restore.',
      settings: [
        { id: 'orientation', label: 'Orientation', type: 'select', value: 'Vertical', options: ['Vertical', 'Horizontal'] },
        { id: 'showDurability', label: 'Show Durability', type: 'select', value: 'Numbers', options: ['Off', 'Numbers', 'Percent'] },
        { id: 'showHeldItem', label: 'Include Held Item', type: 'boolean', value: false },
      ],
    },
    {
      id: 'potion_hud',
      className: 'PotionHUDModule',
      name: 'Potion HUD',
      category: 'HUD',
      description: 'Lists active potion effects, amplifier level, and formatted MM:SS timers.',
      enabled: true,
      keybind: 'NONE',
      hudElementId: 'potions',
      implementationNote: 'Iterates mc.thePlayer.getActivePotionEffects() and reuses a StringBuilder to minimize allocations.',
      settings: [
        { id: 'showBackground', label: 'Background Box', type: 'boolean', value: true },
        { id: 'showAmplifier', label: 'Roman Amplifier', type: 'boolean', value: true },
        { id: 'blinkThreshold', label: 'Blink Under (s)', type: 'number', value: 10, min: 0, max: 30, step: 1, unit: 's' },
      ],
    },
    {
      id: 'coordinates_hud',
      className: 'CoordinatesHUDModule',
      name: 'Coordinates HUD',
      category: 'HUD',
      description: 'Displays X, Y, Z player position and current biome name.',
      enabled: true,
      keybind: 'NONE',
      hudElementId: 'coords',
      implementationNote: 'Caches BlockPos coordinates per tick and queries Chunk.getBiome only when chunk coordinates change.',
      settings: [
        { id: 'showBiome', label: 'Show Biome', type: 'boolean', value: true },
        { id: 'compact', label: 'Compact One-Line', type: 'boolean', value: false },
        { id: 'background', label: 'Background Box', type: 'boolean', value: true },
      ],
    },
    {
      id: 'direction_hud',
      className: 'DirectionHUDModule',
      name: 'Direction HUD',
      category: 'HUD',
      description: 'Minimal cardinal compass tape showing N, NE, E, SE, S, SW, W, NW and yaw angle.',
      enabled: true,
      keybind: 'NONE',
      hudElementId: 'direction',
      implementationNote: 'Wraps rotationYaw smoothly inside GL scissor bounds using fixed label array.',
      settings: [
        { id: 'showDegrees', label: 'Show Yaw Degrees', type: 'boolean', value: true },
        { id: 'widthPx', label: 'Tape Width', type: 'number', value: 140, min: 90, max: 220, step: 5, unit: 'px' },
        { id: 'markerColor', label: 'Center Marker', type: 'color', value: '#A855F7' },
      ],
    },
    {
      id: 'combo_counter',
      className: 'ComboCounterModule',
      name: 'Combo Counter',
      category: 'Combat',
      description: 'Counts consecutive melee hits landed without taking damage.',
      enabled: true,
      keybind: 'NONE',
      hudElementId: 'combo',
      implementationNote: 'Hooks AttackEntityEvent and LivingHurtEvent with configurable combo decay timeout.',
      settings: [
        { id: 'resetTimeout', label: 'Reset Delay', type: 'number', value: 4, min: 1, max: 10, step: 0.5, unit: 's' },
        { id: 'background', label: 'Background Box', type: 'boolean', value: true },
      ],
    },
    {
      id: 'custom_crosshair',
      className: 'CustomCrosshairModule',
      name: 'Custom Crosshair',
      category: 'Visuals',
      description: 'Replaces the vanilla crosshair with a crisp customizable reticle.',
      enabled: true,
      keybind: 'NONE',
      hudElementId: 'crosshair',
      implementationNote: 'Cancels ElementType.CROSSHAIRS in RenderGameOverlayEvent.Pre and draws crisp GL quads.',
      settings: [
        { id: 'style', label: 'Shape', type: 'select', value: 'Cross', options: ['Cross', 'Dot', 'Circle', 'T-Shape'] },
        { id: 'size', label: 'Arm Length', type: 'number', value: 5, min: 2, max: 14, step: 1, unit: 'px' },
        { id: 'gap', label: 'Center Gap', type: 'number', value: 2, min: 0, max: 10, step: 1, unit: 'px' },
        { id: 'thickness', label: 'Thickness', type: 'number', value: 1, min: 1, max: 3, step: 0.5, unit: 'px' },
        { id: 'centerDot', label: 'Center Dot', type: 'boolean', value: false },
        { id: 'outline', label: 'Dark Outline', type: 'boolean', value: true },
        { id: 'color', label: 'Color', type: 'color', value: '#C084FC' },
      ],
    },
    {
      id: 'zoom',
      className: 'ZoomModule',
      name: 'Zoom',
      category: 'Visuals',
      description: 'Smoothly zooms camera FOV while holding the assigned key with sensitivity scaling.',
      enabled: true,
      keybind: 'C',
      implementationNote: 'Uses EntityViewRenderEvent.FOVModifier with frame-time independent damping and scroll zoom option.',
      settings: [
        { id: 'zoomFov', label: 'Target FOV', type: 'number', value: 22, min: 10, max: 45, step: 1, unit: '°' },
        { id: 'smooth', label: 'Smooth Transition', type: 'boolean', value: true },
        { id: 'dampSensitivity', label: 'Scale Sensitivity', type: 'boolean', value: true },
        { id: 'cinematic', label: 'Cinematic Camera', type: 'boolean', value: false },
      ],
    },
    {
      id: 'toggle_sprint',
      className: 'ToggleSprintModule',
      name: 'ToggleSprint',
      category: 'Combat',
      description: 'Press once to keep sprinting without holding the sprint key down.',
      enabled: true,
      keybind: 'R',
      hudElementId: 'status',
      implementationNote: 'Calls KeyBinding.setKeyBindState on ClientTickEvent.END respecting GUIs, hunger, and sneaking.',
      settings: [
        { id: 'showHudLabel', label: 'Show Status Text', type: 'boolean', value: true },
        { id: 'autoResume', label: 'Resume After GUI', type: 'boolean', value: true },
      ],
    },
    {
      id: 'toggle_sneak',
      className: 'ToggleSneakModule',
      name: 'ToggleSneak',
      category: 'Combat',
      description: 'Toggles crouch state safely and automatically releases inside inventories.',
      enabled: false,
      keybind: 'V',
      implementationNote: 'Mirrors vanilla client sneak state only—no illegal packet manipulation or inventory-sneaking bypass.',
      settings: [
        { id: 'releaseInGui', label: 'Release in GUIs', type: 'boolean', value: true },
        { id: 'showHudLabel', label: 'Show Status Text', type: 'boolean', value: true },
      ],
    },
    {
      id: 'hit_color',
      className: 'HitColorModule',
      name: 'Hit Color',
      category: 'Visuals',
      description: 'Customizes entity hurt-flash tint color and opacity during combat.',
      enabled: true,
      keybind: 'NONE',
      implementationNote: 'Configures RGBA tint parameters; vanilla RenderLivingEntity brightness buffer hook documented in Java source.',
      settings: [
        { id: 'color', label: 'Tint Color', type: 'color', value: '#9333EA' },
        { id: 'alpha', label: 'Opacity', type: 'number', value: 45, min: 10, max: 100, step: 5, unit: '%' },
        { id: 'armorTint', label: 'Tint Armor Too', type: 'boolean', value: false },
      ],
    },
    {
      id: 'damage_indicators',
      className: 'DamageIndicatorsModule',
      name: 'Damage Indicators',
      category: 'Combat',
      description: 'Tracks recent health drops on attacked entities and floats clean HP deltas.',
      enabled: true,
      keybind: 'NONE',
      implementationNote: 'Monitors EntityLivingBase HP delta per tick inside RenderWorldLastEvent; only uses visible client data.',
      settings: [
        { id: 'showCritAccent', label: 'Highlight Crits', type: 'boolean', value: true },
        { id: 'lifetimeMs', label: 'Display Duration', type: 'number', value: 900, min: 400, max: 1600, step: 100, unit: 'ms' },
        { id: 'maxRange', label: 'Max Distance', type: 'number', value: 24, min: 8, max: 48, step: 2, unit: 'm' },
      ],
    },
    {
      id: 'scoreboard',
      className: 'ScoreboardModule',
      name: 'Scoreboard',
      category: 'Interface',
      description: 'Hide red sidebar numbers, adjust scale, and refine background opacity.',
      enabled: true,
      keybind: 'NONE',
      hudElementId: 'scoreboard',
      implementationNote: 'Replaces GuiIngame scoreboard pass cleanly via RenderGameOverlayEvent.Pre for ElementType.ALL/CUSTOM.',
      settings: [
        { id: 'hideNumbers', label: 'Hide Red Numbers', type: 'boolean', value: true },
        { id: 'bgOpacity', label: 'Background Alpha', type: 'number', value: 45, min: 0, max: 90, step: 5, unit: '%' },
        { id: 'showShadow', label: 'Text Shadow', type: 'boolean', value: true },
      ],
    },
    {
      id: 'boss_bar',
      className: 'BossBarModule',
      name: 'Boss Bar',
      category: 'Interface',
      description: 'Restyles the boss health bar with a slim charcoal frame and royal violet fill.',
      enabled: true,
      keybind: 'NONE',
      hudElementId: 'bossbar',
      implementationNote: 'Cancels ElementType.BOSSHEALTH and renders BossStatus values with rounded bar fill.',
      settings: [
        { id: 'showBar', label: 'Show Health Bar', type: 'boolean', value: true },
        { id: 'showText', label: 'Show Boss Title', type: 'boolean', value: true },
        { id: 'barColor', label: 'Fill Color', type: 'color', value: '#7C3AED' },
      ],
    },
    {
      id: 'custom_chat',
      className: 'CustomChatModule',
      name: 'Custom Chat',
      category: 'Interface',
      description: 'Compact transparent chat styling with optional HH:mm timestamps and clean spacing.',
      enabled: true,
      keybind: 'NONE',
      implementationNote: 'Hooks ClientChatReceivedEvent for optional timestamps and GuiOpenEvent to restyle chat background.',
      settings: [
        { id: 'transparentBg', label: 'Clear Background', type: 'boolean', value: true },
        { id: 'timestamps', label: 'Timestamps', type: 'boolean', value: false },
        { id: 'compactLines', label: 'Compact Spacing', type: 'boolean', value: true },
      ],
    },
    {
      id: 'custom_hotbar',
      className: 'CustomHotbarModule',
      name: 'Custom Hotbar',
      category: 'Interface',
      description: 'Refined dark charcoal hotbar with crisp violet selection frame and durability hint.',
      enabled: true,
      keybind: 'NONE',
      hudElementId: 'hotbar',
      implementationNote: 'Cancels ElementType.HOTBAR and renders slots 0-8 using cached RenderItem calls.',
      settings: [
        { id: 'violetSelector', label: 'Violet Selection', type: 'boolean', value: true },
        { id: 'bgOpacity', label: 'Bar Opacity', type: 'number', value: 78, min: 30, max: 100, step: 2, unit: '%' },
        { id: 'smoothSlide', label: 'Smooth Selector', type: 'boolean', value: true },
      ],
    },
    {
      id: 'custom_inventory',
      className: 'CustomInventoryModule',
      name: 'Custom Inventory',
      category: 'Interface',
      description: 'Refreshes inventory frame tint and shifts potion widgets cleanly off-center.',
      enabled: true,
      keybind: 'NONE',
      implementationNote: 'Hooks GuiScreenEvent.DrawScreenEvent.Post to draw optional dark header framing and keep inventory centered.',
      settings: [
        { id: 'keepCentered', label: 'Center with Potions', type: 'boolean', value: true },
        { id: 'dimAmount', label: 'Backdrop Dim', type: 'number', value: 65, min: 20, max: 90, step: 5, unit: '%' },
      ],
    },
    {
      id: 'custom_tab_list',
      className: 'CustomTabListModule',
      name: 'Custom Tab List',
      category: 'Interface',
      description: 'Shows numeric ping values instead of signal bars inside the multiplayer tab overlay.',
      enabled: true,
      keybind: 'NONE',
      implementationNote: 'Replaces ElementType.PLAYER_LIST rendering with compact rows and color-coded numeric ms readout.',
      settings: [
        { id: 'numericPing', label: 'Numeric Ping (ms)', type: 'boolean', value: true },
        { id: 'compactHeader', label: 'Trim Header Padding', type: 'boolean', value: true },
        { id: 'bgOpacity', label: 'Panel Opacity', type: 'number', value: 82, min: 40, max: 100, step: 2, unit: '%' },
      ],
    },
  ];
}

export function createDefaultHudElements(): HudElementConfig[] {
  return [
    { id: 'fps', label: 'FPS Counter', moduleId: 'fps_counter', x: 2.2, y: 3.2, width: 104, height: 30, scale: 1, opacity: 0.92, visible: true },
    { id: 'cps', label: 'CPS Counter', moduleId: 'cps_counter', x: 2.2, y: 8.8, width: 118, height: 30, scale: 1, opacity: 0.92, visible: true },
    { id: 'ping', label: 'Ping Display', moduleId: 'ping_display', x: 2.2, y: 14.4, width: 98, height: 30, scale: 1, opacity: 0.92, visible: true },
    { id: 'combo', label: 'Combo Counter', moduleId: 'combo_counter', x: 2.2, y: 20.2, width: 116, height: 30, scale: 1, opacity: 0.92, visible: true },
    { id: 'coords', label: 'Coordinates', moduleId: 'coordinates_hud', x: 2.2, y: 27.6, width: 138, height: 64, scale: 0.95, opacity: 0.9, visible: true },
    { id: 'keystrokes', label: 'Keystrokes', moduleId: 'keystrokes', x: 2.2, y: 40.5, width: 132, height: 144, scale: 0.95, opacity: 0.92, visible: true },
    { id: 'potions', label: 'Potion HUD', moduleId: 'potion_hud', x: 2.2, y: 69.5, width: 152, height: 74, scale: 0.95, opacity: 0.92, visible: true },
    { id: 'direction', label: 'Direction Compass', moduleId: 'direction_hud', x: 42.5, y: 3.0, width: 184, height: 32, scale: 1, opacity: 0.92, visible: true },
    { id: 'bossbar', label: 'Boss Bar', moduleId: 'boss_bar', x: 35.8, y: 9.2, width: 320, height: 28, scale: 0.95, opacity: 0.95, visible: true },
    { id: 'scoreboard', label: 'Scoreboard', moduleId: 'scoreboard', x: 82.8, y: 36.0, width: 176, height: 136, scale: 0.95, opacity: 0.88, visible: true },
    { id: 'armor', label: 'Armor HUD', moduleId: 'armor_hud', x: 92.2, y: 64.0, width: 78, height: 118, scale: 0.95, opacity: 0.94, visible: true },
    { id: 'status', label: 'Sprint / Sneak', moduleId: 'toggle_sprint', x: 2.2, y: 89.2, width: 156, height: 28, scale: 0.95, opacity: 0.9, visible: true },
    { id: 'crosshair', label: 'Crosshair', moduleId: 'custom_crosshair', x: 48.2, y: 46.8, width: 42, height: 42, scale: 1, opacity: 1, visible: true, locked: true },
    { id: 'hotbar', label: 'Hotbar', moduleId: 'custom_hotbar', x: 31.2, y: 88.2, width: 420, height: 44, scale: 1, opacity: 0.95, visible: true },
  ];
}

export function createHudPresets(): Record<string, HudElementConfig[]> {
  const ranked = createDefaultHudElements();
  const bedwars = createDefaultHudElements().map((el) => {
    if (el.id === 'combo') return { ...el, visible: false };
    if (el.id === 'coords') return { ...el, x: 84.0, y: 3.2 };
    if (el.id === 'armor') return { ...el, x: 69.5, y: 88.5, width: 156, height: 34 };
    if (el.id === 'keystrokes') return { ...el, x: 2.2, y: 71.0, scale: 0.85 };
    if (el.id === 'potions') return { ...el, x: 2.2, y: 24.5 };
    return el;
  });
  const minimal = createDefaultHudElements().map((el) => {
    const keep = new Set(['fps', 'cps', 'ping', 'crosshair', 'hotbar', 'status', 'scoreboard']);
    return {
      ...el,
      visible: keep.has(el.id),
      opacity: el.id === 'scoreboard' ? 0.72 : 0.88,
    };
  });
  return {
    'Ranked PvP': ranked,
    'Bedwars': bedwars,
    'Minimal': minimal,
  };
}

export function createInitialStudioState(): StudioState {
  const defaultModules = createDefaultModules();
  const hudPresets = createHudPresets();
  const defaultProfile: ClientProfile = {
    id: 'ranked-default',
    name: 'Ranked PvP (Balanced)',
    updatedAt: new Date().toISOString(),
    modules: defaultModules,
    hudElements: hudPresets['Ranked PvP'],
    hudLayoutName: 'Ranked PvP',
    performance: { ...PERFORMANCE_PRESETS.MEDIUM },
  };

  const fpsBoostProfile: ClientProfile = {
    id: 'competitive-low',
    name: 'Low-Spec FPS Boost',
    updatedAt: new Date().toISOString(),
    modules: defaultModules.map((m) =>
      m.id === 'damage_indicators' || m.id === 'potion_hud'
        ? { ...m, enabled: false }
        : m
    ),
    hudElements: hudPresets['Minimal'],
    hudLayoutName: 'Minimal',
    performance: { ...PERFORMANCE_PRESETS.LOW },
  };

  return {
    version: KOMA_VERSION,
    activeProfileId: defaultProfile.id,
    profiles: [defaultProfile, fpsBoostProfile],
    hudPresets,
    activeHudPreset: 'Ranked PvP',
    serverAddress: 'play.example-pvp.net',
    accentColor: '#7C3AED',
  };
}

export const STORAGE_KEY = 'koma_client_studio_v1';
