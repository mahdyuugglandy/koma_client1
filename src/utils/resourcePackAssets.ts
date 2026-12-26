export interface GeneratedBinaryAsset {
  path: string;
  dataUrl: string;
  bytes: Uint8Array;
  description: string;
  dimensions: string;
}

function dataUrlToBytes(dataUrl: string): Uint8Array {
  const base64 = dataUrl.split(',')[1] || '';
  const binary = atob(base64);
  const bytes = new Uint8Array(binary.length);
  for (let i = 0; i < binary.length; i++) {
    bytes[i] = binary.charCodeAt(i);
  }
  return bytes;
}

function drawKomaMark(
  ctx: CanvasRenderingContext2D,
  cx: number,
  cy: number,
  size: number,
  accent: string
) {
  const half = size * 0.5;
  ctx.save();
  ctx.translate(cx, cy);

  // Octagonal chamfered dark emblem base
  const r = half;
  const c = half * 0.3;
  ctx.beginPath();
  ctx.moveTo(-r + c, -r);
  ctx.lineTo(r - c, -r);
  ctx.lineTo(r, -r + c);
  ctx.lineTo(r, r - c);
  ctx.lineTo(r - c, r);
  ctx.lineTo(-r + c, r);
  ctx.lineTo(-r, r - c);
  ctx.lineTo(-r, -r + c);
  ctx.closePath();
  ctx.fillStyle = '#0E0E16';
  ctx.fill();
  ctx.lineWidth = Math.max(2, size * 0.045);
  ctx.strokeStyle = accent;
  ctx.stroke();

  // Geometric "K" monogram
  const s = size * 0.28;
  ctx.fillStyle = '#F2F2F8';
  // Left vertical pillar
  ctx.fillRect(-s * 0.92, -s, s * 0.34, s * 2);

  // Upper diagonal arm
  ctx.fillStyle = '#A855F7';
  ctx.beginPath();
  ctx.moveTo(-s * 0.42, 0);
  ctx.lineTo(s * 0.58, -s);
  ctx.lineTo(s * 1.0, -s);
  ctx.lineTo(s * 0.0, 0);
  ctx.closePath();
  ctx.fill();

  // Lower diagonal arm
  ctx.fillStyle = '#ECECF2';
  ctx.beginPath();
  ctx.moveTo(-s * 0.42, 0);
  ctx.lineTo(s * 0.0, 0);
  ctx.lineTo(s * 1.0, s);
  ctx.lineTo(s * 0.58, s);
  ctx.closePath();
  ctx.fill();

  ctx.restore();
}

export function generatePackIcon(accent = '#7C3AED'): GeneratedBinaryAsset {
  const canvas = document.createElement('canvas');
  canvas.width = 128;
  canvas.height = 128;
  const ctx = canvas.getContext('2d')!;

  const grad = ctx.createLinearGradient(0, 0, 128, 128);
  grad.addColorStop(0, '#0B0B12');
  grad.addColorStop(0.55, '#131120');
  grad.addColorStop(1, '#1E1338');
  ctx.fillStyle = grad;
  ctx.fillRect(0, 0, 128, 128);

  // Subtle corner grid accents
  ctx.strokeStyle = 'rgba(168, 85, 247, 0.16)';
  ctx.lineWidth = 1;
  for (let i = 16; i < 128; i += 16) {
    ctx.beginPath();
    ctx.moveTo(i, 0);
    ctx.lineTo(i, 128);
    ctx.stroke();
    ctx.beginPath();
    ctx.moveTo(0, i);
    ctx.lineTo(128, i);
    ctx.stroke();
  }

  drawKomaMark(ctx, 64, 64, 86, accent);

  const dataUrl = canvas.toDataURL('image/png');
  return {
    path: 'resourcepack/KOMA-DarkViolet-1.8.9/pack.png',
    dataUrl,
    bytes: dataUrlToBytes(dataUrl),
    description: 'Resource pack icon displayed in Minecraft 1.8.9 Options -> Resource Packs.',
    dimensions: '128 × 128 PNG',
  };
}

export function generateKomaLogoTexture(accent = '#7C3AED'): GeneratedBinaryAsset {
  const canvas = document.createElement('canvas');
  canvas.width = 256;
  canvas.height = 256;
  const ctx = canvas.getContext('2d')!;
  ctx.clearRect(0, 0, 256, 256);
  drawKomaMark(ctx, 128, 128, 200, accent);

  const dataUrl = canvas.toDataURL('image/png');
  return {
    path: 'resourcepack/KOMA-DarkViolet-1.8.9/assets/minecraft/textures/gui/koma_logo.png',
    dataUrl,
    bytes: dataUrlToBytes(dataUrl),
    description: 'Transparent KOMA emblem texture used in the custom Main Menu and ClickGUI.',
    dimensions: '256 × 256 PNG',
  };
}

/**
 * Generates an authentic Minecraft 1.8.9 widgets.png (256x256) sprite sheet:
 * - Hotbar bar at (0, 0, 182x22)
 * - Selected slot frame at (0, 22, 24x24)
 * - Disabled / Normal / Hover button strips at y=46, 66, 86 (200x20 each)
 */
