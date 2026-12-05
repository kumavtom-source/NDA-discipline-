import JSZip from 'jszip';

export interface ProjectFile {
  path: string;
  name: string;
  content: string;
  extension: string;
  lineCount: number;
  sizeBytes: number;
  section: string;
}

export interface FileTreeNode {
  name: string;
  path: string;
  isDir: boolean;
  children: FileTreeNode[];
  file?: ProjectFile;
}

const rawModules = import.meta.glob('/android-project/**/*', {
  query: '?raw',
  import: 'default',
  eager: true,
}) as Record<string, string>;

function inferSection(relPath: string): string {
  if (relPath.endsWith('.gradle.kts') || relPath.startsWith('gradle/') || relPath === 'gradle.properties' || relPath.endsWith('.pro')) {
    return 'Gradle & Build';
  }
  if (relPath.includes('/res/') || relPath.endsWith('AndroidManifest.xml')) {
    return 'Manifest & Resources';
  }
  if (relPath.includes('/data/')) {
    return 'Room DB & DataStore';
  }
  if (relPath.includes('/domain/')) {
    return 'Domain, Scoring & Exports';
  }
  if (relPath.includes('/notifications/')) {
    return 'Notifications';
  }
  if (relPath.includes('/ui/screens/')) {
    return 'Compose Screens';
  }
  if (relPath.includes('/ui/viewmodel/')) {
    return 'MVVM ViewModels';
  }
  if (relPath.includes('/ui/')) {
    return 'Theme, Nav & Components';
  }
  if (relPath.includes('/src/test/')) {
    return 'Unit Tests';
  }
  if (relPath === 'README.md') {
    return 'Documentation';
  }
  return 'App Entry & DI';
}

export function getAndroidProjectFiles(): ProjectFile[] {
  return Object.entries(rawModules)
    .map(([fullPath, content]) => {
      const path = fullPath.replace(/^\/android-project\//, '');
      const segments = path.split('/');
      const name = segments[segments.length - 1] ?? path;
      const dotIdx = name.lastIndexOf('.');
      const extension = dotIdx >= 0 ? name.slice(dotIdx + 1).toLowerCase() : '';
      const lineCount = content.split('\n').length;
      const sizeBytes = new TextEncoder().encode(content).length;
      return {
        path,
        name,
        content,
        extension,
        lineCount,
        sizeBytes,
        section: inferSection(path),
      };
    })
    .sort((a, b) => a.path.localeCompare(b.path));
}

export function buildFileTree(files: ProjectFile[]): FileTreeNode[] {
  const root: FileTreeNode[] = [];

  for (const file of files) {
    const parts = file.path.split('/');
    let currentLevel = root;
    let runningPath = '';

    parts.forEach((part, index) => {
      runningPath = runningPath ? `${runningPath}/${part}` : part;
      const isFile = index === parts.length - 1;
      let existing = currentLevel.find((node) => node.name === part);
      if (!existing) {
        existing = {
          name: part,
          path: runningPath,
          isDir: !isFile,
          children: [],
          file: isFile ? file : undefined,
        };
        currentLevel.push(existing);
      }
      currentLevel = existing.children;
    });
  }

  const sortNodes = (nodes: FileTreeNode[]) => {
    nodes.sort((a, b) => {
      if (a.isDir !== b.isDir) return a.isDir ? -1 : 1;
      return a.name.localeCompare(b.name);
    });
    nodes.forEach((n) => sortNodes(n.children));
  };

  sortNodes(root);
  return root;
}

export async function downloadAndroidProjectZip(files: ProjectFile[]): Promise<void> {
  const zip = new JSZip();
  const rootFolder = zip.folder('NDADisciplineTracker');
  if (!rootFolder) return;

  for (const file of files) {
    rootFolder.file(file.path, file.content);
  }

  const blob = await zip.generateAsync({ type: 'blob' });
  const url = URL.createObjectURL(blob);
  const anchor = document.createElement('a');
  anchor.href = url;
  anchor.download = 'NDADisciplineTracker-AndroidStudio-Source.zip';
  document.body.appendChild(anchor);
  anchor.click();
  document.body.removeChild(anchor);
  URL.revokeObjectURL(url);
}
