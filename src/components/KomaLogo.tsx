interface KomaLogoProps {
  size?: number;
  className?: string;
}

export function KomaLogo({ size = 40, className = '' }: KomaLogoProps) {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 64 64"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      className={className}
      aria-label="KOMA logo"
    >
      <path
        d="M16 4H48L60 16V48L48 60H16L4 48V16L16 4Z"
        fill="#0F0F17"
        stroke="#7C3AED"
        strokeWidth="3"
      />
      <rect x="20" y="18" width="6.5" height="28" rx="1" fill="#F2F2F8" />
      <path d="M29.5 32L42.5 18H49.5L35.5 32H29.5Z" fill="#A855F7" />
      <path d="M29.5 32H35.5L49.5 46H42.5L29.5 32Z" fill="#ECECF2" />
    </svg>
  );
}
