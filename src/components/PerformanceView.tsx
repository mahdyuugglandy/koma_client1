import { useEffect, useRef, useState } from 'react';
import {
  FORGE_VERSION,
  JAVA_VERSION,
  MC_VERSION,
  PERFORMANCE_PRESETS,
} from '../data/defaultClient';
import { PerformancePresetId, PerformanceSettings } from '../types/koma';

interface PerformanceViewProps {
  settings: PerformanceSettings;
  onApplyPreset: (preset: Exclude<PerformancePresetId, 'CUSTOM'>) => void;
  onUpdateSetting: <K extends keyof PerformanceSettings>(
    key: K,
    value: PerformanceSettings[K]
  ) => void;
}

interface SystemInfo {
  cpuCores: string;
  gpuRenderer: string;
  osPlatform: string;
  jsHeapMb: string;
}

function detectGpuRenderer(): string {
  try {
    const canvas = document.createElement('canvas');
    const gl =
      canvas.getContext('webgl') || canvas.getContext('experimental-webgl');
    if (!gl) return 'Unavailable in browser';
    const webgl = gl as WebGLRenderingContext;
    const ext = webgl.getExtension('WEBGL_debug_renderer_info');
    if (ext) {
      const renderer = webgl.getParameter(ext.UNMASKED_RENDERER_WEBGL);
      if (typeof renderer === 'string' && renderer.trim()) return renderer;
    }
    return String(webgl.getParameter(webgl.RENDERER) || 'WebGL Renderer');
  } catch {
    return 'Unavailable in browser';
  }
}

