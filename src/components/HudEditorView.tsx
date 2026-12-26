import React, { useEffect, useRef, useState } from 'react';
import {
  Eye,
  EyeOff,
  Grid,
  Lock,
  Plus,
  RotateCcw,
  Save,
  Unlock,
} from 'lucide-react';
import { ARENA_PREVIEW_SRC } from '../data/defaultClient';
import { HudElementConfig, KomaModuleConfig } from '../types/koma';

interface HudEditorViewProps {
  elements: HudElementConfig[];
  modules: KomaModuleConfig[];
  hudPresets: Record<string, HudElementConfig[]>;
  activeHudPreset: string;
  onUpdateElement: (id: string, patch: Partial<HudElementConfig>) => void;
  onSelectPreset: (name: string) => void;
  onSavePreset: (name: string) => void;
  onResetLayout: () => void;
}

export function HudEditorView({
  elements,
  modules,
  hudPresets,
  activeHudPreset,
  onUpdateElement,
  onSelectPreset,
  onSavePreset,
  onResetLayout,
}: HudEditorViewProps) {
  const stageRef = useRef<HTMLDivElement | null>(null);
  const [selectedId, setSelectedId] = useState<string>('keystrokes');
  const [snapToGrid, setSnapToGrid] = useState(true);
  const [bgError, setBgError] = useState(false);
  const [newPresetName, setNewPresetName] = useState('');
  const [showSaveBox, setShowSaveBox] = useState(false);
  const [dragState, setDragState] = useState<{
    id: string;
    offsetX: number;
    offsetY: number;
  } | null>(null);

  // Live playable interaction telemetry inside preview
  const [pressedKeys, setPressedKeys] = useState<Record<string, boolean>>({});
  const leftClicksRef = useRef<number[]>([]);
  const rightClicksRef = useRef<number[]>([]);
  const [leftCps, setLeftCps] = useState(0);
  const [rightCps, setRightCps] = useState(0);
  const [combo, setCombo] = useState(4);
  const [sprintOn, setSprintOn] = useState(true);
  const [previewFps, setPreviewFps] = useState(0);

  // Real browser FPS sampling for the FPS widget preview
  useEffect(() => {
    let frames = 0;
    let last = performance.now();
    let raf = 0;
    const loop = (now: number) => {
      frames++;
      if (now - last >= 500) {
        setPreviewFps(Math.round((frames * 1000) / (now - last)));
        frames = 0;
        last = now;
      }
      raf = requestAnimationFrame(loop);
    };
    raf = requestAnimationFrame(loop);
    return () => cancelAnimationFrame(raf);
  }, []);

  // Rolling 1000ms CPS decay ticker
  useEffect(() => {
    const id = window.setInterval(() => {
      const now = performance.now();
      leftClicksRef.current = leftClicksRef.current.filter((t) => now - t <= 1000);
      rightClicksRef.current = rightClicksRef.current.filter((t) => now - t <= 1000);
      setLeftCps(leftClicksRef.current.length);
      setRightCps(rightClicksRef.current.length);
    }, 100);
    return () => clearInterval(id);
  }, []);

  // Live WASD / Space / R keyboard listener
  useEffect(() => {
    const down = (e: KeyboardEvent) => {
      if (
        e.target instanceof HTMLInputElement ||
        e.target instanceof HTMLTextAreaElement ||
        e.target instanceof HTMLSelectElement
      ) {
        return;
      }
      const key = e.key.toLowerCase();
      if (['w', 'a', 's', 'd', ' '].includes(key)) {
        setPressedKeys((prev) => ({ ...prev, [key]: true }));
      }
      if (key === 'r' && !e.repeat) {
        setSprintOn((s) => !s);
      }
    };
    const up = (e: KeyboardEvent) => {
      const key = e.key.toLowerCase();
      if (['w', 'a', 's', 'd', ' '].includes(key)) {
        setPressedKeys((prev) => ({ ...prev, [key]: false }));
      }
    };
    window.addEventListener('keydown', down);
    window.addEventListener('keyup', up);
    return () => {
      window.removeEventListener('keydown', down);
      window.removeEventListener('keyup', up);
    };
  }, []);

  // Pointer drag handlers
  useEffect(() => {
    if (!dragState) return;
    const onMove = (e: PointerEvent) => {
      const stage = stageRef.current;
      if (!stage) return;
      const rect = stage.getBoundingClientRect();
      let xPct = ((e.clientX - rect.left - dragState.offsetX) / rect.width) * 100;
      let yPct = ((e.clientY - rect.top - dragState.offsetY) / rect.height) * 100;
      if (snapToGrid) {
        xPct = Math.round(xPct * 2) / 2;
        yPct = Math.round(yPct * 2) / 2;
      }
      xPct = Math.max(0, Math.min(94, xPct));
      yPct = Math.max(0, Math.min(94, yPct));
      onUpdateElement(dragState.id, { x: xPct, y: yPct });
    };
    const onUp = () => setDragState(null);
    window.addEventListener('pointermove', onMove);
    window.addEventListener('pointerup', onUp);
    return () => {
      window.removeEventListener('pointermove', onMove);
      window.removeEventListener('pointerup', onUp);
    };
  }, [dragState, snapToGrid, onUpdateElement]);

  const moduleMap = new Map(modules.map((m) => [m.id, m]));
  const selectedEl = elements.find((e) => e.id === selectedId) ?? elements[0];

  const getSettingVal = <T,>(modId: string, settingId: string, fallback: T): T => {
    const mod = moduleMap.get(modId);
    const s = mod?.settings.find((item) => item.id === settingId);
    return s ? (s.value as T) : fallback;
  };

  const handleStageClick = (e: React.MouseEvent) => {
    if (e.button === 0) {
      leftClicksRef.current.push(performance.now());
      setLeftCps(leftClicksRef.current.length);
    }
  };

  const handleStageContextMenu = (e: React.MouseEvent) => {
    e.preventDefault();
    rightClicksRef.current.push(performance.now());
    setRightCps(rightClicksRef.current.length);
  };

  const startDrag = (e: React.PointerEvent, el: HudElementConfig) => {
    e.stopPropagation();
    setSelectedId(el.id);
    if (el.locked) return;
    const target = e.currentTarget as HTMLElement;
    const rect = target.getBoundingClientRect();
    setDragState({
      id: el.id,
      offsetX: e.clientX - rect.left,
      offsetY: e.clientY - rect.top,
    });
  };

  const renderWidgetContent = (el: HudElementConfig) => {
    const crossColor = getSettingVal<string>('custom_crosshair', 'color', '#C084FC');
    const crossStyle = getSettingVal<string>('custom_crosshair', 'style', 'Cross');
    const bossColor = getSettingVal<string>('boss_bar', 'barColor', '#7C3AED');
    const hideNumbers = getSettingVal<boolean>('scoreboard', 'hideNumbers', true);
    const ksAccent = getSettingVal<string>('keystrokes', 'accentColor', '#8B5CF6');
    const showCpsInside = getSettingVal<boolean>('keystrokes', 'showCpsInside', true);

    switch (el.id) {
      case 'fps':
        return (
          <div className="rounded border border-[#3B2F63] bg-[#0B0B12]/90 px-2.5 py-1 font-mono text-xs text-[#ECECF2] tabular-nums whitespace-nowrap">
            {previewFps} <span className="text-[#A855F7]">FPS</span>
          </div>
        );
      case 'cps':
        return (
          <div className="rounded border border-[#3B2F63] bg-[#0B0B12]/90 px-2.5 py-1 font-mono text-xs text-[#ECECF2] tabular-nums whitespace-nowrap">
            {leftCps} | {rightCps} <span className="text-[#A855F7]">CPS</span>
          </div>
        );
      case 'ping':
        return (
          <div className="rounded border border-[#3B2F63] bg-[#0B0B12]/90 px-2.5 py-1 font-mono text-xs text-[#ECECF2] tabular-nums whitespace-nowrap">
            42 <span className="text-[#A855F7]">ms</span>
          </div>
        );
      case 'combo':
        return (
          <div className="rounded border border-[#3B2F63] bg-[#0B0B12]/90 px-2.5 py-1 font-mono text-xs text-[#ECECF2] tabular-nums whitespace-nowrap">
            <span className="text-[#C084FC]">{combo}</span> Combo
          </div>
        );
      case 'coords':
        return (
          <div className="rounded border border-[#332B50] bg-[#0B0B12]/88 px-2.5 py-1.5 font-mono text-[11px] leading-snug text-[#ECECF2] tabular-nums whitespace-nowrap">
            <div>X <span className="text-[#C084FC]">124</span> · Y <span className="text-[#C084FC]">64</span> · Z <span className="text-[#C084FC]">-88</span></div>
            <div className="text-[10px] text-[#9B9BB5]">Plains</div>
          </div>
        );
      case 'keystrokes': {
        const keyCls = (down: boolean) =>
          `flex items-center justify-center rounded border text-[10px] font-mono font-semibold transition-colors ${
            down
              ? 'border-[#C084FC] text-white'
              : 'border-[#332B50] bg-[#0B0B12]/88 text-[#DCDCE8]'
          }`;
        return (
          <div className="w-[104px] space-y-1 select-none">
            <div className="grid grid-cols-3 gap-1">
              <div />
              <div
                className={`${keyCls(Boolean(pressedKeys.w))} h-7`}
                style={pressedKeys.w ? { backgroundColor: ksAccent } : undefined}
              >
                W
              </div>
              <div />
              <div
                className={`${keyCls(Boolean(pressedKeys.a))} h-7`}
                style={pressedKeys.a ? { backgroundColor: ksAccent } : undefined}
              >
                A
              </div>
              <div
                className={`${keyCls(Boolean(pressedKeys.s))} h-7`}
                style={pressedKeys.s ? { backgroundColor: ksAccent } : undefined}
              >
                S
              </div>
              <div
                className={`${keyCls(Boolean(pressedKeys.d))} h-7`}
                style={pressedKeys.d ? { backgroundColor: ksAccent } : undefined}
              >
                D
              </div>
            </div>
            <div className="grid grid-cols-2 gap-1">
              <div
                className={`${keyCls(leftCps > 0)} h-6 tabular-nums`}
                style={leftCps > 0 ? { backgroundColor: ksAccent } : undefined}
              >
                {showCpsInside ? `L ${leftCps}` : 'LMB'}
              </div>
              <div
                className={`${keyCls(rightCps > 0)} h-6 tabular-nums`}
                style={rightCps > 0 ? { backgroundColor: ksAccent } : undefined}
              >
                {showCpsInside ? `R ${rightCps}` : 'RMB'}
              </div>
            </div>
            <div
              className={`${keyCls(Boolean(pressedKeys[' ']))} h-4`}
              style={pressedKeys[' '] ? { backgroundColor: ksAccent } : undefined}
            >
              <span className="h-[2px] w-8 rounded bg-current" />
            </div>
          </div>
        );
      }
      case 'potions':
        return (
          <div className="rounded border border-[#2F2848] bg-[#0B0B12]/86 px-2.5 py-1.5 text-[11px] leading-snug text-[#ECECF2] whitespace-nowrap">
            <div className="flex items-center justify-between gap-4">
              <span className="text-[#C084FC]">Speed II</span>
              <span className="font-mono text-[#A6A6BE] tabular-nums">01:24</span>
            </div>
            <div className="flex items-center justify-between gap-4">
              <span className="text-[#E2C2FF]">Strength I</span>
              <span className="font-mono text-[#A6A6BE] tabular-nums">00:48</span>
            </div>
          </div>
        );
      case 'direction':
        return (
          <div className="flex w-[156px] items-center justify-between rounded border border-[#332B50] bg-[#0B0B12]/88 px-3 py-1 font-mono text-[10px] text-[#9E9EB8] tabular-nums">
            <span>NW</span>
            <span className="font-semibold text-[#C084FC]">N 0°</span>
            <span>NE</span>
          </div>
        );
      case 'bossbar':
        return (
          <div className="w-[240px] text-center">
            <div className="text-[10px] font-medium text-white drop-shadow">
              Arena Boss
            </div>
            <div className="mt-1 h-2 w-full overflow-hidden rounded-full border border-[#332B50] bg-[#0B0B12]/90">
              <div
                className="h-full w-[72%] rounded-full"
                style={{ backgroundColor: bossColor }}
              />
            </div>
          </div>
        );
      case 'scoreboard':
        return (
          <div className="w-[140px] rounded border border-[#2C2642] bg-[#0B0B12]/78 px-2.5 py-1.5 text-[10px] leading-relaxed text-[#ECECF2]">
            <div className="mb-1 text-center font-semibold text-[#C084FC]">
              KOMA ARENA
            </div>
            {[
              ['Mode', 'Duel', 4],
              ['Kills', '12', 3],
              ['Streak', '4', 2],
              ['Ping', '42ms', 1],
            ].map(([k, v, n]) => (
              <div key={String(k)} className="flex items-center justify-between gap-2">
                <span>
                  {k}: <span className="text-[#D4BBF9]">{v}</span>
                </span>
                {!hideNumbers && <span className="font-mono text-[#F87171]">{n}</span>}
              </div>
            ))}
          </div>
        );
      case 'armor':
        return (
          <div className="rounded border border-[#2E2747] bg-[#0B0B12]/88 px-2 py-1.5 font-mono text-[10px] leading-relaxed text-[#ECECF2] tabular-nums whitespace-nowrap">
            <div className="flex justify-between gap-2"><span className="text-[#93C5FD]">Helm</span><span>363</span></div>
            <div className="flex justify-between gap-2"><span className="text-[#93C5FD]">Chest</span><span>528</span></div>
            <div className="flex justify-between gap-2"><span className="text-[#93C5FD]">Legs</span><span>495</span></div>
            <div className="flex justify-between gap-2"><span className="text-[#93C5FD]">Boots</span><span>429</span></div>
          </div>
        );
      case 'status':
        return (
          <div className="rounded border border-[#3B2F63] bg-[#0B0B12]/90 px-2.5 py-1 font-mono text-[11px] text-[#ECECF2] whitespace-nowrap">
            {sprintOn ? '[Sprinting (Toggled)]' : '[Walking]'}
          </div>
        );
      case 'crosshair':
        return (
          <div className="relative flex h-9 w-9 items-center justify-center pointer-events-none">
            {crossStyle === 'Circle' ? (
              <span
                className="h-4 w-4 rounded-full border-2"
                style={{ borderColor: crossColor }}
              />
            ) : (
              <>
                {crossStyle !== 'T-Shape' && crossStyle !== 'Dot' && (
                  <span
                    className="absolute top-1.5 h-2 w-0.5 rounded"
                    style={{ backgroundColor: crossColor }}
                  />
                )}
                {crossStyle !== 'Dot' && (
                  <>
                    <span
                      className="absolute bottom-1.5 h-2 w-0.5 rounded"
                      style={{ backgroundColor: crossColor }}
                    />
                    <span
                      className="absolute left-1.5 h-0.5 w-2 rounded"
                      style={{ backgroundColor: crossColor }}
                    />
                    <span
                      className="absolute right-1.5 h-0.5 w-2 rounded"
                      style={{ backgroundColor: crossColor }}
                    />
                  </>
                )}
                {crossStyle === 'Dot' && (
                  <span
                    className="h-1.5 w-1.5 rounded-full"
                    style={{ backgroundColor: crossColor }}
                  />
                )}
              </>
            )}
          </div>
        );
      case 'hotbar':
        return (
          <div className="flex items-center gap-0.5 rounded border border-[#3B2F63] bg-[#0B0B12]/90 p-0.5">
            {Array.from({ length: 9 }).map((_, idx) => (
              <div
                key={idx}
                className={`flex h-7 w-7 items-center justify-center rounded-sm font-mono text-[10px] ${
                  idx === 0
                    ? 'border border-[#A855F7] bg-[#7C3AED]/30 text-white'
                    : 'bg-[#151520] text-[#7D7D96]'
                }`}
              >
                {idx + 1}
              </div>
            ))}
          </div>
        );
      default:
        return (
          <div className="rounded border border-[#3B2F63] bg-[#0B0B12]/90 px-2.5 py-1 text-xs text-white">
            {el.label}
          </div>
        );
    }
  };

  const handleSavePreset = () => {
    const trimmed = newPresetName.trim();
    if (!trimmed) return;
    onSavePreset(trimmed);
    setNewPresetName('');
    setShowSaveBox(false);
  };

  return (
    <div className="space-y-6">
      {/* Header & Layout Preset Controls */}
      <div className="flex flex-col gap-4 border-b border-[#1E1D2D] pb-5 lg:flex-row lg:items-end lg:justify-between">
        <div>
          <h2 className="font-display text-2xl font-semibold text-white">
            HUD Layout Editor
          </h2>
          <p className="mt-1 text-sm text-[#9B9BB4]">
            Drag components directly on the 16:9 canvas. Press WASD/Space to test Keystrokes, R to toggle sprint, or click the canvas to test live CPS.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2.5">
          <div className="flex items-center gap-1 rounded-lg border border-[#1E1D2D] bg-[#101018] p-1">
            {Object.keys(hudPresets).map((name) => (
              <button
                key={name}
                type="button"
                onClick={() => onSelectPreset(name)}
                className={`rounded-md px-3 py-1.5 text-xs font-medium transition-colors whitespace-nowrap shrink-0 ${
                  activeHudPreset === name
                    ? 'bg-[#7C3AED] text-white'
                    : 'text-[#9F9FB6] hover:text-white'
                }`}
              >
                {name}
              </button>
            ))}
          </div>

          <button
            type="button"
            onClick={() => setSnapToGrid((s) => !s)}
            className={`inline-flex items-center gap-1.5 rounded-lg border px-3 py-2 text-xs font-medium transition-colors whitespace-nowrap ${
              snapToGrid
                ? 'border-[#7C3AED] bg-[#1B1530] text-[#D8B4FE]'
                : 'border-[#2A283C] bg-[#12121B] text-[#A8A8BE]'
            }`}
          >
            <Grid className="h-3.5 w-3.5" />
            <span>Snap Grid</span>
          </button>

          <button
            type="button"
            onClick={() => setShowSaveBox((s) => !s)}
            className="inline-flex items-center gap-1.5 rounded-lg border border-[#2A283C] bg-[#12121B] px-3 py-2 text-xs font-medium text-[#D2D2E4] hover:border-[#7C3AED] whitespace-nowrap"
          >
            <Save className="h-3.5 w-3.5" />
            <span>Save Preset</span>
          </button>

          <button
            type="button"
            onClick={onResetLayout}
            className="inline-flex items-center gap-1.5 rounded-lg border border-[#2A283C] bg-[#12121B] px-3 py-2 text-xs font-medium text-[#A8A8BE] hover:text-white whitespace-nowrap"
          >
            <RotateCcw className="h-3.5 w-3.5" />
            <span>Reset</span>
          </button>
        </div>
      </div>

      {showSaveBox && (
        <div className="flex flex-wrap items-center gap-3 rounded-lg border border-[#2E2747] bg-[#12111C] p-3">
          <input
            type="text"
            value={newPresetName}
            onChange={(e) => setNewPresetName(e.target.value)}
            placeholder="New HUD profile name (e.g. Skywars)"
            className="w-64 rounded-md border border-[#2D2A42] bg-[#0B0B12] px-3 py-1.5 text-xs text-white focus:border-[#7C3AED] focus:outline-none"
          />
          <button
            type="button"
            onClick={handleSavePreset}
            className="inline-flex items-center gap-1.5 rounded-md bg-[#7C3AED] px-3.5 py-1.5 text-xs font-medium text-white hover:bg-[#8B5CF6]"
          >
            <Plus className="h-3.5 w-3.5" />
            <span>Save Layout</span>
          </button>
        </div>
      )}

      {/* Workspace Split: Canvas + Inspector */}
      <div className="grid grid-cols-1 gap-6 xl:grid-cols-12 items-start">
        {/* Interactive 16:9 Canvas */}
        <div className="xl:col-span-9 space-y-3">
          <div
            ref={stageRef}
            onClick={handleStageClick}
            onContextMenu={handleStageContextMenu}
            className="relative aspect-[16/9] w-full overflow-hidden rounded-xl border border-[#2B2642] bg-[#0A0A10] select-none cursor-crosshair"
          >
            {!bgError ? (
              <img
                src={ARENA_PREVIEW_SRC}
                alt="Twilight voxel PvP bridge arena backdrop"
                referrerPolicy="no-referrer"
                onError={() => setBgError(true)}
                draggable={false}
                className="pointer-events-none absolute inset-0 h-full w-full object-cover"
              />
            ) : (
              <div className="absolute inset-0 bg-gradient-to-b from-[#0E0D18] to-[#1A132B]" />
            )}

            {/* Subtle alignment grid when snap is active */}
            {snapToGrid && (
              <div
                className="pointer-events-none absolute inset-0 opacity-20"
                style={{
                  backgroundImage:
                    'linear-gradient(to right, rgba(168,85,247,0.35) 1px, transparent 1px), linear-gradient(to bottom, rgba(168,85,247,0.35) 1px, transparent 1px)',
                  backgroundSize: '10% 10%',
                }}
              />
            )}

            {/* Draggable HUD Elements */}
            {elements.map((el) => {
              if (!el.visible) return null;
              const isSelected = el.id === selectedId;
              return (
                <div
                  key={el.id}
                  onPointerDown={(e) => startDrag(e, el)}
                  onClick={(e) => {
                    e.stopPropagation();
                    setSelectedId(el.id);
                    if (el.id === 'combo') setCombo((c) => c + 1);
                  }}
                  style={{
                    left: `${el.x}%`,
                    top: `${el.y}%`,
                    opacity: el.opacity,
                    transform: `scale(${el.scale})`,
                    transformOrigin: 'top left',
                  }}
                  className={`absolute transition-shadow ${
                    el.locked ? 'cursor-pointer' : 'cursor-grab active:cursor-grabbing'
                  } ${
                    isSelected
                      ? 'ring-2 ring-[#A855F7] ring-offset-2 ring-offset-transparent rounded'
                      : 'hover:ring-1 hover:ring-[#7C3AED]/70 rounded'
                  }`}
                >
                  {renderWidgetContent(el)}
                </div>
              );
            })}
          </div>

          <div className="flex flex-wrap items-center justify-between gap-2 text-xs text-[#9494AC]">
            <span>
              Click canvas for LMB CPS test · Right-click for RMB CPS test · Click Combo widget to increment
            </span>
            <button
              type="button"
              onClick={() => setCombo(0)}
              className="text-[#A855F7] hover:text-[#C084FC] whitespace-nowrap"
            >
              Reset Combo ({combo})
            </button>
          </div>
        </div>

        {/* Right Element Inspector */}
        <div className="xl:col-span-3 space-y-5">
          {selectedEl && (
            <div className="rounded-xl border border-[#252238] bg-[#101018] p-4 space-y-4">
              <div className="flex items-center justify-between border-b border-[#1E1D2D] pb-3">
                <div>
                  <p className="text-xs text-[#A855F7]">Selected Widget</p>
                  <h3 className="font-display text-base font-semibold text-white">
                    {selectedEl.label}
                  </h3>
                </div>
                <button
                  type="button"
                  onClick={() =>
                    onUpdateElement(selectedEl.id, { locked: !selectedEl.locked })
                  }
                  title={selectedEl.locked ? 'Unlock position' : 'Lock position'}
                  className="rounded-md border border-[#2A283C] bg-[#151520] p-1.5 text-[#C4C4DA] hover:border-[#7C3AED]"
                >
                  {selectedEl.locked ? (
                    <Lock className="h-3.5 w-3.5 text-[#C084FC]" />
                  ) : (
                    <Unlock className="h-3.5 w-3.5" />
                  )}
                </button>
              </div>

              <div className="grid grid-cols-2 gap-3 text-xs">
                <div>
                  <span className="text-[#8E8EA8]">X Position</span>
                  <div className="mt-1 font-mono text-white tabular-nums">
                    {selectedEl.x.toFixed(1)}%
                  </div>
                </div>
                <div>
                  <span className="text-[#8E8EA8]">Y Position</span>
                  <div className="mt-1 font-mono text-white tabular-nums">
                    {selectedEl.y.toFixed(1)}%
                  </div>
                </div>
              </div>

              <div className="space-y-1.5">
                <div className="flex justify-between text-xs">
                  <span className="text-[#B6B6CC]">Scale</span>
                  <span className="font-mono text-white tabular-nums">
                    {selectedEl.scale.toFixed(2)}×
                  </span>
                </div>
                <input
                  type="range"
                  min={0.6}
                  max={1.6}
                  step={0.05}
                  value={selectedEl.scale}
                  onChange={(e) =>
                    onUpdateElement(selectedEl.id, {
                      scale: Number(e.target.value),
                    })
                  }
                  className="koma-slider w-full"
                />
              </div>

              <div className="space-y-1.5">
                <div className="flex justify-between text-xs">
                  <span className="text-[#B6B6CC]">Opacity</span>
                  <span className="font-mono text-white tabular-nums">
                    {Math.round(selectedEl.opacity * 100)}%
                  </span>
                </div>
                <input
                  type="range"
                  min={0.2}
                  max={1}
                  step={0.02}
                  value={selectedEl.opacity}
                  onChange={(e) =>
                    onUpdateElement(selectedEl.id, {
                      opacity: Number(e.target.value),
                    })
                  }
                  className="koma-slider w-full"
                />
              </div>
            </div>
          )}

          {/* Component visibility list */}
          <div className="rounded-xl border border-[#222032] bg-[#101018] p-4">
            <h3 className="text-xs font-semibold text-[#D6D6E6] mb-3">
              HUD Components
            </h3>
            <div className="max-h-[310px] space-y-1 overflow-y-auto pr-1">
              {elements.map((el) => {
                const active = el.id === selectedId;
                return (
                  <div
                    key={el.id}
                    onClick={() => setSelectedId(el.id)}
                    role="button"
                    tabIndex={0}
                    onKeyDown={(e) => {
                      if (e.key === 'Enter' || e.key === ' ') {
                        e.preventDefault();
                        setSelectedId(el.id);
                      }
                    }}
                    className={`flex items-center justify-between rounded-md px-2.5 py-1.5 text-xs transition-colors cursor-pointer ${
                      active
                        ? 'bg-[#1D1635] text-white'
                        : 'text-[#A2A2BC] hover:bg-[#171622] hover:text-white'
                    }`}
                  >
                    <span className="truncate">{el.label}</span>
                    <button
                      type="button"
                      onClick={(e) => {
                        e.stopPropagation();
                        onUpdateElement(el.id, { visible: !el.visible });
                      }}
                      aria-label={`Toggle ${el.label} visibility`}
                      className="p-0.5 text-[#9090AA] hover:text-[#C084FC]"
                    >
                      {el.visible ? (
                        <Eye className="h-3.5 w-3.5 text-[#A855F7]" />
                      ) : (
                        <EyeOff className="h-3.5 w-3.5" />
                      )}
                    </button>
                  </div>
                );
              })}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
