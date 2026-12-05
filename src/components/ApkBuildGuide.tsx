import React, { useState } from 'react';
import { Check, Copy, Download, Terminal } from 'lucide-react';

interface ApkBuildGuideProps {
  onDownloadZip: () => void;
  fileCount: number;
}

interface BuildStep {
  number: string;
  title: string;
  summary: string;
  details: string[];
  command?: string;
}

const BUILD_STEPS: BuildStep[] = [
  {
    number: '01',
    title: 'Open the Project in Android Studio',
    summary: 'Extract the downloaded source archive and open the root Gradle folder.',
    details: [
      'Click "Download Source (.zip)" in the top bar to save NDADisciplineTracker-AndroidStudio-Source.zip (contains the native Android Studio source folder — not an APK itself).',
      'Unzip the archive to a clean path such as C:\\Projects\\NDADisciplineTracker or ~/Projects/NDADisciplineTracker.',
      'Open Android Studio Ladybug (2024.2.1 or newer), choose Open, and select the NDADisciplineTracker folder containing settings.gradle.kts.',
    ],
  },
  {
    number: '02',
    title: 'Sync Gradle & Confirm JDK 17',
    summary: 'Ensure Gradle 8.9 runs with JetBrains Runtime 17.',
    details: [
      'Open Settings → Build, Execution, Deployment → Build Tools → Gradle and verify Gradle JDK is set to jbr-17.',
      'Click File → Sync Project with Gradle Files. If using the terminal before Gradle wrapper scripts are bootstrapped, generate the wrapper once:',
    ],
    command: 'gradle wrapper --gradle-version 8.9',
  },
  {
    number: '03',
    title: 'Resolve Dependencies & Android SDK 35',
    summary: 'Download Maven artifacts from Google Maven and Maven Central.',
    details: [
      'Ensure Android SDK Platform 35 and Android SDK Build-Tools 35.0.0 are installed under Tools → SDK Manager.',
      'Gradle resolves Jetpack Compose BOM 2024.11.00, Room 2.6.1 + KSP, DataStore 1.1.1, Navigation Compose 2.8.4, and Vico 1.15.0 automatically from gradle/libs.versions.toml.',
      'Wait until the Build output reports CONFIGURE SUCCESSFUL. Once compiled, the installed APK operates 100% offline.',
    ],
  },
  {
    number: '04',
    title: 'Build & Verify Unit Tests + Debug APK',
    summary: 'Verify Kotlin compilation, Room KSP code generation, and scoring/streak unit tests.',
    details: [
      'Run the unit test suite (ScoreCalculatorTest and StreakCalculatorTest) and assemble a debug APK:',
      'Output debug APK path: app/build/outputs/apk/debug/app-debug.apk',
    ],
    command: './gradlew testDebugUnitTest assembleDebug',
  },
  {
    number: '05',
    title: 'Generate a Signed Release APK',
    summary: 'Compile a minified, resource-shrunk, signed .apk ready for Android devices.',
    details: [
      'In Android Studio, go to Build → Generate Signed App Bundle or APK → select APK (not AAB) → Next.',
      'Create a new .jks keystore (e.g., nda-release.jks, key alias nda_key), select the release build variant, and click Create.',
      'Android Studio outputs the genuine signed APK at app/release/app-release.apk. Alternatively, build and sign via CLI:',
    ],
    command:
      'keytool -genkeypair -v -keystore nda-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias nda_key\n./gradlew assembleRelease\nzipalign -p -f -v 4 app/build/outputs/apk/release/app-release-unsigned.apk app-release-aligned.apk\napksigner sign --ks nda-release.jks --ks-key-alias nda_key --out NDA-Discipline-Tracker-v1.0.apk app-release-aligned.apk',
  },
  {
    number: '06',
    title: 'Install the APK on an Android Phone',
    summary: 'Deploy onto any Android 8.0 (API 26) or newer handset.',
    details: [
      'Direct transfer: Copy app-release.apk (or NDA-Discipline-Tracker-v1.0.apk) to your phone, tap it in Files, enable "Allow from this source" if prompted, and tap Install.',
      'USB / ADB install: Enable USB Debugging in Developer Options on your phone and run:',
    ],
    command: 'adb install -r app/release/app-release.apk',
  },
];

