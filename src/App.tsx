import React, { useCallback, useEffect, useRef, useState } from 'react';
import { Download, Plus, Upload } from 'lucide-react';
import {
  createDefaultHudElements,
  createDefaultModules,
  createInitialStudioState,
  PERFORMANCE_PRESETS,
  STORAGE_KEY,
} from './data/defaultClient';
import {
  ClientProfile,
  HudElementConfig,
  PerformancePresetId,
  PerformanceSettings,
  StudioState,
  StudioTab,
} from './types/koma';
import { exportFullReleaseZip } from './utils/zipExporter';
import { MainMenuView } from './components/MainMenuView';
import { ClickGuiView } from './components/ClickGuiView';
import { HudEditorView } from './components/HudEditorView';
import { PerformanceView } from './components/PerformanceView';
import { FilesExportView } from './components/FilesExportView';

function loadStudioState(): StudioState {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return createInitialStudioState();
    const parsed = JSON.parse(raw) as StudioState;
    if (
      !parsed ||
      !Array.isArray(parsed.profiles) ||
      parsed.profiles.length === 0 ||
      !parsed.activeProfileId
    ) {
      return createInitialStudioState();
    }
    return parsed;
  } catch {
    return createInitialStudioState();
  }
}

const NAV_ITEMS: { id: StudioTab; label: string }[] = [
  { id: 'menu', label: 'Main Menu' },
  { id: 'modules', label: 'Click GUI' },
  { id: 'hud', label: 'HUD Editor' },
  { id: 'performance', label: 'Performance' },
  { id: 'files', label: 'Release' },
];

