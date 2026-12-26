import { useMemo, useState } from 'react';
import { RotateCcw, Search, Sliders } from 'lucide-react';
import { MODULE_CATEGORIES } from '../data/defaultClient';
import {
  KomaModuleConfig,
  ModuleCategory,
  ModuleSetting,
} from '../types/koma';

interface ClickGuiViewProps {
  modules: KomaModuleConfig[];
  onToggleModule: (moduleId: string) => void;
  onUpdateSetting: (
    moduleId: string,
    settingId: string,
    value: boolean | number | string
  ) => void;
  onUpdateKeybind: (moduleId: string, keybind: string) => void;
  onResetDefaults: () => void;
}

const KEYBIND_OPTIONS = ['NONE', 'R', 'V', 'C', 'G', 'F', 'B', 'X', 'Z', 'LSHIFT', 'LCTRL'];

export function ClickGuiView({
  modules,
  onToggleModule,
  onUpdateSetting,
  onUpdateKeybind,
  onResetDefaults,
}: ClickGuiViewProps) {
  const [selectedCategory, setSelectedCategory] = useState<'All' | ModuleCategory>('All');
  const [query, setQuery] = useState('');
  const [selectedModuleId, setSelectedModuleId] = useState<string>(modules[0]?.id ?? '');

  const filteredModules = useMemo(() => {
    const q = query.trim().toLowerCase();
    return modules.filter((m) => {
      const catMatch = selectedCategory === 'All' || m.category === selectedCategory;
      const textMatch =
        !q ||
        m.name.toLowerCase().includes(q) ||
        m.description.toLowerCase().includes(q) ||
        m.category.toLowerCase().includes(q);
      return catMatch && textMatch;
    });
  }, [modules, selectedCategory, query]);

  const activeModule =
    modules.find((m) => m.id === selectedModuleId) ?? filteredModules[0] ?? null;

  const renderSettingControl = (mod: KomaModuleConfig, setting: ModuleSetting) => {
    if (setting.type === 'boolean') {
      const checked = Boolean(setting.value);
      return (
        <button
          type="button"
          role="switch"
          aria-checked={checked}
          onClick={() => onUpdateSetting(mod.id, setting.id, !checked)}
          className={`relative h-5 w-9 shrink-0 rounded-full transition-colors duration-150 ${
            checked ? 'bg-[#7C3AED]' : 'bg-[#262636]'
          }`}
        >
          <span
            className={`absolute top-0.5 left-0.5 h-4 w-4 rounded-full bg-white transition-transform duration-150 ${
              checked ? 'translate-x-4' : 'translate-x-0'
            }`}
          />
        </button>
      );
    }

    if (setting.type === 'number') {
      const numVal = Number(setting.value);
      return (
        <div className="flex w-44 items-center gap-3">
          <input
            type="range"
            min={setting.min ?? 0}
            max={setting.max ?? 100}
            step={setting.step ?? 1}
            value={numVal}
            onChange={(e) =>
              onUpdateSetting(mod.id, setting.id, Number(e.target.value))
            }
            className="koma-slider w-full"
          />
          <span className="w-12 text-right font-mono text-xs text-[#C8C8DC] tabular-nums">
            {numVal}
            {setting.unit ?? ''}
          </span>
        </div>
      );
    }

    if (setting.type === 'select') {
      return (
        <select
          value={String(setting.value)}
          onChange={(e) => onUpdateSetting(mod.id, setting.id, e.target.value)}
          className="rounded-md border border-[#2A283D] bg-[#0F0F17] px-2.5 py-1 text-xs text-[#ECECF2] focus:border-[#7C3AED] focus:outline-none"
        >
          {(setting.options ?? []).map((opt) => (
            <option key={opt} value={opt}>
              {opt}
            </option>
          ))}
        </select>
      );
    }

    if (setting.type === 'color') {
      return (
        <div className="flex items-center gap-2">
          <input
            type="color"
            value={String(setting.value)}
            onChange={(e) => onUpdateSetting(mod.id, setting.id, e.target.value)}
            className="h-6 w-8 cursor-pointer rounded border border-[#2C2A3F] bg-transparent p-0"
          />
          <span className="font-mono text-xs text-[#B6B6CC] uppercase">
            {String(setting.value)}
          </span>
        </div>
      );
    }

    return null;
  };

  return (
    <div className="space-y-6">
      {/* Header & Search Controls */}
      <div className="flex flex-col gap-4 border-b border-[#1E1D2D] pb-5 lg:flex-row lg:items-end lg:justify-between">
        <div>
          <h2 className="font-display text-2xl font-semibold text-white">
            KOMA Click GUI
          </h2>
          <p className="mt-1 text-sm text-[#9B9BB4]">
            Configure all 21 modular Forge 1.8.9 PvP features. Changes persist automatically and sync directly into your exported JSON profile.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-3">
          <div className="relative">
            <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-[#7B7B94]" />
            <input
              type="text"
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              placeholder="Search modules..."
              className="w-60 rounded-lg border border-[#262538] bg-[#101018] py-2 pl-9 pr-3 text-sm text-[#ECECF2] placeholder:text-[#6E6E88] focus:border-[#7C3AED] focus:outline-none"
            />
          </div>
          <button
            type="button"
            onClick={onResetDefaults}
            className="inline-flex items-center gap-2 rounded-lg border border-[#2A283C] bg-[#13131D] px-3.5 py-2 text-xs font-medium text-[#C8C8DA] transition-colors hover:border-[#7C3AED] hover:text-white whitespace-nowrap shrink-0"
          >
            <RotateCcw className="h-3.5 w-3.5" />
            <span>Restore Defaults</span>
          </button>
        </div>
      </div>

      {/* Category Filter Segmented Control */}
      <div className="flex flex-wrap items-center gap-1 rounded-lg bg-[#101018] p-1 w-fit border border-[#1E1D2D]">
        {(['All', ...MODULE_CATEGORIES] as const).map((cat) => {
          const active = selectedCategory === cat;
          const count =
            cat === 'All'
              ? modules.length
              : modules.filter((m) => m.category === cat).length;
          return (
            <button
              key={cat}
              type="button"
              onClick={() => setSelectedCategory(cat)}
              className={`rounded-md px-3 py-1.5 text-xs font-medium transition-colors whitespace-nowrap shrink-0 ${
                active
                  ? 'bg-[#7C3AED] text-white'
                  : 'text-[#9F9FB6] hover:text-[#ECECF2]'
              }`}
            >
              {cat} <span className="opacity-70 tabular-nums">{count}</span>
            </button>
          );
        })}
      </div>

      {/* Split Grid: Module Catalog + Inspector Drawer */}
      <div className="grid grid-cols-1 gap-6 lg:grid-cols-12 items-start">
        {/* Left: Module list */}
        <div className="lg:col-span-7 xl:col-span-8">
          {filteredModules.length === 0 ? (
            <div className="rounded-xl border border-[#222032] bg-[#0E0E15] px-6 py-12 text-center">
              <p className="text-sm text-[#A8A8BF]">
                No modules match &ldquo;{query}&rdquo; in {selectedCategory}.
              </p>
              <button
                type="button"
                onClick={() => {
                  setQuery('');
                  setSelectedCategory('All');
                }}
                className="mt-3 text-xs font-medium text-[#A855F7] hover:text-[#C084FC]"
              >
                Clear filters
              </button>
            </div>
          ) : (
            <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
              {filteredModules.map((mod) => {
                const isSelected = activeModule?.id === mod.id;
                return (
                  <div
                    key={mod.id}
                    onClick={() => setSelectedModuleId(mod.id)}
                    role="button"
                    tabIndex={0}
                    onKeyDown={(e) => {
                      if (e.key === 'Enter' || e.key === ' ') {
                        e.preventDefault();
                        setSelectedModuleId(mod.id);
                      }
                    }}
                    className={`group flex flex-col justify-between rounded-xl border p-4 transition-all duration-150 cursor-pointer ${
                      isSelected
                        ? 'border-[#7C3AED] bg-[#161326]'
                        : 'border-[#201F2E] bg-[#101018] hover:border-[#342E52]'
                    }`}
                  >
                    <div className="flex items-start justify-between gap-3">
                      <div className="min-w-0">
                        <p className="text-xs text-[#8D8DA8]">
                          {mod.category}
                          {mod.keybind !== 'NONE' && (
                            <>
                              <span aria-hidden="true"> · </span>
                              <span className="font-mono text-[#BFA1F7]">
                                [{mod.keybind}]
                              </span>
                            </>
                          )}
                        </p>
                        <h3 className="mt-1 font-display text-base font-semibold text-white truncate">
                          {mod.name}
                        </h3>
                      </div>

                      <button
                        type="button"
                        role="switch"
                        aria-checked={mod.enabled}
                        aria-label={`Toggle ${mod.name}`}
                        onClick={(e) => {
                          e.stopPropagation();
                          onToggleModule(mod.id);
                        }}
                        className={`relative mt-1 h-5 w-9 shrink-0 rounded-full transition-colors duration-150 ${
                          mod.enabled ? 'bg-[#7C3AED]' : 'bg-[#262636]'
                        }`}
                      >
                        <span
                          className={`absolute top-0.5 left-0.5 h-4 w-4 rounded-full bg-white transition-transform duration-150 ${
                            mod.enabled ? 'translate-x-4' : 'translate-x-0'
                          }`}
                        />
                      </button>
                    </div>

                    <p className="mt-2.5 text-xs leading-relaxed text-[#9C9CB5]">
                      {mod.description}
                    </p>

                    <div className="mt-3 flex items-center justify-between border-t border-[#1D1C2B] pt-2.5 text-xs">
                      <span className="font-mono text-[#7C7C96] truncate">
                        {mod.className}.java
                      </span>
                      <span
                        className={`font-medium shrink-0 ${
                          mod.enabled ? 'text-[#C084FC]' : 'text-[#73738D]'
                        }`}
                      >
                        {mod.enabled ? 'Enabled' : 'Disabled'}
                      </span>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </div>

        {/* Right: Settings Panel */}
        <div className="lg:col-span-5 xl:col-span-4 lg:sticky lg:top-6">
          {activeModule ? (
            <div className="rounded-xl border border-[#252238] bg-[#101018] p-5">
              <div className="flex items-start justify-between gap-3 border-b border-[#1E1D2D] pb-4">
                <div>
                  <p className="text-xs text-[#A855F7]">
                    {activeModule.category} · {activeModule.settings.length} settings
                  </p>
                  <h3 className="mt-1 font-display text-xl font-semibold text-white">
                    {activeModule.name}
                  </h3>
                </div>
                <button
                  type="button"
                  onClick={() => onToggleModule(activeModule.id)}
                  className={`rounded-md px-3 py-1.5 text-xs font-medium transition-colors whitespace-nowrap shrink-0 ${
                    activeModule.enabled
                      ? 'bg-[#7C3AED] text-white hover:bg-[#8B5CF6]'
                      : 'border border-[#2E2C42] bg-[#161622] text-[#B8B8CE] hover:text-white'
                  }`}
                >
                  {activeModule.enabled ? 'Enabled' : 'Disabled'}
                </button>
              </div>

              <p className="mt-4 text-xs leading-relaxed text-[#A4A4BD]">
                {activeModule.description}
              </p>

              {/* Keybind row */}
              <div className="mt-5 flex items-center justify-between border-t border-[#1D1C2B] pt-4">
                <span className="text-xs font-medium text-[#D8D8E8]">Keybind</span>
                <select
                  value={activeModule.keybind}
                  onChange={(e) => onUpdateKeybind(activeModule.id, e.target.value)}
                  className="rounded-md border border-[#2A283D] bg-[#0F0F17] px-2.5 py-1 font-mono text-xs text-[#C084FC] focus:border-[#7C3AED] focus:outline-none"
                >
                  {KEYBIND_OPTIONS.map((k) => (
                    <option key={k} value={k}>
                      {k}
                    </option>
                  ))}
                </select>
              </div>

              {/* Dynamic settings */}
              <div className="mt-4 divide-y divide-[#1C1B29]">
                {activeModule.settings.map((setting) => (
                  <div
                    key={setting.id}
                    className="flex items-center justify-between gap-4 py-3.5"
                  >
                    <span className="text-xs text-[#DCDCE8]">{setting.label}</span>
                    {renderSettingControl(activeModule, setting)}
                  </div>
                ))}
              </div>

              {/* Forge implementation note */}
              <div className="mt-4 rounded-lg bg-[#0B0B12] p-3.5 border border-[#1E1C2D]">
                <div className="flex items-center gap-1.5 text-xs font-medium text-[#C084FC]">
                  <Sliders className="h-3.5 w-3.5" />
                  <span>Forge 1.8.9 Implementation</span>
                </div>
                <p className="mt-1.5 text-xs leading-relaxed text-[#9292AA]">
                  {activeModule.implementationNote}
                </p>
              </div>
            </div>
          ) : null}
        </div>
      </div>
    </div>
  );
}
