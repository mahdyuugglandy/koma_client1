export type StudioTab = 'menu' | 'modules' | 'hud' | 'performance' | 'files';

export type ModuleCategory =
  | 'Combat'
  | 'Visuals'
  | 'HUD'
  | 'Performance'
  | 'Interface'
  | 'Miscellaneous';

export type PerformancePresetId = 'LOW' | 'MEDIUM' | 'HIGH' | 'CUSTOM';

export type SettingType = 'boolean' | 'number' | 'select' | 'color' | 'keybind';

export interface ModuleSetting {
  id: string;
  label: string;
  type: SettingType;
  value: boolean | number | string;
  min?: number;
  max?: number;
  step?: number;
  unit?: string;
  options?: string[];
  description?: string;
}

export interface KomaModuleConfig {
  id: string;
  className: string;
  name: string;
  category: ModuleCategory;
  description: string;
  enabled: boolean;
  keybind: string;
  hudElementId?: string;
  implementationNote: string;
  settings: ModuleSetting[];
}

export interface HudElementConfig {
  id: string;
  label: string;
  moduleId: string;
  x: number; // Percentage 0..100 of viewport width
  y: number; // Percentage 0..100 of viewport height
  width: number; // Base px at 1280x720 reference
  height: number; // Base px at 1280x720 reference
  scale: number; // 0.5 .. 2.0
  opacity: number; // 0.1 .. 1.0
  visible: boolean;
  locked?: boolean;
}

export interface PerformanceSettings {
  preset: PerformancePresetId;
  renderDistance: number; // 2..32 chunks
  maxFps: number; // 30..260 (260 = Unlimited)
  particles: 'All' | 'Decreased' | 'Minimal';
  smoothLighting: 'Off' | 'Minimum' | 'Maximum';
  useVbos: boolean;
  fastGraphics: boolean;
  entityShadows: boolean;
  entityRenderDistance: number; // 25..100 %
  tileEntityCulling: boolean;
  animationThrottling: 'Off' | 'Moderate' | 'Aggressive';
  chunkUpdatesPerFrame: number; // 1..5
  lazyChunkLoading: boolean;
  fogMode: 'Fancy' | 'Fast' | 'Off';
  clouds: 'Off' | 'Fast' | 'Fancy';
  guiAnimations: boolean;
  hudZeroAllocBuffer: boolean;
  mipmapLevels: number; // 0..4
}

export interface ClientProfile {
  id: string;
  name: string;
  updatedAt: string;
  modules: KomaModuleConfig[];
  hudElements: HudElementConfig[];
  hudLayoutName: string;
  performance: PerformanceSettings;
}

export interface StudioState {
  version: string;
  activeProfileId: string;
  profiles: ClientProfile[];
  hudPresets: Record<string, HudElementConfig[]>;
  activeHudPreset: string;
  serverAddress: string;
  accentColor: string;
}

export interface GeneratedProjectFile {
  path: string;
  content: string;
  language: 'java' | 'groovy' | 'json' | 'markdown' | 'properties' | 'batch' | 'shell' | 'lang';
  category:
    | 'Java Source'
    | 'Gradle Build'
    | 'Config'
    | 'Resource Pack'
    | 'Launcher'
    | 'Docs & Scripts';
  description: string;
  preserveOnUpdate?: boolean;
}

export interface LauncherManifestFileEntry {
  path: string;
  sizeBytes: number;
  sha256: string;
  required: boolean;
  preserveOnUpdate: boolean;
}
