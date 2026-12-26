import JSZip from 'jszip';
import {
  ClientProfile,
  GeneratedProjectFile,
  LauncherManifestFileEntry,
} from '../types/koma';
import {
  FORGE_VERSION,
  KOMA_VERSION,
  MC_VERSION,
} from '../data/defaultClient';
import { generateProjectFiles } from '../generators/javaProjectFiles';
import {
  generateAllResourcePackBinaries,
  GeneratedBinaryAsset,
} from './resourcePackAssets';

const encoder = new TextEncoder();

export async function sha256Hex(data: Uint8Array): Promise<string> {
  const cleanBuffer = new Uint8Array(data).buffer;
  const hashBuffer = await crypto.subtle.digest('SHA-256', cleanBuffer);
  const hashArray = Array.from(new Uint8Array(hashBuffer));
  return hashArray.map((b) => b.toString(16).padStart(2, '0')).join('');
}

export async function buildLauncherManifest(
  textFiles: GeneratedProjectFile[],
  binaryAssets: GeneratedBinaryAsset[]
): Promise<{ json: string; entries: LauncherManifestFileEntry[] }> {
  const entries: LauncherManifestFileEntry[] = [];

  for (const file of textFiles) {
    const bytes = encoder.encode(file.content);
    const sha256 = await sha256Hex(bytes);
    entries.push({
      path: file.path,
      sizeBytes: bytes.byteLength,
      sha256,
      required: true,
      preserveOnUpdate: Boolean(file.preserveOnUpdate),
    });
  }

  for (const asset of binaryAssets) {
    const sha256 = await sha256Hex(asset.bytes);
    entries.push({
      path: asset.path,
      sizeBytes: asset.bytes.byteLength,
      sha256,
      required: true,
      preserveOnUpdate: false,
    });
  }

  const manifest = {
    schemaVersion: 1,
    client: {
      id: 'koma-client',
      name: 'KOMA CLIENT',
      version: KOMA_VERSION,
      channel: 'release',
      generatedAt: new Date().toISOString(),
    },
    runtime: {
      minecraftVersion: MC_VERSION,
      forgeVersion: FORGE_VERSION,
      javaMajor: 8,
      supportedOS: ['Windows 10 (x64)', 'Windows 11 (x64)'],
      artifactJar: `build/libs/koma-client-1.8.9-${KOMA_VERSION}.jar`,
    },
    installation: {
      baseDirectory: '.minecraft',
      modsDir: '.minecraft/mods',
      resourcePacksDir: '.minecraft/resourcepacks',
      configDir: '.minecraft/config/koma',
      profilesDir: '.minecraft/config/koma/profiles',
    },
    preservePathsOnUpdate: [
      'screenshots/',
      'saves/',
      'resourcepacks/',
      'options.txt',
      'config/koma/profiles/',
    ],
    updatePolicy: {
      verifyChecksums: true,
      atomicReplace: true,
      metadataEndpoint: 'https://updates.example.com/koma/manifest.json',
      notes: 'Replace the placeholder metadataEndpoint with your own HTTPS update host before publishing.',
    },
    totalFiles: entries.length,
    files: entries,
  };

  return {
    json: JSON.stringify(manifest, null, 2),
    entries,
  };
}

function triggerDownload(blob: Blob, filename: string) {
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  document.body.removeChild(a);
  setTimeout(() => URL.revokeObjectURL(url), 1500);
}

export async function exportFullReleaseZip(profile: ClientProfile, accent = '#7C3AED') {
  const zip = new JSZip();
  const textFiles = generateProjectFiles(profile);
  const binaryAssets = generateAllResourcePackBinaries(accent);
  const { json: manifestJson } = await buildLauncherManifest(textFiles, binaryAssets);

  for (const file of textFiles) {
    zip.file(file.path, file.content);
  }
  for (const asset of binaryAssets) {
    zip.file(asset.path, asset.bytes);
  }
  zip.file('launcher/koma-launcher-manifest.json', manifestJson);

  const blob = await zip.generateAsync({ type: 'blob', compression: 'DEFLATE' });
  triggerDownload(blob, `KOMA-CLIENT-${KOMA_VERSION}-Forge-1.8.9.zip`);
}

export async function exportResourcePackZip(profile: ClientProfile, accent = '#7C3AED') {
  const zip = new JSZip();
  const prefix = 'resourcepack/KOMA-DarkViolet-1.8.9/';
  const textFiles = generateProjectFiles(profile).filter((f) =>
    f.path.startsWith(prefix)
  );
  const binaryAssets = generateAllResourcePackBinaries(accent);

  for (const file of textFiles) {
    zip.file(file.path.slice(prefix.length), file.content);
  }
  for (const asset of binaryAssets) {
    zip.file(asset.path.slice(prefix.length), asset.bytes);
  }

  const blob = await zip.generateAsync({ type: 'blob', compression: 'DEFLATE' });
  triggerDownload(blob, `KOMA-DarkViolet-1.8.9-ResourcePack.zip`);
}

export function exportProfileJson(profile: ClientProfile) {
  const blob = new Blob([JSON.stringify(profile, null, 2)], {
    type: 'application/json;charset=utf-8',
  });
  const safeName = profile.name.toLowerCase().replace(/[^a-z0-9_-]+/g, '-');
  triggerDownload(blob, `koma-profile-${safeName}.json`);
}

export function exportManifestJson(json: string) {
  const blob = new Blob([json], { type: 'application/json;charset=utf-8' });
  triggerDownload(blob, 'koma-launcher-manifest.json');
}
