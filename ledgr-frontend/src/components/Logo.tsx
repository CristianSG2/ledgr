interface LogoProps {
  size?: number;
  className?: string;
}

export function LogoMark({ size = 28, className }: LogoProps) {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 32 32"
      fill="none"
      aria-hidden
      className={className}
    >
      <path
        d="M7 6v19h18"
        stroke="currentColor"
        strokeWidth="2.5"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
      <rect x="11" y="17" width="4" height="8" rx="1" fill="currentColor" />
      <rect x="19" y="12" width="4" height="13" rx="1" fill="currentColor" />
    </svg>
  );
}

export function LogoFull({ size = 28, className }: LogoProps) {
  return (
    <div
      style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}
      className={className}
    >
      <LogoMark size={size} />
      <span style={{ fontSize: '1.35rem', fontWeight: 700, letterSpacing: '0.5px', lineHeight: 1 }}>
        Ledgr
      </span>
    </div>
  );
}
