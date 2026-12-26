import { useEffect, useRef, useState } from 'react';
import {
  FolderOpen,
  Gauge,
  Globe,
  Layers,
  Power,
  Settings,
  SlidersHorizontal,
  User,
} from 'lucide-react';
import {
  FORGE_VERSION,
  KOMA_VERSION,
  MC_VERSION,
  MENU_BACKDROP_SRC,
} from '../data/defaultClient';
import { StudioTab } from '../types/koma';
import { KomaLogo } from './KomaLogo';

interface MainMenuViewProps {
  onNavigate: (tab: StudioTab) => void;
  enabledModuleCount: number;
  totalModuleCount: number;
  activePreset: string;
  serverAddress: string;
  onServerAddressChange: (addr: string) => void;
  guiAnimations: boolean;
}

interface Particle {
  x: number;
  y: number;
  vx: number;
  vy: number;
  r: number;
  alpha: number;
}

export function MainMenuView({
  onNavigate,
  enabledModuleCount,
  totalModuleCount,
  activePreset,
  serverAddress,
  onServerAddressChange,
  guiAnimations,
}: MainMenuViewProps) {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const [imageError, setImageError] = useState(false);
  const [notice, setNotice] = useState<string | null>(null);

  // Subtle zero-allocation particle pool matching KomaMainMenu aesthetic
  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const prefersReduced =
      window.matchMedia &&
      window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    if (!guiAnimations || prefersReduced) {
      ctx.clearRect(0, 0, canvas.width, canvas.height);
      return;
    }

    const poolSize = 42;
    const pool: Particle[] = [];
    const resize = () => {
      canvas.width = canvas.offsetWidth * (window.devicePixelRatio || 1);
      canvas.height = canvas.offsetHeight * (window.devicePixelRatio || 1);
      ctx.setTransform(window.devicePixelRatio || 1, 0, 0, window.devicePixelRatio || 1, 0, 0);
    };
    resize();

    for (let i = 0; i < poolSize; i++) {
      pool.push({
        x: Math.random() * canvas.offsetWidth,
        y: Math.random() * canvas.offsetHeight,
        vx: (Math.random() - 0.5) * 0.22,
        vy: -0.14 - Math.random() * 0.26,
        r: 1 + Math.random() * 1.8,
        alpha: 0.16 + Math.random() * 0.34,
      });
    }

    let rafId = 0;
    const tick = () => {
      const w = canvas.offsetWidth;
      const h = canvas.offsetHeight;
      ctx.clearRect(0, 0, w, h);
      for (let i = 0; i < poolSize; i++) {
        const p = pool[i];
        p.x += p.vx;
        p.y += p.vy;
        if (p.y < -6) {
          p.y = h + 6;
          p.x = Math.random() * w;
        }
        if (p.x < -6) p.x = w + 6;
        if (p.x > w + 6) p.x = -6;
        ctx.fillStyle = `rgba(192, 132, 252, ${p.alpha.toFixed(2)})`;
        ctx.beginPath();
        ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2);
        ctx.fill();
      }
      rafId = requestAnimationFrame(tick);
    };
    rafId = requestAnimationFrame(tick);
    window.addEventListener('resize', resize);

    return () => {
      cancelAnimationFrame(rafId);
      window.removeEventListener('resize', resize);
    };
  }, [guiAnimations]);

  const showNotice = (msg: string) => {
    setNotice(msg);
  };

  return (
    <div className="space-y-6">
      {/* Live Main Menu Frame */}
      <div className="relative overflow-hidden rounded-xl border border-[#242235] bg-[#0B0B11] aspect-[16/9] max-h-[640px] w-full">
        {!imageError ? (
          <img
            src={MENU_BACKDROP_SRC}
            alt="Obsidian voxel mountain landscape under a deep violet twilight sky"
            referrerPolicy="no-referrer"
            onError={() => setImageError(true)}
            className="absolute inset-0 h-full w-full object-cover"
          />
        ) : (
          <div className="absolute inset-0 bg-gradient-to-br from-[#0A0A12] via-[#151026] to-[#0A0A10]" />
        )}

        {/* Measured readability scrim */}
        <div className="absolute inset-0 bg-gradient-to-b from-[#09090D]/75 via-[#09090D]/55 to-[#09090D]/88" />
        <canvas
          ref={canvasRef}
          className="pointer-events-none absolute inset-0 h-full w-full"
        />

        {/* Top subtle bar inside MC menu preview */}
        <div className="relative z-10 flex items-center justify-between px-6 py-4 text-xs text-[#C6C6D8]">
          <div className="flex items-center gap-2">
            <span>Minecraft {MC_VERSION}</span>
            <span aria-hidden="true">·</span>
            <span>Forge {FORGE_VERSION}</span>
          </div>
          <div className="flex items-center gap-2 tabular-nums">
            <span>{enabledModuleCount} / {totalModuleCount} modules active</span>
            <span aria-hidden="true">·</span>
            <span>Preset: {activePreset}</span>
          </div>
        </div>

        {/* Center Brand & Action Stack */}
        <div className="relative z-10 flex h-[calc(100%-104px)] flex-col items-center justify-center px-6">
          <KomaLogo size={58} className="mb-4" />
          <h1 className="font-display text-4xl font-semibold tracking-tight text-white md:text-5xl text-balance">
            KOMA CLIENT
          </h1>
          <p className="mt-1.5 text-sm text-[#C084FC] tabular-nums">
            Version {KOMA_VERSION} · Performance-First PvP Client
          </p>

          <div className="mt-7 w-full max-w-[300px] space-y-2.5">
            <button
              type="button"
              onClick={() => onNavigate('hud')}
              className="flex w-full items-center justify-center gap-2.5 rounded-lg bg-[#7C3AED] px-5 py-2.5 text-sm font-medium text-white transition-all duration-150 hover:bg-[#8B5CF6] active:scale-[0.99] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#A855F7] whitespace-nowrap"
            >
              <User className="h-4 w-4" />
              <span>Singleplayer (Preview HUD)</span>
            </button>

            <button
              type="button"
              onClick={() =>
                showNotice(
                  `Multiplayer launches GuiMultiplayer in Forge 1.8.9. Configured quick server: ${serverAddress}. (Browser previews cannot open raw MC TCP sockets.)`
                )
              }
              className="flex w-full items-center justify-center gap-2.5 rounded-lg border border-[#342E52] bg-[#12121B]/85 px-5 py-2.5 text-sm font-medium text-[#ECECF2] backdrop-blur-sm transition-all duration-150 hover:border-[#7C3AED] hover:bg-[#1B182C] whitespace-nowrap"
            >
              <Globe className="h-4 w-4 text-[#A855F7]" />
              <span>Multiplayer</span>
            </button>

            <div className="grid grid-cols-2 gap-2.5">
              <button
                type="button"
                onClick={() => onNavigate('modules')}
                className="flex items-center justify-center gap-2 rounded-lg border border-[#2C2840] bg-[#111118]/85 px-3 py-2.5 text-xs font-medium text-[#E0E0EC] backdrop-blur-sm transition-colors hover:border-[#7C3AED] hover:bg-[#1A1829] whitespace-nowrap"
              >
                <SlidersHorizontal className="h-3.5 w-3.5 text-[#A855F7]" />
                <span>Click GUI</span>
              </button>
              <button
                type="button"
                onClick={() => onNavigate('performance')}
                className="flex items-center justify-center gap-2 rounded-lg border border-[#2C2840] bg-[#111118]/85 px-3 py-2.5 text-xs font-medium text-[#E0E0EC] backdrop-blur-sm transition-colors hover:border-[#7C3AED] hover:bg-[#1A1829] whitespace-nowrap"
              >
                <Gauge className="h-3.5 w-3.5 text-[#A855F7]" />
                <span>Performance</span>
              </button>
            </div>

            <div className="grid grid-cols-2 gap-2.5">
              <button
                type="button"
                onClick={() => onNavigate('files')}
                className="flex items-center justify-center gap-2 rounded-lg border border-[#2C2840] bg-[#111118]/85 px-3 py-2.5 text-xs font-medium text-[#E0E0EC] backdrop-blur-sm transition-colors hover:border-[#7C3AED] hover:bg-[#1A1829] whitespace-nowrap"
              >
                <Layers className="h-3.5 w-3.5 text-[#A855F7]" />
                <span>Resource Packs</span>
              </button>
              <button
                type="button"
                onClick={() =>
                  showNotice(
                    'Settings opens KOMA ClickGUI or Minecraft GuiOptions in-game. Press Right Shift for ClickGUI or H for HUD Editor.'
                  )
                }
                className="flex items-center justify-center gap-2 rounded-lg border border-[#2C2840] bg-[#111118]/85 px-3 py-2.5 text-xs font-medium text-[#E0E0EC] backdrop-blur-sm transition-colors hover:border-[#7C3AED] hover:bg-[#1A1829] whitespace-nowrap"
              >
                <Settings className="h-3.5 w-3.5 text-[#A855F7]" />
                <span>Settings</span>
              </button>
            </div>

            <button
              type="button"
              onClick={() =>
                showNotice(
                  'Exit calls mc.shutdown() and triggers the atomic KOMA-Config-Save shutdown hook.'
                )
              }
              className="flex w-full items-center justify-center gap-2 rounded-lg border border-[#262334] bg-[#0F0F16]/80 px-4 py-2 text-xs font-medium text-[#A4A4B8] transition-colors hover:border-[#4B2942] hover:text-[#F4A5B5] whitespace-nowrap"
            >
              <Power className="h-3.5 w-3.5" />
              <span>Exit</span>
            </button>
          </div>
        </div>

        {/* Bottom bar inside MC menu preview */}
        <div className="relative z-10 flex flex-wrap items-center justify-between gap-2 px-6 py-3.5 text-xs text-[#A3A3BA]">
          <span>KOMA Client 1.0 · Java 8 Compatible · Windows 10 / 11</span>
          <span>Right Shift: ClickGUI · H: HUD Editor</span>
        </div>
      </div>

      {notice && (
        <div className="flex items-center justify-between gap-4 rounded-lg border border-[#2E2747] bg-[#12111C] px-4 py-3 text-sm text-[#D8D4EB]">
          <span>{notice}</span>
          <button
            type="button"
            onClick={() => setNotice(null)}
            className="text-xs font-medium text-[#A855F7] hover:text-[#C084FC] whitespace-nowrap shrink-0"
          >
            Dismiss
          </button>
        </div>
      )}

      {/* Below-the-fold quick architecture summary (no nested card sandwiches) */}
      <div className="grid grid-cols-1 gap-6 border-t border-[#1D1C2B] pt-6 md:grid-cols-4">
        <div>
          <p className="text-xs text-[#9A9AB2]">Target Platform</p>
          <p className="mt-1 font-display text-lg font-semibold text-white tabular-nums">
            MC {MC_VERSION}
          </p>
          <p className="mt-0.5 text-xs text-[#8D8DA4]">Forge {FORGE_VERSION}</p>
        </div>
        <div>
          <p className="text-xs text-[#9A9AB2]">PvP Modules</p>
          <p className="mt-1 font-display text-lg font-semibold text-white tabular-nums">
            {totalModuleCount} Included
          </p>
          <p className="mt-0.5 text-xs text-[#8D8DA4]">{enabledModuleCount} currently enabled</p>
        </div>
        <div>
          <p className="text-xs text-[#9A9AB2]">Runtime Build</p>
          <p className="mt-1 font-display text-lg font-semibold text-white">Java 8 · Gradle</p>
          <p className="mt-0.5 text-xs text-[#8D8DA4]">Zero unauthorized binaries</p>
        </div>
        <div className="flex flex-col justify-between">
          <div>
            <label htmlFor="quick-server" className="text-xs text-[#9A9AB2]">
              Saved Server Address
            </label>
            <input
              id="quick-server"
              type="text"
              value={serverAddress}
              onChange={(e) => onServerAddressChange(e.target.value)}
              className="mt-1.5 w-full rounded-md border border-[#282538] bg-[#101018] px-3 py-1.5 font-mono text-xs text-[#ECECF2] focus:border-[#7C3AED] focus:outline-none"
              placeholder="play.example.net"
            />
          </div>
          <button
            type="button"
            onClick={() => onNavigate('files')}
            className="mt-2 inline-flex items-center gap-1.5 text-xs font-medium text-[#A855F7] hover:text-[#C084FC] whitespace-nowrap w-fit"
          >
            <FolderOpen className="h-3.5 w-3.5" />
            <span>Inspect Source &amp; Export ZIP</span>
          </button>
        </div>
      </div>
    </div>
  );
}
