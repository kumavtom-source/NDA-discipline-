import React, { useMemo, useState } from 'react';
import {
  Check,
  ChevronDown,
  ChevronRight,
  Copy,
  Download,
  FileCode2,
  Folder,
  FolderOpen,
  Search,
} from 'lucide-react';
import {
  buildFileTree,
  downloadAndroidProjectZip,
  FileTreeNode,
  getAndroidProjectFiles,
  ProjectFile,
} from './lib/androidProjectLoader';
import { ApkBuildGuide } from './components/ApkBuildGuide';
import { SpecVerificationView } from './components/SpecVerificationView';
import { ShieldIconPreview } from './components/ShieldIconPreview';

type WorkspaceView = 'source' | 'build' | 'architecture' | 'icon';

function formatBytes(bytes: number): string {
  if (bytes < 1024) return `${bytes} B`;
  return `${(bytes / 1024).toFixed(1)} KB`;
}

export default function App() {
  const allFiles = useMemo(() => getAndroidProjectFiles(), []);
  const totalLines = useMemo(
    () => allFiles.reduce((acc, f) => acc + f.lineCount, 0),
    [allFiles]
  );

  const [activeView, setActiveView] = useState<WorkspaceView>('source');
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedPath, setSelectedPath] = useState<string>(() => {
    const preferred = allFiles.find((f) => f.path.endsWith('MainActivity.kt'));
    return preferred?.path ?? allFiles[0]?.path ?? '';
  });
  const [expandedDirs, setExpandedDirs] = useState<Record<string, boolean>>(() => {
    const initial: Record<string, boolean> = {};
    allFiles.forEach((f) => {
      const parts = f.path.split('/');
      let acc = '';
      for (let i = 0; i < parts.length - 1; i++) {
        acc = acc ? `${acc}/${parts[i]}` : parts[i];
        initial[acc] = true;
      }
    });
    return initial;
  });
  const [copiedFile, setCopiedFile] = useState(false);
  const [isZipping, setIsZipping] = useState(false);

  const filteredFiles = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    if (!q) return allFiles;
    return allFiles.filter(
      (f) =>
        f.path.toLowerCase().includes(q) ||
        f.section.toLowerCase().includes(q)
    );
  }, [allFiles, searchQuery]);

  const fileTree = useMemo(() => buildFileTree(filteredFiles), [filteredFiles]);

  const selectedFile: ProjectFile | undefined = useMemo(
    () => allFiles.find((f) => f.path === selectedPath) ?? filteredFiles[0],
    [allFiles, filteredFiles, selectedPath]
  );

  const toggleDir = (dirPath: string) => {
    setExpandedDirs((prev) => ({ ...prev, [dirPath]: !prev[dirPath] }));
  };

  const handleCopyFile = async () => {
    if (!selectedFile) return;
    await navigator.clipboard.writeText(selectedFile.content);
    setCopiedFile(true);
    setTimeout(() => setCopiedFile(false), 1800);
  };

  const handleDownloadZip = async () => {
    if (isZipping || allFiles.length === 0) return;
    setIsZipping(true);
    try {
      await downloadAndroidProjectZip(allFiles);
    } finally {
      setIsZipping(false);
    }
  };

  const renderTree = (nodes: FileTreeNode[], depth = 0) => {
    return nodes.map((node) => {
      if (node.isDir) {
        const isOpen = expandedDirs[node.path] ?? true;
        return (
          <div key={node.path}>
            <button
              type="button"
              onClick={() => toggleDir(node.path)}
              style={{ paddingLeft: `${depth * 14 + 10}px` }}
              className="w-full flex items-center gap-1.5 py-1.5 pr-2 text-left text-xs text-[#A9B1A4] hover:text-[#F0F2ED] hover:bg-[#1B221A] rounded transition-colors cursor-pointer"
            >
              {isOpen ? (
                <ChevronDown className="w-3.5 h-3.5 shrink-0 text-[#7A8476]" />
              ) : (
                <ChevronRight className="w-3.5 h-3.5 shrink-0 text-[#7A8476]" />
              )}
              {isOpen ? (
                <FolderOpen className="w-3.5 h-3.5 shrink-0 text-[#8EA358]" />
              ) : (
                <Folder className="w-3.5 h-3.5 shrink-0 text-[#6B7A41]" />
              )}
              <span className="truncate font-mono">{node.name}</span>
            </button>
            {isOpen && <div>{renderTree(node.children, depth + 1)}</div>}
          </div>
        );
      }

      const isSelected = selectedFile?.path === node.path;
      return (
        <button
          key={node.path}
          type="button"
          onClick={() => setSelectedPath(node.path)}
          style={{ paddingLeft: `${depth * 14 + 26}px` }}
          className={`w-full flex items-center gap-1.5 py-1.5 pr-2 text-left text-xs rounded transition-colors cursor-pointer ${
            isSelected
              ? 'bg-[#253022] text-[#F0F2ED] font-medium'
              : 'text-[#C2CABD] hover:bg-[#192018] hover:text-[#F0F2ED]'
          }`}
        >
          <FileCode2
            className={`w-3.5 h-3.5 shrink-0 ${
              isSelected ? 'text-[#9BB062]' : 'text-[#737D6F]'
            }`}
          />
          <span className="truncate font-mono">{node.name}</span>
        </button>
      );
    });
  };

  const navItems: { id: WorkspaceView; label: string }[] = [
    { id: 'source', label: 'Source Files' },
    { id: 'build', label: 'Build APK' },
    { id: 'architecture', label: 'Architecture' },
    { id: 'icon', label: 'App Icon' },
  ];

  return (
    <div className="min-h-screen flex flex-col bg-[#0E110E] text-[#F0F2ED]">
      {/* Strict 3-zone top bar */}
      <header className="h-14 border-b border-[#242D22] bg-[#121612] px-6 flex items-center justify-between gap-8 shrink-0">
        <span className="text-base font-semibold tracking-tight text-[#F0F2ED] whitespace-nowrap shrink-0">
          NDA Discipline Tracker
        </span>

        <nav className="flex items-center gap-6 overflow-x-auto">
          {navItems.map((item) => {
            const active = activeView === item.id;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => setActiveView(item.id)}
                className={`text-sm font-medium py-1 border-b-2 transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
                  active
                    ? 'border-[#8EA358] text-[#F0F2ED]'
                    : 'border-transparent text-[#9BA396] hover:text-[#E5EAE1]'
                }`}
              >
                {item.label}
              </button>
            );
          })}
        </nav>

        <div className="shrink-0">
          <button
            type="button"
            onClick={handleDownloadZip}
            disabled={isZipping}
            className="inline-flex items-center gap-2 px-3.5 py-2 text-xs font-semibold rounded-md bg-[#6B7A41] hover:bg-[#7D8E4E] text-[#0E110E] transition-colors whitespace-nowrap shrink-0 cursor-pointer disabled:opacity-60"
          >
            <Download className="w-3.5 h-3.5" />
            {isZipping ? 'Packaging...' : 'Download Source (.zip)'}
          </button>
        </div>
      </header>

      {/* Main Content Area */}
      {activeView === 'source' && (
        <div className="flex-1 flex flex-col lg:flex-row min-h-0">
          {/* File Tree Sidebar */}
          <aside className="w-full lg:w-80 border-b lg:border-b-0 lg:border-r border-[#242D22] bg-[#131712] flex flex-col shrink-0 lg:max-h-[calc(100vh-3.5rem)]">
            <div className="p-3 border-b border-[#222A20] space-y-2.5">
              <div className="flex items-center justify-between text-xs text-[#8D9688] tabular-nums">
                <span>com.ndadiscipline.tracker</span>
                <span>
                  {allFiles.length} files · {totalLines.toLocaleString()} lines
                </span>
              </div>
              <div className="relative">
                <Search className="w-3.5 h-3.5 text-[#7B8477] absolute left-2.5 top-1/2 -translate-y-1/2 pointer-events-none" />
                <input
                  type="text"
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                  placeholder="Filter Kotlin, Gradle, XML..."
                  aria-label="Filter Android project files"
                  className="w-full pl-8 pr-3 py-1.5 text-xs bg-[#0D100D] border border-[#283126] rounded-md text-[#F0F2ED] placeholder:text-[#6D7669] focus:outline-none focus:border-[#7E914C]"
                />
              </div>
            </div>

            <div className="flex-1 overflow-y-auto p-2 max-h-64 lg:max-h-none">
              {fileTree.length === 0 ? (
                <div className="p-4 text-xs text-[#8D9688] text-center">
                  No matching Android project files found.
                </div>
              ) : (
                renderTree(fileTree)
              )}
            </div>
          </aside>

          {/* Code Viewer Pane */}
          <main className="flex-1 flex flex-col min-w-0 lg:max-h-[calc(100vh-3.5rem)]">
            {selectedFile ? (
              <>
                <div className="px-5 py-3 border-b border-[#242D22] bg-[#151A14] flex flex-wrap items-center justify-between gap-3 shrink-0">
                  <div className="min-w-0">
                    <div className="text-sm font-mono font-medium text-[#F0F2ED] truncate">
                      android-project/{selectedFile.path}
                    </div>
                    <div className="text-xs text-[#8D9688] flex items-center gap-2 mt-0.5 tabular-nums">
                      <span>{selectedFile.section}</span>
                      <span aria-hidden="true">·</span>
                      <span>{selectedFile.lineCount} lines</span>
                      <span aria-hidden="true">·</span>
                      <span>{formatBytes(selectedFile.sizeBytes)}</span>
                    </div>
                  </div>
                  <button
                    type="button"
                    onClick={handleCopyFile}
                    className="inline-flex items-center gap-1.5 px-3 py-1.5 text-xs font-medium rounded-md bg-[#1F261E] hover:bg-[#2A3328] border border-[#313B2F] text-[#E5EAE1] transition-colors cursor-pointer whitespace-nowrap shrink-0"
                  >
                    {copiedFile ? (
                      <>
                        <Check className="w-3.5 h-3.5 text-[#7CA868]" />
                        Copied
                      </>
                    ) : (
                      <>
                        <Copy className="w-3.5 h-3.5" />
                        Copy File
                      </>
                    )}
                  </button>
                </div>

                <div className="flex-1 overflow-auto bg-[#0E110E] p-4">
                  <table className="w-full border-collapse font-mono text-xs leading-relaxed">
                    <tbody>
                      {selectedFile.content.split('\n').map((line, idx) => (
                        <tr key={idx} className="hover:bg-[#151A14]">
                          <td className="select-none text-right pr-4 pl-2 text-[#5D6659] tabular-nums w-12 align-top">
                            {idx + 1}
                          </td>
                          <td className="text-[#DDE3D8] whitespace-pre pr-4">
                            {line || ' '}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </>
            ) : (
              <div className="flex-1 flex items-center justify-center p-8 text-sm text-[#8D9688]">
                Select any file from the Android project tree to inspect its source code.
              </div>
            )}
          </main>
        </div>
      )}

      {activeView === 'build' && (
        <main className="flex-1 overflow-y-auto">
          <ApkBuildGuide onDownloadZip={handleDownloadZip} fileCount={allFiles.length} />
        </main>
      )}

      {activeView === 'architecture' && (
        <main className="flex-1 overflow-y-auto">
          <SpecVerificationView />
        </main>
      )}

      {activeView === 'icon' && (
        <main className="flex-1 overflow-y-auto">
          <ShieldIconPreview />
        </main>
      )}
    </div>
  );
}