export default function App() {
  const [state, setState] = useState<StudioState>(() => loadStudioState());
  const [activeTab, setActiveTab] = useState<StudioTab>('menu');
  const [exporting, setExporting] = useState(false);
  const [toast, setToast] = useState<string | null>(null);
  const [creatingProfile, setCreatingProfile] = useState(false);
  const [newProfileName, setNewProfileName] = useState('');
  const importInputRef = useRef<HTMLInputElement | null>(null);

  // Automatic localStorage persistence
  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch {
      // Ignore quota errors gracefully
    }
  }, [state]);

  const showToast = useCallback((message: string) => {
    setToast(message);
    window.setTimeout(() => {
      setToast((current) => (current === message ? null : current));
    }, 2800);
  }, []);

  const activeProfile: ClientProfile =
    state.profiles.find((p) => p.id === state.activeProfileId) ?? state.profiles[0];

  const updateActiveProfile = useCallback(
    (updater: (profile: ClientProfile) => ClientProfile) => {
      setState((prev) => ({
        ...prev,
        profiles: prev.profiles.map((p) =>
          p.id === prev.activeProfileId
            ? { ...updater(p), updatedAt: new Date().toISOString() }
            : p
        ),
      }));
    },
    []
  );

  const handleToggleModule = useCallback(
    (moduleId: string) => {
      updateActiveProfile((profile) => ({
        ...profile,
        modules: profile.modules.map((m) =>
          m.id === moduleId ? { ...m, enabled: !m.enabled } : m
        ),
      }));
    },
    [updateActiveProfile]
  );

  const handleUpdateSetting = useCallback(
    (moduleId: string, settingId: string, value: boolean | number | string) => {
      updateActiveProfile((profile) => ({
        ...profile,
        modules: profile.modules.map((m) =>
          m.id === moduleId
            ? {
                ...m,
                settings: m.settings.map((s) =>
                  s.id === settingId ? { ...s, value } : s
                ),
              }
            : m
        ),
      }));
    },
    [updateActiveProfile]
  );

  const handleUpdateKeybind = useCallback(
    (moduleId: string, keybind: string) => {
      updateActiveProfile((profile) => ({
        ...profile,
        modules: profile.modules.map((m) =>
          m.id === moduleId ? { ...m, keybind } : m
        ),
      }));
    },
    [updateActiveProfile]
  );

  const handleResetDefaults = useCallback(() => {
    updateActiveProfile((profile) => ({
      ...profile,
      modules: createDefaultModules(),
    }));
    showToast('Restored default module settings.');
  }, [updateActiveProfile, showToast]);

  const handleUpdateHudElement = useCallback(
    (id: string, patch: Partial<HudElementConfig>) => {
      updateActiveProfile((profile) => ({
        ...profile,
        hudElements: profile.hudElements.map((el) =>
          el.id === id ? { ...el, ...patch } : el
        ),
      }));
    },
    [updateActiveProfile]
  );

  const handleSelectHudPreset = useCallback(
    (presetName: string) => {
      const layout = state.hudPresets[presetName];
      if (!layout) return;
      setState((prev) => ({
        ...prev,
        activeHudPreset: presetName,
        profiles: prev.profiles.map((p) =>
          p.id === prev.activeProfileId
            ? {
                ...p,
                hudLayoutName: presetName,
                hudElements: layout.map((el) => ({ ...el })),
                updatedAt: new Date().toISOString(),
              }
            : p
        ),
      }));
      showToast(`Loaded HUD layout: ${presetName}`);
    },
    [state.hudPresets, showToast]
  );

  const handleSaveHudPreset = useCallback(
    (name: string) => {
      setState((prev) => ({
        ...prev,
        activeHudPreset: name,
        hudPresets: {
          ...prev.hudPresets,
          [name]: activeProfile.hudElements.map((el) => ({ ...el })),
        },
        profiles: prev.profiles.map((p) =>
          p.id === prev.activeProfileId ? { ...p, hudLayoutName: name } : p
        ),
      }));
      showToast(`Saved HUD layout: ${name}`);
    },
    [activeProfile.hudElements, showToast]
  );

  const handleResetHudLayout = useCallback(() => {
    const defaults = createDefaultHudElements();
    updateActiveProfile((profile) => ({
      ...profile,
      hudLayoutName: 'Ranked PvP',
      hudElements: defaults,
    }));
    showToast('HUD positions reset to default.');
  }, [updateActiveProfile, showToast]);

  const handleApplyPerfPreset = useCallback(
    (preset: Exclude<PerformancePresetId, 'CUSTOM'>) => {
      updateActiveProfile((profile) => ({
        ...profile,
        performance: { ...PERFORMANCE_PRESETS[preset] },
      }));
      showToast(`Applied ${preset} performance preset.`);
    },
    [updateActiveProfile, showToast]
  );

  const handleUpdatePerfSetting = useCallback(
    <K extends keyof PerformanceSettings>(key: K, value: PerformanceSettings[K]) => {
      updateActiveProfile((profile) => ({
        ...profile,
        performance: {
          ...profile.performance,
          [key]: value,
          preset: 'CUSTOM',
        },
      }));
    },
    [updateActiveProfile]
  );

  const handleCreateProfile = () => {
    const name = newProfileName.trim();
    if (!name) return;
    const id = `profile-${Date.now()}`;
    const clone: ClientProfile = {
      ...activeProfile,
      id,
      name,
      updatedAt: new Date().toISOString(),
    };
    setState((prev) => ({
      ...prev,
      activeProfileId: id,
      profiles: [...prev.profiles, clone],
    }));
    setNewProfileName('');
    setCreatingProfile(false);
    showToast(`Created profile: ${name}`);
  };

  const handleImportProfile = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    try {
      const text = await file.text();
      const parsed = JSON.parse(text) as ClientProfile;
      if (!parsed.name || !Array.isArray(parsed.modules) || !parsed.performance) {
        throw new Error('Invalid KOMA profile schema');
      }
      const imported: ClientProfile = {
        ...parsed,
        id: `imported-${Date.now()}`,
        updatedAt: new Date().toISOString(),
      };
      setState((prev) => ({
        ...prev,
        activeProfileId: imported.id,
        profiles: [...prev.profiles, imported],
      }));
      showToast(`Imported profile: ${imported.name}`);
    } catch {
      showToast('Could not import profile JSON. Check file format.');
    } finally {
      e.target.value = '';
    }
  };

  const handleExportZip = async () => {
    setExporting(true);
    try {
      await exportFullReleaseZip(activeProfile, state.accentColor);
      showToast('Downloaded KOMA-CLIENT-1.0.0-Forge-1.8.9.zip');
    } catch {
      showToast('Export failed. Please try again.');
    } finally {
      setExporting(false);
    }
  };

  const enabledCount = activeProfile.modules.filter((m) => m.enabled).length;

  return (
    <div className="min-h-screen bg-[#09090D] text-[#ECECF2] flex flex-col">
      {/* Strict 3-zone Top Bar Contract */}
      <header className="sticky top-0 z-30 border-b border-[#1A1926] bg-[#09090D]/95 backdrop-blur-md">
        <div className="mx-auto flex max-w-[1380px] items-center justify-between gap-8 px-6 py-4">
          {/* Zone 1: Single-line brand wordmark */}
          <button
            type="button"
            onClick={() => setActiveTab('menu')}
            className="font-display text-lg font-bold tracking-tight text-white hover:text-[#C084FC] transition-colors whitespace-nowrap shrink-0"
          >
            KOMA CLIENT
          </button>

          {/* Zone 2: 5 clean single-line text nav links */}
          <nav className="hidden md:flex items-center gap-6 text-sm font-medium">
            {NAV_ITEMS.map((item) => {
              const active = activeTab === item.id;
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => setActiveTab(item.id)}
                  className={`relative py-1 transition-colors whitespace-nowrap shrink-0 ${
                    active ? 'text-white' : 'text-[#9B9BB4] hover:text-white'
                  }`}
                >
                  {item.label}
                  {active && (
                    <span className="absolute bottom-0 left-0 right-0 h-[2px] rounded-full bg-[#A855F7]" />
                  )}
                </button>
              );
            })}
          </nav>

          {/* Zone 3: 1 primary action */}
          <button
            type="button"
            disabled={exporting}
            onClick={handleExportZip}
            className="inline-flex items-center gap-2 rounded-lg bg-[#7C3AED] px-4 py-2 text-xs font-medium text-white transition-colors hover:bg-[#8B5CF6] disabled:opacity-60 whitespace-nowrap shrink-0"
          >
            <Download className="h-3.5 w-3.5" />
            <span>{exporting ? 'Exporting...' : 'Export ZIP'}</span>
          </button>
        </div>
      </header>

      {/* Mobile navigation strip */}
      <div className="flex md:hidden items-center gap-2 overflow-x-auto border-b border-[#1A1926] bg-[#0B0B11] px-4 py-2">
        {NAV_ITEMS.map((item) => {
          const active = activeTab === item.id;
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => setActiveTab(item.id)}
              className={`rounded-md px-3 py-1.5 text-xs font-medium whitespace-nowrap shrink-0 ${
                active ? 'bg-[#7C3AED] text-white' : 'text-[#9B9BB4]'
              }`}
            >
              {item.label}
            </button>
          );
        })}
      </div>

      {/* Main Workspace */}
      <main className="mx-auto w-full max-w-[1380px] flex-1 px-6 py-6 space-y-6">
        {/* Compact Workspace Profile Toolbar (below top bar) */}
        <div className="flex flex-wrap items-center justify-between gap-3 border-b border-[#191826] pb-4 text-xs">
          <div className="flex flex-wrap items-center gap-3">
            <label htmlFor="active-profile" className="text-[#8E8EA8]">
              Profile
            </label>
            <select
              id="active-profile"
              value={activeProfile.id}
              onChange={(e) =>
                setState((prev) => ({ ...prev, activeProfileId: e.target.value }))
              }
              className="rounded-md border border-[#272538] bg-[#101018] px-2.5 py-1 text-xs text-white focus:border-[#7C3AED] focus:outline-none"
            >
              {state.profiles.map((p) => (
                <option key={p.id} value={p.id}>
                  {p.name}
                </option>
              ))}
            </select>

            <button
              type="button"
              onClick={() => setCreatingProfile((v) => !v)}
              className="inline-flex items-center gap-1 text-[#A855F7] hover:text-[#C084FC] whitespace-nowrap"
            >
              <Plus className="h-3.5 w-3.5" />
              <span>New</span>
            </button>

            <button
              type="button"
              onClick={() => importInputRef.current?.click()}
              className="inline-flex items-center gap-1 text-[#9E9EB6] hover:text-white whitespace-nowrap"
            >
              <Upload className="h-3.5 w-3.5" />
              <span>Import JSON</span>
            </button>
            <input
              ref={importInputRef}
              type="file"
              accept="application/json"
              onChange={handleImportProfile}
              className="hidden"
            />
          </div>

          <div className="text-[#8E8EA8] tabular-nums">
            <span>{enabledCount}/{activeProfile.modules.length} modules</span>
            <span className="mx-2" aria-hidden="true">·</span>
            <span>Preset: {activeProfile.performance.preset}</span>
            <span className="mx-2" aria-hidden="true">·</span>
            <span>HUD: {activeProfile.hudLayoutName}</span>
          </div>
        </div>

        {creatingProfile && (
          <div className="flex flex-wrap items-center gap-2 rounded-lg border border-[#2D2745] bg-[#12101C] px-4 py-2.5">
            <input
              type="text"
              value={newProfileName}
              onChange={(e) => setNewProfileName(e.target.value)}
              placeholder="Profile name (e.g. Tournament)"
              className="w-60 rounded-md border border-[#2D2A42] bg-[#09090E] px-3 py-1.5 text-xs text-white focus:border-[#7C3AED] focus:outline-none"
            />
            <button
              type="button"
              onClick={handleCreateProfile}
              className="rounded-md bg-[#7C3AED] px-3 py-1.5 text-xs font-medium text-white hover:bg-[#8B5CF6]"
            >
              Create
            </button>
            <button
              type="button"
              onClick={() => setCreatingProfile(false)}
              className="px-2 py-1.5 text-xs text-[#9B9BB4] hover:text-white"
            >
              Cancel
            </button>
          </div>
        )}

        {/* Active View */}
        {activeTab === 'menu' && (
          <MainMenuView
            onNavigate={setActiveTab}
            enabledModuleCount={enabledCount}
            totalModuleCount={activeProfile.modules.length}
            activePreset={activeProfile.performance.preset}
            serverAddress={state.serverAddress}
            onServerAddressChange={(addr) =>
              setState((prev) => ({ ...prev, serverAddress: addr }))
            }
            guiAnimations={activeProfile.performance.guiAnimations}
          />
        )}

        {activeTab === 'modules' && (
          <ClickGuiView
            modules={activeProfile.modules}
            onToggleModule={handleToggleModule}
            onUpdateSetting={handleUpdateSetting}
            onUpdateKeybind={handleUpdateKeybind}
            onResetDefaults={handleResetDefaults}
          />
        )}

        {activeTab === 'hud' && (
          <HudEditorView
            elements={activeProfile.hudElements}
            modules={activeProfile.modules}
            hudPresets={state.hudPresets}
            activeHudPreset={state.activeHudPreset}
            onUpdateElement={handleUpdateHudElement}
            onSelectPreset={handleSelectHudPreset}
            onSavePreset={handleSaveHudPreset}
            onResetLayout={handleResetHudLayout}
          />
        )}

        {activeTab === 'performance' && (
          <PerformanceView
            settings={activeProfile.performance}
            onApplyPreset={handleApplyPerfPreset}
            onUpdateSetting={handleUpdatePerfSetting}
          />
        )}

        {activeTab === 'files' && (
          <FilesExportView
            profile={activeProfile}
            accentColor={state.accentColor}
          />
        )}
      </main>

      {/* Quiet minimal footer */}
      <footer className="border-t border-[#181724] py-5">
        <div className="mx-auto flex max-w-[1380px] flex-wrap items-center justify-between gap-2 px-6 text-xs text-[#7D7D96]">
          <span>KOMA CLIENT 1.0 · Minecraft 1.8.9 · Forge 11.15.1.2318</span>
          <span>Saved locally in browser · Export ZIP to build with JDK 8</span>
        </div>
      </footer>

      {toast && (
        <div
          role="status"
          className="fixed bottom-5 right-5 z-40 rounded-lg border border-[#453175] bg-[#151224] px-4 py-2.5 text-xs font-medium text-white shadow-lg"
        >
          {toast}
        </div>
      )}
    </div>
  );
}