export const ApkBuildGuide: React.FC<ApkBuildGuideProps> = ({ onDownloadZip, fileCount }) => {
  const [copiedStep, setCopiedStep] = useState<string | null>(null);

  const handleCopy = async (stepNumber: string, text: string) => {
    await navigator.clipboard.writeText(text);
    setCopiedStep(stepNumber);
    setTimeout(() => setCopiedStep(null), 1800);
  };

  return (
    <div className="max-w-5xl mx-auto px-6 py-10 space-y-8">
      <div className="flex flex-col md:flex-row md:items-end justify-between gap-4 border-b border-[#242D22] pb-6">
        <div className="space-y-2">
          <h1 className="text-3xl font-semibold tracking-tight text-[#F0F2ED]">
            Compile & Sign Native Android APK
          </h1>
          <p className="text-sm text-[#A9B1A4] max-w-2xl leading-relaxed">
            This browser environment does not include the Android SDK or JDK toolchain, so the final
            binary <span className="font-mono text-[#D6DDD1]">.apk</span> must be compiled locally in
            Android Studio from the {fileCount} native Kotlin, Gradle, and XML source files in this workspace.
          </p>
        </div>
        <button
          onClick={onDownloadZip}
          className="inline-flex items-center gap-2 px-4 py-2.5 text-sm font-medium rounded-md bg-[#6B7A41] hover:bg-[#7A8B4B] text-[#0E110E] transition-colors whitespace-nowrap shrink-0 cursor-pointer"
        >
          <Download className="w-4 h-4" />
          Download Android Studio Source (.zip)
        </button>
      </div>

      <div className="space-y-4">
        {BUILD_STEPS.map((step) => (
          <section
            key={step.number}
            className="bg-[#161B15] border border-[#283126] rounded-lg p-6 space-y-4"
          >
            <div className="flex items-baseline gap-3">
              <span className="font-mono text-sm font-semibold text-[#8EA358] tabular-nums">
                {step.number}.
              </span>
              <div>
                <h2 className="text-lg font-semibold text-[#F0F2ED]">{step.title}</h2>
                <p className="text-xs text-[#949E8F] mt-0.5">{step.summary}</p>
              </div>
            </div>

            <ul className="space-y-2 text-sm text-[#CDD4C8] pl-7 list-disc">
              {step.details.map((detail, idx) => (
                <li key={idx} className="leading-relaxed">
                  {detail}
                </li>
              ))}
            </ul>

            {step.command && (
              <div className="bg-[#0D100D] border border-[#242D22] rounded-md overflow-hidden">
                <div className="flex items-center justify-between px-3.5 py-2 border-b border-[#1E261D] text-xs text-[#8D9688]">
                  <span className="inline-flex items-center gap-1.5 font-mono">
                    <Terminal className="w-3.5 h-3.5" />
                    Terminal
                  </span>
                  <button
                    onClick={() => handleCopy(step.number, step.command!)}
                    className="inline-flex items-center gap-1.5 text-[#B5BDB1] hover:text-white transition-colors cursor-pointer whitespace-nowrap"
                  >
                    {copiedStep === step.number ? (
                      <>
                        <Check className="w-3.5 h-3.5 text-[#7CA868]" />
                        Copied
                      </>
                    ) : (
                      <>
                        <Copy className="w-3.5 h-3.5" />
                        Copy
                      </>
                    )}
                  </button>
                </div>
                <pre className="p-3.5 text-xs font-mono text-[#E0E6DC] overflow-x-auto leading-relaxed">
                  {step.command}
                </pre>
              </div>
            )}
          </section>
        ))}
      </div>
    </div>
  );
};
