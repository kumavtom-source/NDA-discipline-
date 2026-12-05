import React from 'react';

const RULE_CATEGORIES = [
  {
    code: 'A',
    name: 'Personal Conduct',
    rules: [
      'No hands in pockets during formal situations.',
      'Maintain balanced body weight while standing at attention.',
      'Maintain upright posture.',
      'Avoid unnecessary leaning against walls.',
      'Walk with awareness.',
      'Maintain appropriate eye contact.',
      'Keep clothes neat.',
      'Keep shoes clean.',
      'Keep belongings organised.',
      'Never litter.',
    ],
  },
  {
    code: 'B',
    name: 'Mental Discipline',
    rules: [
      "Don't make excuses for avoidable mistakes.",
      'Accept constructive criticism.',
      'Speak clearly.',
      'Speak respectfully.',
      "Don't interrupt unnecessarily.",
      'Take responsibility for actions.',
      'Fulfil promises.',
      'Control unnecessary phone usage.',
      'Remain calm under ordinary pressure.',
      'Finish tasks you start.',
    ],
  },
  {
    code: 'C',
    name: 'Academic Discipline',
    rules: [
      'Complete daily study targets.',
      'Practise Mathematics according to the plan.',
      'Revise previous topics.',
      'Practise NDA questions.',
      'Complete school assignments.',
      'Keep study materials organised.',
      'Avoid unnecessary distractions.',
    ],
  },
  {
    code: 'D',
    name: 'Physical Discipline',
    rules: [
      'Complete planned physical training.',
      'Maintain correct exercise technique.',
      'Follow a consistent sleep schedule.',
      'Maintain personal hygiene.',
      'Follow planned recovery days.',
      'Maintain a balanced diet.',
      'Track running progress.',
    ],
  },
];

const ARCHITECTURE_ROWS = [
  {
    layer: 'Identity & Build',
    implementation: 'com.ndadiscipline.tracker · Version 1.0 · minSdk 26 / targetSdk 35 · Portrait locked',
    files: 'app/build.gradle.kts, AndroidManifest.xml',
  },
  {
    layer: 'Room Persistence',
    implementation: '4 normalized tables (rules, daily_inspections, inspection_entries, correction_history) with UNIQUE(dateEpochDay) and MIGRATION_1_2',
    files: 'AppDatabase.kt, DatabaseMigrations.kt, RuleDao.kt, InspectionDao.kt',
  },
  {
    layer: 'Scoring Engine',
    implementation: '(Completed / Applicable) × 100 excluding N/A from denominator; 5 exact assessment bands; zero auto-ticking',
    files: 'ScoreCalculator.kt, ScoreAssessment.kt',
  },
  {
    layer: 'Anti-Tamper Streaks',
    implementation: 'Tracks current & longest streaks across calendar days; detects manual date rollbacks & jumps via SystemClock.elapsedRealtime() + DataStore anchors',
    files: 'StreakCalculator.kt, ClockIntegrityGuard.kt, UserPreferencesRepository.kt',
  },
  {
    layer: 'Locked Edits & Audit',
    implementation: 'One submitted inspection per calendar day; locked on submit with explicit Edit mode requiring a reason logged to CorrectionHistoryEntity',
    files: 'InspectionViewModel.kt, InspectScreen.kt, DailyReportScreen.kt',
  },
  {
    layer: 'Charts & Reports',
    implementation: 'Weekly column & monthly line graphs using Vico compose-m3 1.15.0; interactive calendar; offline PdfDocument & RFC-4180 CSV export via FileProvider',
    files: 'ScoreCharts.kt, ReportsScreen.kt, PdfReportExporter.kt, CsvReportExporter.kt',
  },
  {
    layer: 'Local Reminders',
    implementation: 'Optional Morning, Evening, and Missed-Inspection AlarmManager notifications with Android 13+ permission check & reboot persistence',
    files: 'ReminderScheduler.kt, ReminderReceiver.kt, BootCompletedReceiver.kt',
  },
];

export const SpecVerificationView: React.FC = () => {
  return (
    <div className="max-w-5xl mx-auto px-6 py-10 space-y-10">
      <div className="space-y-2">
        <h1 className="text-3xl font-semibold tracking-tight text-[#F0F2ED]">
          Native Architecture & Rule Inventory
        </h1>
        <p className="text-sm text-[#A9B1A4] max-w-2xl leading-relaxed">
          Complete technical specification of the generated Kotlin, Jetpack Compose, Room, and DataStore
          codebase, including all 34 pre-seeded discipline rules.
        </p>
      </div>

      <section className="space-y-3">
        <h2 className="text-lg font-semibold text-[#F0F2ED]">System Architecture Matrix</h2>
        <div className="bg-[#161B15] border border-[#283126] rounded-lg overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b border-[#283126] text-xs font-medium text-[#8D9688]">
                  <th className="py-3 px-4 w-44">Subsystem</th>
                  <th className="py-3 px-4">Implementation</th>
                  <th className="py-3 px-4 w-64">Primary Kotlin Files</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-[#222A20] text-sm">
                {ARCHITECTURE_ROWS.map((row) => (
                  <tr key={row.layer} className="hover:bg-[#1B221A] transition-colors">
                    <td className="py-3 px-4 font-medium text-[#F0F2ED] align-top whitespace-nowrap">
                      {row.layer}
                    </td>
                    <td className="py-3 px-4 text-[#C6CEC0] align-top leading-relaxed">
                      {row.implementation}
                    </td>
                    <td className="py-3 px-4 font-mono text-xs text-[#9AA891] align-top">
                      {row.files}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </section>

      <section className="space-y-3">
        <div className="flex items-baseline justify-between">
          <h2 className="text-lg font-semibold text-[#F0F2ED]">
            Pre-Seeded Discipline Standards (34 Default Rules)
          </h2>
          <span className="text-xs text-[#8D9688] tabular-nums">
            Seeded once on Room creation · Default state: Incomplete
          </span>
        </div>
        <div className="grid grid-cols-1 md:grid-cols-2 gap-5">
          {RULE_CATEGORIES.map((category) => (
            <div
              key={category.code}
              className="bg-[#161B15] border border-[#283126] rounded-lg p-5 space-y-3"
            >
              <div className="flex items-baseline justify-between border-b border-[#242D22] pb-2.5">
                <h3 className="text-sm font-semibold text-[#F0F2ED]">
                  {category.code}. {category.name}
                </h3>
                <span className="text-xs font-mono text-[#8EA358] tabular-nums">
                  {category.rules.length} rules
                </span>
              </div>
              <ol className="space-y-1.5 text-sm text-[#C6CEC0]">
                {category.rules.map((rule, idx) => (
                  <li key={idx} className="flex gap-2.5 leading-snug">
                    <span className="font-mono text-xs text-[#7F887A] tabular-nums w-5 shrink-0 pt-0.5">
                      {String(idx + 1).padStart(2, '0')}.
                    </span>
                    <span>{rule}</span>
                  </li>
                ))}
              </ol>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
};