export function PerformanceView({
  settings,
  onApplyPreset,
  onUpdateSetting,
}: PerformanceViewProps) {
  const graphRef = useRef<HTMLCanvasElement | null>(null);
  const [liveFps, setLiveFps] = useState(0);
  const [avgFrameMs, setAvgFrameMs] = useState(0);
  const [sysInfo, setSysInfo] = useState<SystemInfo>({
    cpuCores:
      typeof navigator !== 'undefined' && navigator.hardwareConcurrency
        ? `${navigator.hardwareConcurrency} logical threads`
        : 'Unavailable',
    gpuRenderer: 'Detecting...',
    osPlatform:
      typeof navigator !== 'undefined'
        ? navigator.platform || 'Unknown OS'
        : 'Unknown OS',
    jsHeapMb: 'Browser restricted',
  });

  useEffect(() => {
    setSysInfo((prev) => ({
      ...prev,
      gpuRenderer: detectGpuRenderer(),
    }));
  }, []);

  // Real browser requestAnimationFrame frame-time ring buffer (zero-allocation)
  useEffect(() => {
    const capacity = 120;
    const samples = new Float32Array(capacity);
    let head = 0;
    let lastTime = performance.now();
    let lastReport = lastTime;
    let frames = 0;
    let rafId = 0;

    const tick = (now: number) => {
      const dt = Math.min(80, Math.max(0, now - lastTime));
      lastTime = now;
      samples[head] = dt;
      head = (head + 1) % capacity;
      frames++;

      if (now - lastReport >= 400) {
        setLiveFps(Math.round((frames * 1000) / (now - lastReport)));
        let sum = 0;
        let count = 0;
        for (let i = 0; i < capacity; i++) {
          if (samples[i] > 0) {
            sum += samples[i];
            count++;
          }
        }
        setAvgFrameMs(count ? sum / count : 0);

        const perfMem = (
          performance as Performance & {
            memory?: { usedJSHeapSize: number; jsHeapSizeLimit: number };
          }
        ).memory;
        if (perfMem) {
          const used = Math.round(perfMem.usedJSHeapSize / (1024 * 1024));
          const limit = Math.round(perfMem.jsHeapSizeLimit / (1024 * 1024));
          setSysInfo((prev) => ({ ...prev, jsHeapMb: `${used} / ${limit} MB` }));
        }

        frames = 0;
        lastReport = now;
      }

      const canvas = graphRef.current;
      if (canvas) {
        const ctx = canvas.getContext('2d');
        if (ctx) {
          const w = canvas.width;
          const h = canvas.height;
          ctx.clearRect(0, 0, w, h);

          // 16.6ms (60 FPS) reference line
          const refY = h - (16.6 / 50) * h;
          ctx.strokeStyle = 'rgba(148, 163, 184, 0.22)';
          ctx.setLineDash([4, 4]);
          ctx.beginPath();
          ctx.moveTo(0, refY);
          ctx.lineTo(w, refY);
          ctx.stroke();
          ctx.setLineDash([]);

          ctx.strokeStyle = '#A855F7';
          ctx.lineWidth = 2;
          ctx.beginPath();
          for (let i = 0; i < capacity; i++) {
            const idx = (head + i) % capacity;
            const ms = samples[idx];
            const x = (i / (capacity - 1)) * w;
            const y = h - Math.min(1, ms / 50) * (h - 8) - 4;
            if (i === 0) ctx.moveTo(x, y);
            else ctx.lineTo(x, y);
          }
          ctx.stroke();
        }
      }

      rafId = requestAnimationFrame(tick);
    };

    rafId = requestAnimationFrame(tick);
    return () => cancelAnimationFrame(rafId);
  }, []);

  const ToggleRow = ({
    label,
    desc,
    checked,
    onChange,
  }: {
    label: string;
    desc: string;
    checked: boolean;
    onChange: (next: boolean) => void;
  }) => (
    <div className="flex items-center justify-between gap-4 py-3.5 border-b border-[#1C1B29]">
      <div>
        <div className="text-sm text-[#ECECF2]">{label}</div>
        <div className="text-xs text-[#8E8EA8]">{desc}</div>
      </div>
      <button
        type="button"
        role="switch"
        aria-checked={checked}
        onClick={() => onChange(!checked)}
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
    </div>
  );

  return (
    <div className="space-y-8">
      {/* Title & Preset Selector */}
      <div className="flex flex-col gap-4 border-b border-[#1E1D2D] pb-5 lg:flex-row lg:items-end lg:justify-between">
        <div>
          <h2 className="font-display text-2xl font-semibold text-white">
            Performance &amp; System Dashboard
          </h2>
          <p className="mt-1 text-sm text-[#9B9BB4]">
            Tune conservative, stability-first Minecraft 1.8.9 rendering options and inspect real measured browser frame timing alongside target Java 8 specs.
          </p>
        </div>

        <div className="flex items-center gap-1 rounded-lg border border-[#1E1D2D] bg-[#101018] p-1 w-fit">
          {(['LOW', 'MEDIUM', 'HIGH'] as const).map((id) => {
            const active = settings.preset === id;
            return (
              <button
                key={id}
                type="button"
                onClick={() => onApplyPreset(id)}
                className={`rounded-md px-3.5 py-1.5 text-xs font-medium transition-colors whitespace-nowrap shrink-0 ${
                  active
                    ? 'bg-[#7C3AED] text-white'
                    : 'text-[#9F9FB6] hover:text-white'
                }`}
              >
                {id}
              </button>
            );
          })}
          {settings.preset === 'CUSTOM' && (
            <span className="rounded-md bg-[#2A1E47] px-3.5 py-1.5 text-xs font-medium text-[#D8B4FE] whitespace-nowrap shrink-0">
              CUSTOM
            </span>
          )}
        </div>
      </div>

      {/* Live Measured Metrics + Frame Time Graph */}
      <div className="grid grid-cols-1 gap-6 lg:grid-cols-12">
        <div className="lg:col-span-8 rounded-xl border border-[#222032] bg-[#0F0F16] p-5">
          <div className="flex flex-wrap items-baseline justify-between gap-4 mb-4">
            <div>
              <h3 className="font-display text-base font-semibold text-white">
                Browser Frame-Time Monitor (Live)
              </h3>
              <p className="text-xs text-[#8D8DA8]">
                Measured directly via requestAnimationFrame ring buffer · dashed line marks 16.6 ms (60 FPS)
              </p>
            </div>
            <div className="flex items-baseline gap-6 tabular-nums">
              <div>
                <span className="font-mono text-2xl font-semibold text-white">
                  {liveFps}
                </span>
                <span className="ml-1 text-xs text-[#A855F7]">FPS</span>
              </div>
              <div>
                <span className="font-mono text-2xl font-semibold text-white">
                  {avgFrameMs.toFixed(1)}
                </span>
                <span className="ml-1 text-xs text-[#9C9CB5]">ms</span>
              </div>
            </div>
          </div>

          <canvas
            ref={graphRef}
            width={720}
            height={160}
            className="h-40 w-full rounded-lg bg-[#09090D] border border-[#1B1A28]"
          />

          <p className="mt-3 text-xs text-[#8E8EA8]">
            Honesty note: These live metrics reflect your browser viewport, not Minecraft 1.8.9. In-game FPS, frame time, and OpenGL renderer are reported by <span className="font-mono text-[#BFA1F7]">PerformanceDashboardOverlay.java</span> after building locally.
          </p>
        </div>

        {/* System Information Panel */}
        <div className="lg:col-span-4 rounded-xl border border-[#222032] bg-[#0F0F16] p-5">
          <h3 className="font-display text-base font-semibold text-white mb-4">
            System &amp; Target Info
          </h3>
          <dl className="divide-y divide-[#1C1B29] text-xs">
            <div className="flex justify-between gap-3 py-2.5">
              <dt className="text-[#8E8EA8]">Minecraft</dt>
              <dd className="font-mono text-white tabular-nums">{MC_VERSION}</dd>
            </div>
            <div className="flex justify-between gap-3 py-2.5">
              <dt className="text-[#8E8EA8]">Forge</dt>
              <dd className="font-mono text-white tabular-nums">{FORGE_VERSION}</dd>
            </div>
            <div className="flex justify-between gap-3 py-2.5">
              <dt className="text-[#8E8EA8]">Target Runtime</dt>
              <dd className="text-right font-mono text-white">{JAVA_VERSION}</dd>
            </div>
            <div className="flex justify-between gap-3 py-2.5">
              <dt className="text-[#8E8EA8]">JS Heap (Browser)</dt>
              <dd className="font-mono text-white tabular-nums">{sysInfo.jsHeapMb}</dd>
            </div>
            <div className="flex justify-between gap-3 py-2.5">
              <dt className="text-[#8E8EA8]">CPU</dt>
              <dd className="font-mono text-white tabular-nums">{sysInfo.cpuCores}</dd>
            </div>
            <div className="flex justify-between gap-3 py-2.5">
              <dt className="text-[#8E8EA8]">Platform</dt>
              <dd className="text-right font-mono text-white">{sysInfo.osPlatform}</dd>
            </div>
            <div className="py-2.5">
              <dt className="text-[#8E8EA8]">GPU (WebGL Renderer)</dt>
              <dd className="mt-1 font-mono text-[11px] leading-snug text-[#D6D6E8] break-words">
                {sysInfo.gpuRenderer}
              </dd>
            </div>
          </dl>
        </div>
      </div>

      {/* Rendering & Memory Tuning Controls */}
      <div className="grid grid-cols-1 gap-8 lg:grid-cols-2 border-t border-[#1E1D2D] pt-6">
        <div className="space-y-5">
          <h3 className="font-display text-lg font-semibold text-white">
            Chunk, Frame &amp; Quality Sliders
          </h3>

          <div className="space-y-1.5">
            <div className="flex justify-between text-xs">
              <span className="text-[#DCDCE8]">Render Distance</span>
              <span className="font-mono text-[#C084FC] tabular-nums">
                {settings.renderDistance} chunks
              </span>
            </div>
            <input
              type="range"
              min={2}
              max={32}
              step={1}
              value={settings.renderDistance}
              onChange={(e) =>
                onUpdateSetting('renderDistance', Number(e.target.value))
              }
              className="koma-slider w-full"
            />
          </div>

          <div className="space-y-1.5">
            <div className="flex justify-between text-xs">
              <span className="text-[#DCDCE8]">Max FPS Cap</span>
              <span className="font-mono text-[#C084FC] tabular-nums">
                {settings.maxFps >= 260 ? 'Unlimited' : `${settings.maxFps} FPS`}
              </span>
            </div>
            <input
              type="range"
              min={30}
              max={260}
              step={10}
              value={settings.maxFps}
              onChange={(e) => onUpdateSetting('maxFps', Number(e.target.value))}
              className="koma-slider w-full"
            />
          </div>

          <div className="space-y-1.5">
            <div className="flex justify-between text-xs">
              <span className="text-[#DCDCE8]">Entity Render Distance</span>
              <span className="font-mono text-[#C084FC] tabular-nums">
                {settings.entityRenderDistance}%
              </span>
            </div>
            <input
              type="range"
              min={25}
              max={100}
              step={5}
              value={settings.entityRenderDistance}
              onChange={(e) =>
                onUpdateSetting('entityRenderDistance', Number(e.target.value))
              }
              className="koma-slider w-full"
            />
          </div>

          <div className="grid grid-cols-2 gap-4 pt-2">
            <div>
              <label htmlFor="perf-particles" className="text-xs text-[#A8A8BE]">
                Particles
              </label>
              <select
                id="perf-particles"
                value={settings.particles}
                onChange={(e) =>
                  onUpdateSetting(
                    'particles',
                    e.target.value as PerformanceSettings['particles']
                  )
                }
                className="mt-1.5 w-full rounded-md border border-[#2A283D] bg-[#0F0F17] px-3 py-2 text-xs text-white focus:border-[#7C3AED] focus:outline-none"
              >
                <option value="All">All</option>
                <option value="Decreased">Decreased</option>
                <option value="Minimal">Minimal</option>
              </select>
            </div>
            <div>
              <label htmlFor="perf-lighting" className="text-xs text-[#A8A8BE]">
                Smooth Lighting
              </label>
              <select
                id="perf-lighting"
                value={settings.smoothLighting}
                onChange={(e) =>
                  onUpdateSetting(
                    'smoothLighting',
                    e.target.value as PerformanceSettings['smoothLighting']
                  )
                }
                className="mt-1.5 w-full rounded-md border border-[#2A283D] bg-[#0F0F17] px-3 py-2 text-xs text-white focus:border-[#7C3AED] focus:outline-none"
              >
                <option value="Off">Off</option>
                <option value="Minimum">Minimum</option>
                <option value="Maximum">Maximum</option>
              </select>
            </div>
            <div>
              <label htmlFor="perf-anim" className="text-xs text-[#A8A8BE]">
                Animation Throttling
              </label>
              <select
                id="perf-anim"
                value={settings.animationThrottling}
                onChange={(e) =>
                  onUpdateSetting(
                    'animationThrottling',
                    e.target.value as PerformanceSettings['animationThrottling']
                  )
                }
                className="mt-1.5 w-full rounded-md border border-[#2A283D] bg-[#0F0F17] px-3 py-2 text-xs text-white focus:border-[#7C3AED] focus:outline-none"
              >
                <option value="Off">Off</option>
                <option value="Moderate">Moderate</option>
                <option value="Aggressive">Aggressive</option>
              </select>
            </div>
            <div>
              <label htmlFor="perf-chunks" className="text-xs text-[#A8A8BE]">
                Chunk Updates / Frame
              </label>
              <select
                id="perf-chunks"
                value={settings.chunkUpdatesPerFrame}
                onChange={(e) =>
                  onUpdateSetting('chunkUpdatesPerFrame', Number(e.target.value))
                }
                className="mt-1.5 w-full rounded-md border border-[#2A283D] bg-[#0F0F17] px-3 py-2 text-xs text-white focus:border-[#7C3AED] focus:outline-none"
              >
                {[1, 2, 3, 4, 5].map((n) => (
                  <option key={n} value={n}>
                    {n}
                  </option>
                ))}
              </select>
            </div>
          </div>
        </div>

        <div>
          <h3 className="font-display text-lg font-semibold text-white mb-2">
            Engine Optimizations
          </h3>
          <ToggleRow
            label="Use VBOs (Vertex Buffer Objects)"
            desc="Reduces CPU-to-GPU draw overhead on modern OpenGL drivers."
            checked={settings.useVbos}
            onChange={(v) => onUpdateSetting('useVbos', v)}
          />
          <ToggleRow
            label="Fast Graphics Mode"
            desc="Simplifies leaf translucency and vignette rendering."
            checked={settings.fastGraphics}
            onChange={(v) => onUpdateSetting('fastGraphics', v)}
          />
          <ToggleRow
            label="Entity Shadows"
            desc="Disabling saves alpha-blended shadow quads in dense PvP lobbies."
            checked={settings.entityShadows}
            onChange={(v) => onUpdateSetting('entityShadows', v)}
          />
          <ToggleRow
            label="Tile Entity Distance Culling"
            desc="Skips distant chests, signs, and skulls beyond active combat range."
            checked={settings.tileEntityCulling}
            onChange={(v) => onUpdateSetting('tileEntityCulling', v)}
          />
          <ToggleRow
            label="Zero-Allocation HUD Ring Buffers"
            desc="Uses fixed primitive arrays for CPS and frame-time to prevent GC spikes."
            checked={settings.hudZeroAllocBuffer}
            onChange={(v) => onUpdateSetting('hudZeroAllocBuffer', v)}
          />
          <ToggleRow
            label="Smooth GUI & Menu Animations"
            desc="Disabling lowers idle CPU usage on older integrated GPUs."
            checked={settings.guiAnimations}
            onChange={(v) => onUpdateSetting('guiAnimations', v)}
          />
        </div>
      </div>

      {/* Preset Comparison Table */}
      <div className="border-t border-[#1E1D2D] pt-6">
        <h3 className="font-display text-base font-semibold text-white mb-3">
          Preset Comparison Matrix
        </h3>
        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead>
              <tr className="border-b border-[#222032] text-[#8E8EA8]">
                <th className="py-2.5 pr-4 font-medium">Setting</th>
                <th className="py-2.5 px-4 font-medium">LOW</th>
                <th className="py-2.5 px-4 font-medium">MEDIUM</th>
                <th className="py-2.5 px-4 font-medium">HIGH</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#1A1926] tabular-nums">
              <tr>
                <td className="py-2.5 pr-4 text-[#D6D6E8]">Render Distance</td>
                <td className="py-2.5 px-4 font-mono">{PERFORMANCE_PRESETS.LOW.renderDistance} ch</td>
                <td className="py-2.5 px-4 font-mono">{PERFORMANCE_PRESETS.MEDIUM.renderDistance} ch</td>
                <td className="py-2.5 px-4 font-mono">{PERFORMANCE_PRESETS.HIGH.renderDistance} ch</td>
              </tr>
              <tr>
                <td className="py-2.5 pr-4 text-[#D6D6E8]">Particles</td>
                <td className="py-2.5 px-4">{PERFORMANCE_PRESETS.LOW.particles}</td>
                <td className="py-2.5 px-4">{PERFORMANCE_PRESETS.MEDIUM.particles}</td>
                <td className="py-2.5 px-4">{PERFORMANCE_PRESETS.HIGH.particles}</td>
              </tr>
              <tr>
                <td className="py-2.5 pr-4 text-[#D6D6E8]">Smooth Lighting</td>
                <td className="py-2.5 px-4">{PERFORMANCE_PRESETS.LOW.smoothLighting}</td>
                <td className="py-2.5 px-4">{PERFORMANCE_PRESETS.MEDIUM.smoothLighting}</td>
                <td className="py-2.5 px-4">{PERFORMANCE_PRESETS.HIGH.smoothLighting}</td>
              </tr>
              <tr>
                <td className="py-2.5 pr-4 text-[#D6D6E8]">Entity Render Range</td>
                <td className="py-2.5 px-4 font-mono">{PERFORMANCE_PRESETS.LOW.entityRenderDistance}%</td>
                <td className="py-2.5 px-4 font-mono">{PERFORMANCE_PRESETS.MEDIUM.entityRenderDistance}%</td>
                <td className="py-2.5 px-4 font-mono">{PERFORMANCE_PRESETS.HIGH.entityRenderDistance}%</td>
              </tr>
              <tr>
                <td className="py-2.5 pr-4 text-[#D6D6E8]">Mipmap Levels</td>
                <td className="py-2.5 px-4 font-mono">{PERFORMANCE_PRESETS.LOW.mipmapLevels}</td>
                <td className="py-2.5 px-4 font-mono">{PERFORMANCE_PRESETS.MEDIUM.mipmapLevels}</td>
                <td className="py-2.5 px-4 font-mono">{PERFORMANCE_PRESETS.HIGH.mipmapLevels}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
