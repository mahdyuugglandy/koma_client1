import { useEffect, useMemo, useState } from 'react';
import {
  Check,
  Copy,
  Download,
  FileCode2,
  FolderArchive,
  Search,
  ShieldCheck,
} from 'lucide-react';
import { PACK_BANNER_SRC } from '../data/defaultClient';
import { generateProjectFiles } from '../generators/javaProjectFiles';
import {
  ClientProfile,
  GeneratedProjectFile,
  LauncherManifestFileEntry,
} from '../types/koma';
import {
  generateAllResourcePackBinaries,
  GeneratedBinaryAsset,
} from '../utils/resourcePackAssets';
import {
  buildLauncherManifest,
  exportFullReleaseZip,
  exportManifestJson,
  exportProfileJson,
  exportResourcePackZip,
} from '../utils/zipExporter';

interface FilesExportViewProps {
  profile: ClientProfile;
  accentColor: string;
}

type SubView = 'explorer' | 'pack' | 'launcher' | 'readme-fa';

export function FilesExportView({ profile, accentColor }: FilesExportViewProps) {
  const [subView, setSubView] = useState<SubView>('explorer');
  const [search, setSearch] = useState('');
  const [categoryFilter, setCategoryFilter] = useState<string>('All');
  const [selectedPath, setSelectedPath] = useState<string>(
    'src/main/java/com/koma/client/KomaClient.java'
  );
  const [copied, setCopied] = useState(false);
  const [isExporting, setIsExporting] = useState(false);
  const [bannerError, setBannerError] = useState(false);
  const [manifestData, setManifestData] = useState<{
    json: string;
    entries: LauncherManifestFileEntry[];
  } | null>(null);

  const projectFiles = useMemo(() => generateProjectFiles(profile), [profile]);
  const binaryAssets: GeneratedBinaryAsset[] = useMemo(
    () => generateAllResourcePackBinaries(accentColor),
    [accentColor]
  );

  // Compute genuine Web Crypto SHA-256 checksums for every file
  useEffect(() => {
    let active = true;
    buildLauncherManifest(projectFiles, binaryAssets).then((res) => {
      if (active) setManifestData(res);
    });
    return () => {
      active = false;
    };
  }, [projectFiles, binaryAssets]);

  const categories = [
    'All',
    'Java Source',
    'Gradle Build',
    'Config',
    'Resource Pack',
    'Docs & Scripts',
  ];

  const filteredFiles = useMemo(() => {
    const q = search.trim().toLowerCase();
    return projectFiles.filter((f) => {
      const catOk = categoryFilter === 'All' || f.category === categoryFilter;
      const qOk =
        !q ||
        f.path.toLowerCase().includes(q) ||
        f.description.toLowerCase().includes(q);
      return catOk && qOk;
    });
  }, [projectFiles, search, categoryFilter]);

  const activeFile: GeneratedProjectFile | undefined =
    projectFiles.find((f) => f.path === selectedPath) ?? filteredFiles[0];

  const persianReadme = projectFiles.find((f) => f.path === 'README.fa.md');

  const handleCopy = async (text: string) => {
    try {
      await navigator.clipboard.writeText(text);
      setCopied(true);
      setTimeout(() => setCopied(false), 1600);
    } catch {
      setCopied(false);
    }
  };

  const handleDownloadRelease = async () => {
    setIsExporting(true);
    try {
      await exportFullReleaseZip(profile, accentColor);
    } finally {
      setIsExporting(false);
    }
  };

  const handleDownloadPack = async () => {
    setIsExporting(true);
    try {
      await exportResourcePackZip(profile, accentColor);
    } finally {
      setIsExporting(false);
    }
  };

  return (
    <div className="space-y-6">
      {/* Header + Export CTA Strip */}
      <div className="flex flex-col gap-4 border-b border-[#1E1D2D] pb-5 lg:flex-row lg:items-end lg:justify-between">
        <div>
          <h2 className="font-display text-2xl font-semibold text-white">
            Release Package &amp; Source Code
          </h2>
          <p className="mt-1 text-sm text-[#9B9BB4]">
            Browse all {projectFiles.length + binaryAssets.length} generated Forge 1.8.9 project files, real PNG resource pack sprites, and SHA-256 launcher manifest.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2.5">
          <button
            type="button"
            disabled={isExporting}
            onClick={handleDownloadRelease}
            className="inline-flex items-center gap-2 rounded-lg bg-[#7C3AED] px-4 py-2 text-xs font-medium text-white transition-colors hover:bg-[#8B5CF6] disabled:opacity-60 whitespace-nowrap shrink-0"
          >
            <FolderArchive className="h-4 w-4" />
            <span>{isExporting ? 'Packing ZIP...' : 'Download Full Release ZIP'}</span>
          </button>
          <button
            type="button"
            disabled={isExporting}
            onClick={handleDownloadPack}
            className="inline-flex items-center gap-2 rounded-lg border border-[#2D2944] bg-[#13121E] px-3.5 py-2 text-xs font-medium text-[#DCDCEB] hover:border-[#7C3AED] whitespace-nowrap shrink-0"
          >
            <Download className="h-3.5 w-3.5" />
            <span>Resource Pack ZIP</span>
          </button>
          <button
            type="button"
            onClick={() => exportProfileJson(profile)}
            className="inline-flex items-center gap-2 rounded-lg border border-[#2D2944] bg-[#13121E] px-3.5 py-2 text-xs font-medium text-[#DCDCEB] hover:border-[#7C3AED] whitespace-nowrap shrink-0"
          >
            <Download className="h-3.5 w-3.5" />
            <span>Profile JSON</span>
          </button>
        </div>
      </div>

      {/* Honest sandbox build disclosure */}
      <div className="rounded-lg border border-[#2F2747] bg-[#12101D] px-4 py-3 text-xs leading-relaxed text-[#CFC9E6]">
        <strong className="font-semibold text-white">Local Build Note:</strong>{' '}
        This web environment does not include JDK 8 or Gradle, so the final <span className="font-mono text-[#C084FC]">.jar</span> is not precompiled inside the browser. Extract the ZIP on Windows 10/11 with Eclipse Temurin JDK 8 and run <span className="font-mono text-[#C084FC]">scripts\build.bat</span>.
      </div>

      {/* Sub-navigation Tabs */}
      <div className="flex flex-wrap items-center gap-1 rounded-lg border border-[#1E1D2D] bg-[#101018] p-1 w-fit">
        {(
          [
            ['explorer', 'Source Explorer'],
            ['pack', 'Resource Pack'],
            ['launcher', 'Launcher Manifest (SHA-256)'],
            ['readme-fa', 'راهنمای فارسی'],
          ] as [SubView, string][]
        ).map(([id, label]) => (
          <button
            key={id}
            type="button"
            onClick={() => setSubView(id)}
            className={`rounded-md px-3.5 py-1.5 text-xs font-medium transition-colors whitespace-nowrap shrink-0 ${
              subView === id
                ? 'bg-[#7C3AED] text-white'
                : 'text-[#9F9FB6] hover:text-white'
            } ${id === 'readme-fa' ? 'font-fa' : ''}`}
          >
            {label}
          </button>
        ))}
      </div>

      {/* 1. Source Explorer */}
      {subView === 'explorer' && (
        <div className="grid grid-cols-1 gap-5 lg:grid-cols-12 items-start">
          <div className="lg:col-span-4 rounded-xl border border-[#222032] bg-[#0E0E15] p-3 space-y-3">
            <div className="relative">
              <Search className="pointer-events-none absolute left-2.5 top-1/2 h-3.5 w-3.5 -translate-y-1/2 text-[#7B7B94]" />
              <input
                type="text"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                placeholder="Filter files..."
                className="w-full rounded-md border border-[#262538] bg-[#09090E] py-1.5 pl-8 pr-3 text-xs text-white focus:border-[#7C3AED] focus:outline-none"
              />
            </div>

            <div className="flex flex-wrap gap-1">
              {categories.map((cat) => (
                <button
                  key={cat}
                  type="button"
                  onClick={() => setCategoryFilter(cat)}
                  className={`rounded px-2 py-1 text-[11px] font-medium transition-colors ${
                    categoryFilter === cat
                      ? 'bg-[#2A1E47] text-[#D8B4FE]'
                      : 'text-[#8D8DA8] hover:text-white'
                  }`}
                >
                  {cat}
                </button>
              ))}
            </div>

            <div className="max-h-[520px] space-y-0.5 overflow-y-auto pr-1">
              {filteredFiles.map((file) => {
                const active = activeFile?.path === file.path;
                const shortName = file.path.split('/').pop() ?? file.path;
                return (
                  <button
                    key={file.path}
                    type="button"
                    onClick={() => setSelectedPath(file.path)}
                    className={`flex w-full items-center gap-2 rounded-md px-2.5 py-2 text-left transition-colors ${
                      active
                        ? 'bg-[#1D1635] text-white'
                        : 'text-[#A0A0B8] hover:bg-[#151521] hover:text-white'
                    }`}
                  >
                    <FileCode2 className="h-3.5 w-3.5 shrink-0 text-[#A855F7]" />
                    <div className="min-w-0 flex-1">
                      <div className="truncate font-mono text-xs">{shortName}</div>
                      <div className="truncate text-[10px] text-[#787892]">
                        {file.path}
                      </div>
                    </div>
                  </button>
                );
              })}
            </div>
          </div>

          <div className="lg:col-span-8 rounded-xl border border-[#222032] bg-[#0B0B11] overflow-hidden">
            {activeFile ? (
              <>
                <div className="flex flex-wrap items-center justify-between gap-3 border-b border-[#1E1D2D] bg-[#11111A] px-4 py-3">
                  <div className="min-w-0">
                    <div className="truncate font-mono text-xs font-medium text-white">
                      {activeFile.path}
                    </div>
                    <div className="text-[11px] text-[#8E8EA8]">
                      {activeFile.description}
                    </div>
                  </div>
                  <button
                    type="button"
                    onClick={() => handleCopy(activeFile.content)}
                    className="inline-flex items-center gap-1.5 rounded-md border border-[#2E2B45] bg-[#171625] px-2.5 py-1 text-xs text-[#D6D6E8] hover:border-[#7C3AED] whitespace-nowrap shrink-0"
                  >
                    {copied ? (
                      <>
                        <Check className="h-3.5 w-3.5 text-[#C084FC]" />
                        <span>Copied</span>
                      </>
                    ) : (
                      <>
                        <Copy className="h-3.5 w-3.5" />
                        <span>Copy</span>
                      </>
                    )}
                  </button>
                </div>
                <pre className="max-h-[560px] overflow-auto p-4 font-mono text-xs leading-relaxed text-[#D8D8EC]">
                  <code>{activeFile.content}</code>
                </pre>
              </>
            ) : (
              <div className="p-10 text-center text-sm text-[#8E8EA8]">
                No files match the current filter.
              </div>
            )}
          </div>
        </div>
      )}

      {/* 2. Resource Pack Preview */}
      {subView === 'pack' && (
        <div className="space-y-6">
          <div className="grid grid-cols-1 gap-6 lg:grid-cols-12 items-stretch">
            <div className="lg:col-span-5 overflow-hidden rounded-xl border border-[#242235] bg-[#0D0D14]">
              {!bannerError ? (
                <img
                  src={PACK_BANNER_SRC}
                  alt="Matte black obsidian geometric monoliths with thin royal purple seams"
                  referrerPolicy="no-referrer"
                  onError={() => setBannerError(true)}
                  className="h-full w-full object-cover min-h-[240px]"
                />
              ) : (
                <div className="flex h-full min-h-[240px] items-center justify-center bg-gradient-to-br from-[#0F0E18] to-[#20143D] text-sm text-[#C084FC]">
                  KOMA Dark Violet Pack
                </div>
              )}
            </div>
            <div className="lg:col-span-7 flex flex-col justify-between rounded-xl border border-[#242235] bg-[#101018] p-6">
              <div>
                <p className="text-xs text-[#A855F7]">
                  pack_format: 1 · Minecraft 1.8.9
                </p>
                <h3 className="mt-1 font-display text-2xl font-semibold text-white">
                  KOMA-DarkViolet-1.8.9
                </h3>
                <p className="mt-2 text-sm leading-relaxed text-[#9C9CB5]">
                  Every PNG texture below is procedurally generated on export to match authentic Minecraft 1.8.9 UV sprite atlas coordinates (<span className="font-mono text-[#D8D8EC]">widgets.png</span>, <span className="font-mono text-[#D8D8EC]">icons.png</span>, <span className="font-mono text-[#D8D8EC]">pack.png</span>, and <span className="font-mono text-[#D8D8EC]">koma_logo.png</span>), paired with both English and Persian language overrides.
                </p>
              </div>
              <div className="mt-6 flex flex-wrap gap-3">
                <button
                  type="button"
                  onClick={handleDownloadPack}
                  className="inline-flex items-center gap-2 rounded-lg bg-[#7C3AED] px-4 py-2 text-xs font-medium text-white hover:bg-[#8B5CF6]"
                >
                  <Download className="h-4 w-4" />
                  <span>Download Resource Pack ZIP</span>
                </button>
              </div>
            </div>
          </div>

          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
            {binaryAssets.map((asset) => (
              <div
                key={asset.path}
                className="rounded-xl border border-[#222032] bg-[#101018] p-4 flex flex-col"
              >
                <div className="flex h-36 items-center justify-center rounded-lg border border-[#1E1C2D] bg-[#08080C] p-3">
                  <img
                    src={asset.dataUrl}
                    alt={asset.description}
                    className="max-h-full max-w-full object-contain [image-rendering:pixelated]"
                  />
                </div>
                <div className="mt-3 font-mono text-xs font-medium text-white truncate">
                  {asset.path.split('/').pop()}
                </div>
                <div className="text-[11px] text-[#A855F7] tabular-nums">
                  {asset.dimensions}
                </div>
                <p className="mt-1.5 text-xs text-[#8E8EA8] leading-snug">
                  {asset.description}
                </p>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* 3. KOMA Launcher Manifest with real SHA-256 */}
      {subView === 'launcher' && (
        <div className="space-y-5">
          <div className="flex flex-wrap items-center justify-between gap-4 rounded-xl border border-[#242235] bg-[#101018] p-5">
            <div className="flex items-start gap-3">
              <ShieldCheck className="mt-0.5 h-5 w-5 text-[#A855F7] shrink-0" />
              <div>
                <h3 className="font-display text-base font-semibold text-white">
                  KOMA Launcher Integration Manifest
                </h3>
                <p className="mt-1 text-xs text-[#9C9CB5]">
                  Every SHA-256 hash below is computed live with Web Crypto <span className="font-mono text-[#D2D2E8]">crypto.subtle.digest</span>. Protected user paths are never overwritten during updates: <span className="font-mono text-[#C084FC]">screenshots/ · saves/ · resourcepacks/ · options.txt · config/koma/profiles/</span>.
                </p>
              </div>
            </div>
            {manifestData && (
              <button
                type="button"
                onClick={() => exportManifestJson(manifestData.json)}
                className="inline-flex items-center gap-2 rounded-lg bg-[#7C3AED] px-3.5 py-2 text-xs font-medium text-white hover:bg-[#8B5CF6] whitespace-nowrap shrink-0"
              >
                <Download className="h-3.5 w-3.5" />
                <span>Download Manifest JSON</span>
              </button>
            )}
          </div>

          <div className="overflow-x-auto rounded-xl border border-[#222032] bg-[#0D0D14]">
            <table className="w-full text-left text-xs">
              <thead>
                <tr className="border-b border-[#1E1D2D] bg-[#12121B] text-[#8E8EA8]">
                  <th className="py-2.5 px-4 font-medium">File Path</th>
                  <th className="py-2.5 px-4 font-medium text-right">Size</th>
                  <th className="py-2.5 px-4 font-medium">SHA-256 Checksum</th>
                  <th className="py-2.5 px-4 font-medium">Update Rule</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-[#1A1926]">
                {!manifestData ? (
                  <tr>
                    <td colSpan={4} className="px-4 py-8 text-center text-[#8E8EA8]">
                      Computing SHA-256 checksums...
                    </td>
                  </tr>
                ) : (
                  manifestData.entries.map((entry) => (
                    <tr key={entry.path} className="hover:bg-[#141320]">
                      <td className="py-2 px-4 font-mono text-[#ECECF2] whitespace-nowrap">
                        {entry.path}
                      </td>
                      <td className="py-2 px-4 text-right font-mono text-[#A6A6BE] tabular-nums whitespace-nowrap">
                        {(entry.sizeBytes / 1024).toFixed(1)} KB
                      </td>
                      <td className="py-2 px-4 font-mono text-[11px] text-[#BFA1F7]">
                        {entry.sha256.slice(0, 24)}…{entry.sha256.slice(-8)}
                      </td>
                      <td className="py-2 px-4 text-[#9B9BB4] whitespace-nowrap">
                        {entry.preserveOnUpdate ? 'Preserve user file' : 'Update safely'}
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* 4. Persian README (RTL) */}
      {subView === 'readme-fa' && persianReadme && (
        <div
          dir="rtl"
          className="font-fa rounded-xl border border-[#242235] bg-[#101018] p-6 space-y-4 leading-8 text-[#E4E4F0]"
        >
          <div className="flex items-center justify-between border-b border-[#1E1D2D] pb-4">
            <h3 className="text-xl font-bold text-white">
              مستندات فارسی کلاینت اختصاصی KOMA CLIENT 1.0
            </h3>
            <button
              type="button"
              onClick={() => handleCopy(persianReadme.content)}
              className="inline-flex items-center gap-1.5 rounded-md border border-[#2E2B45] bg-[#171625] px-3 py-1.5 text-xs text-white hover:border-[#7C3AED]"
            >
              {copied ? <Check className="h-3.5 w-3.5" /> : <Copy className="h-3.5 w-3.5" />}
              <span>{copied ? 'کپی شد' : 'کپی Markdown'}</span>
            </button>
          </div>

          <p className="text-sm text-[#CFCFE2]">
            کلاینت <strong>KOMA CLIENT 1.0</strong> یک پروژه کامل و ماژولار برای <strong>Minecraft 1.8.9</strong> و <strong>Forge 11.15.1.2318</strong> با هدف عملکرد پایدار، رابط کاربری مدرن مشکی/بنفش و سازگاری کامل با <strong>KOMA Launcher</strong> است.
          </p>

          <ul className="list-disc space-y-2 pr-5 text-sm text-[#C6C6DC]">
            <li><strong>سورس‌کد Java 8 + Gradle:</strong> شامل ۲۱ ماژول PvP مستقل، بدون باینری یا مود شخص ثالث غیرمجاز.</li>
            <li><strong>ClickGUI و HUD Editor:</strong> قابل تست و شخصی‌سازی همین‌جا؛ خروجی JSON مستقیماً با تنظیمات شما همگام می‌شود.</li>
            <li><strong>بهینه‌سازی واقعی:</strong> پریست‌های LOW، MEDIUM، HIGH و CUSTOM همراه با بافر حلقه‌ای CPS و زمان فریم بدون Allocation اضافه.</li>
            <li><strong>ریسورس‌پک اختصاصی:</strong> شامل تکسچرهای واقعی تولیدشده با فرمت ۱ (مخصوص نسخه 1.8.9) و فایل‌های زبان فارسی و انگلیسی.</li>
            <li><strong>مانیفست لانچر:</strong> دارای هش واقعی SHA-256 برای تمام فایل‌ها و لیست مسیرهای محافظت‌شده (<span className="font-mono">screenshots/</span>، <span className="font-mono">saves/</span> و <span className="font-mono">config/koma/profiles/</span>).</li>
          </ul>

          <div className="rounded-lg border border-[#352A54] bg-[#0B0B12] p-4 text-sm text-[#D6CBEF]">
            <strong>راهنمای بیلد در ویندوز ۱۰ و ۱۱:</strong> به دلیل نبود Java 8 JDK و Gradle در محیط مرورگر، فایل <span className="font-mono">jar</span> نهایی در این محیط کامپایل نمی‌شود. پس از دانلود ZIP کامل، روی سیستم خود <strong>Eclipse Temurin JDK 8</strong> نصب کنید و اسکریپت <span className="font-mono">scripts\build.bat</span> را اجرا نمایید.
          </div>
        </div>
      )}
    </div>
  );
}
