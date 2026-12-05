import React from 'react';

function TacticalShieldSvg({ className = 'w-16 h-16' }: { className?: string }) {
  return (
    <svg
      viewBox="0 0 108 108"
      className={className}
      role="img"
      aria-label="NDA Discipline Tracker original tactical shield emblem"
    >
      <rect width="108" height="108" fill="#141714" />
      <path
        d="M14,24 L14,14 L24,14 M84,14 L94,14 L94,24 M94,84 L94,94 L84,94 M24,94 L14,94 L14,84"
        fill="none"
        stroke="#222821"
        strokeWidth="1.2"
      />
      <path
        d="M54,23 L78,31 L78,54 C78,68.5 67.5,79.8 54,85 C40.5,79.8 30,68.5 30,54 L30,31 Z"
        fill="#4E5D36"
      />
      <path
        d="M54,27 L74,33.8 L74,53.8 C74,66.2 65.2,76.0 54,80.6 C42.8,76.0 34,66.2 34,53.8 L34,33.8 Z"
        fill="#6B7A41"
        stroke="#9AA96E"
        strokeWidth="1.5"
      />
      <path
        d="M54,37 L56.8,44.4 L64.7,44.7 L58.5,49.5 L60.6,57.1 L54,52.7 L47.4,57.1 L49.5,49.5 L43.3,44.7 L51.2,44.4 Z"
        fill="#F2F4F0"
      />
      <path
        d="M43,62.5 L54,70 L65,62.5"
        fill="none"
        stroke="#DDE3D5"
        strokeWidth="2.8"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
    </svg>
  );
}

export const ShieldIconPreview: React.FC = () => {
  return (
    <div className="max-w-5xl mx-auto px-6 py-10 space-y-10">
      <div className="space-y-2">
        <h1 className="text-3xl font-semibold tracking-tight text-[#F0F2ED]">
          Adaptive Android Launcher Icon
        </h1>
        <p className="text-sm text-[#A9B1A4] max-w-2xl leading-relaxed">
          Original geometric olive-green shield centered inside the Android 108dp adaptive icon safe zone
          (66dp inner diameter). Delivered as resolution-independent XML vector drawables supporting Android
          8.0+ adaptive masks and Android 13+ Material You monochrome theming.
        </p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div className="bg-[#161B15] border border-[#283126] rounded-lg p-6 flex flex-col items-center justify-between gap-6">
          <div className="w-32 h-32 rounded-[28px] overflow-hidden border border-[#344031]">
            <TacticalShieldSvg className="w-full h-full" />
          </div>
          <div className="text-center space-y-1">
            <div className="text-sm font-medium text-[#F0F2ED]">Adaptive Squircle</div>
            <div className="text-xs text-[#8D9688] font-mono">mipmap-anydpi-v26/ic_launcher.xml</div>
          </div>
        </div>

        <div className="bg-[#161B15] border border-[#283126] rounded-lg p-6 flex flex-col items-center justify-between gap-6">
          <div className="w-32 h-32 rounded-full overflow-hidden border border-[#344031]">
            <TacticalShieldSvg className="w-full h-full" />
          </div>
          <div className="text-center space-y-1">
            <div className="text-sm font-medium text-[#F0F2ED]">Round Launcher Mask</div>
            <div className="text-xs text-[#8D9688] font-mono">mipmap-anydpi-v26/ic_launcher_round.xml</div>
          </div>
        </div>

        <div className="bg-[#161B15] border border-[#283126] rounded-lg p-6 flex flex-col items-center justify-between gap-6">
          <div className="flex items-center gap-6 py-8">
            <div className="w-12 h-12 rounded-xl overflow-hidden border border-[#344031]">
              <TacticalShieldSvg className="w-full h-full" />
            </div>
            <div className="w-9 h-9 rounded-lg overflow-hidden border border-[#344031]">
              <TacticalShieldSvg className="w-full h-full" />
            </div>
            <div className="w-7 h-7 rounded-md bg-[#1F261E] border border-[#344031] flex items-center justify-center">
              <svg viewBox="0 0 24 24" className="w-4 h-4 fill-[#F0F2ED]" aria-hidden="true">
                <path d="M12,2 L20,5 V11.5 C20,16.5 16.5,20.4 12,22 C7.5,20.4 4,16.5 4,11.5 V5 L12,2 Z M12,4.3 L6,6.5 V11.5 C6,15.3 8.6,18.4 12,19.8 C15.4,18.4 18,15.3 18,11.5 V6.5 L12,4.3 Z M12,7.2 L13.1,10.1 L16.2,10.2 L13.7,12.1 L14.6,15.1 L12,13.4 L9.4,15.1 L10.3,12.1 L7.8,10.2 L10.9,10.1 Z" />
              </svg>
            </div>
          </div>
          <div className="text-center space-y-1">
            <div className="text-sm font-medium text-[#F0F2ED]">Small-Size & Notification Scale</div>
            <div className="text-xs text-[#8D9688] font-mono">48dp · 36dp · 24dp status icon</div>
          </div>
        </div>
      </div>

      <div className="bg-[#161B15] border border-[#283126] rounded-lg p-6">
        <h2 className="text-base font-semibold text-[#F0F2ED] mb-4">Palette Specification</h2>
        <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-6 gap-4">
          {[
            { name: 'Primary Olive', hex: '#6B7A41' },
            { name: 'Army Secondary', hex: '#4A5833' },
            { name: 'Muted Accent', hex: '#98AA68' },
            { name: 'Charcoal Canvas', hex: '#101310' },
            { name: 'Green-Grey Card', hex: '#1F261E' },
            { name: 'Primary Text', hex: '#F2F4F0' },
          ].map((swatch) => (
            <div key={swatch.hex} className="space-y-2">
              <div
                className="h-12 rounded-md border border-[#313B2F]"
                style={{ backgroundColor: swatch.hex }}
              />
              <div className="text-xs font-medium text-[#F0F2ED]">{swatch.name}</div>
              <div className="text-xs font-mono text-[#8D9688] tabular-nums">{swatch.hex}</div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};