export function generateWidgetsTexture(accent = '#7C3AED'): GeneratedBinaryAsset {
  const canvas = document.createElement('canvas');
  canvas.width = 256;
  canvas.height = 256;
  const ctx = canvas.getContext('2d')!;
  ctx.clearRect(0, 0, 256, 256);

  // Hotbar strip (0, 0, 182x22)
  ctx.fillStyle = 'rgba(12, 12, 18, 0.86)';
  ctx.fillRect(0, 0, 182, 22);
  ctx.strokeStyle = '#332C4A';
  ctx.lineWidth = 1;
  ctx.strokeRect(0.5, 0.5, 181, 21);

  for (let slot = 1; slot < 9; slot++) {
    const sx = slot * 20 + 1;
    ctx.fillStyle = 'rgba(168, 85, 247, 0.16)';
    ctx.fillRect(sx, 2, 1, 18);
  }

  // Hotbar selected slot (0, 22, 24x24)
  ctx.strokeStyle = '#A855F7';
  ctx.lineWidth = 2;
  ctx.strokeRect(1, 23, 22, 22);
  ctx.fillStyle = 'rgba(124, 58, 237, 0.22)';
  ctx.fillRect(2, 24, 20, 20);

  // Button helper matching MC 1.8.9 200x20 coordinates
  const drawButton = (y: number, bg: string, border: string, highlight: string) => {
    ctx.fillStyle = bg;
    ctx.fillRect(0, y, 200, 20);
    ctx.strokeStyle = border;
    ctx.lineWidth = 1;
    ctx.strokeRect(0.5, y + 0.5, 199, 19);
    ctx.fillStyle = highlight;
    ctx.fillRect(1, y + 1, 198, 1);
  };

  // Disabled button (y=46)
  drawButton(46, '#14141D', '#242433', '#1D1D2B');
  // Normal button (y=66)
  drawButton(66, '#181824', '#383052', '#26203A');
  // Hover button (y=86)
  drawButton(86, '#2A1E47', accent, '#C084FC');

  // Subtle corner ticks on hover button
  ctx.fillStyle = '#C084FC';
  ctx.fillRect(1, 87, 3, 1);
  ctx.fillRect(196, 87, 3, 1);

  const dataUrl = canvas.toDataURL('image/png');
  return {
    path: 'resourcepack/KOMA-DarkViolet-1.8.9/assets/minecraft/textures/gui/widgets.png',
    dataUrl,
    bytes: dataUrlToBytes(dataUrl),
    description: 'MC 1.8.9 hotbar, selected slot frame, and dark-violet button sprites.',
    dimensions: '256 × 256 PNG',
  };
}

/**
 * Generates an authentic Minecraft 1.8.9 icons.png (256x256) subset:
 * - Crosshair (0,0,15x15)
 * - Heart container & filled heart (16,0 & 52,0)
 * - Armor icon (34,9)
 * - XP bar track & violet fill (0,64 & 0,69, 182x5)
 */
export function generateIconsTexture(accent = '#A855F7'): GeneratedBinaryAsset {
  const canvas = document.createElement('canvas');
  canvas.width = 256;
  canvas.height = 256;
  const ctx = canvas.getContext('2d')!;
  ctx.clearRect(0, 0, 256, 256);

  // Clean crisp crosshair (0,0,15x15) centered at (7,7)
  ctx.fillStyle = '#FFFFFF';
  ctx.fillRect(7, 2, 1, 4);
  ctx.fillRect(7, 9, 1, 4);
  ctx.fillRect(2, 7, 4, 1);
  ctx.fillRect(9, 7, 4, 1);

  // Heart outline at (16, 0)
  ctx.fillStyle = '#181822';
  ctx.fillRect(17, 1, 3, 2);
  ctx.fillRect(21, 1, 3, 2);
  ctx.fillRect(16, 2, 9, 4);
  ctx.fillRect(17, 6, 7, 1);
  ctx.fillRect(18, 7, 5, 1);
  ctx.fillRect(19, 8, 3, 1);

  // Filled heart at (52, 0)
  ctx.fillStyle = '#E11D48';
  ctx.fillRect(53, 2, 2, 1);
  ctx.fillRect(57, 2, 2, 1);
  ctx.fillRect(53, 3, 7, 2);
  ctx.fillRect(54, 5, 5, 1);
  ctx.fillRect(55, 6, 3, 1);
  ctx.fillRect(56, 7, 1, 1);

  // Empty XP bar (0, 64, 182x5)
  ctx.fillStyle = '#12121B';
  ctx.fillRect(0, 64, 182, 5);
  ctx.fillStyle = '#2B253E';
  ctx.fillRect(1, 65, 180, 3);

  // Filled XP bar (0, 69, 182x5) - sleek royal violet
  const xpGrad = ctx.createLinearGradient(0, 69, 182, 69);
  xpGrad.addColorStop(0, '#6D28D9');
  xpGrad.addColorStop(1, accent);
  ctx.fillStyle = xpGrad;
  ctx.fillRect(0, 69, 182, 5);
  ctx.fillStyle = 'rgba(255,255,255,0.22)';
  ctx.fillRect(0, 69, 182, 1);

  const dataUrl = canvas.toDataURL('image/png');
  return {
    path: 'resourcepack/KOMA-DarkViolet-1.8.9/assets/minecraft/textures/gui/icons.png',
    dataUrl,
    bytes: dataUrlToBytes(dataUrl),
    description: 'MC 1.8.9 crosshair, hearts, and violet XP bar atlas.',
    dimensions: '256 × 256 PNG',
  };
}

export function generateAllResourcePackBinaries(accent = '#7C3AED'): GeneratedBinaryAsset[] {
  return [
    generatePackIcon(accent),
    generateKomaLogoTexture(accent),
    generateWidgetsTexture(accent),
    generateIconsTexture('#A855F7'),
  ];
}
