// PlantCare nature-inspired design tokens (green / cream / white).
export const colors = {
  forest: '#1B4332',      // headings, primary dark
  primary: '#2D6A4F',     // buttons, active tab
  leaf: '#40916C',
  mint: '#95D5B2',
  mintSoft: '#D8F3DC',
  cream: '#FAF6EE',       // app background
  creamDeep: '#F1EADB',
  white: '#FFFFFF',
  text: '#1F2D24',
  textMuted: '#5F7266',
  border: '#E4DED0',
  danger: '#B23A3A',
  dangerSoft: '#FBE9E7',
  warning: '#B7791F',
  warningSoft: '#FDF3DC',
  info: '#2B6CB0',
  infoSoft: '#E6F0FA',
  shadow: '#1B4332',
} as const;

export const radius = { sm: 10, md: 16, lg: 22, xl: 28, pill: 999 } as const;
export const space = { xs: 4, sm: 8, md: 12, lg: 16, xl: 20, xxl: 28 } as const;

export const type = {
  hero: { fontSize: 28, fontWeight: '800' as const, color: colors.forest, letterSpacing: -0.4 },
  title: { fontSize: 21, fontWeight: '800' as const, color: colors.forest },
  subtitle: { fontSize: 16, fontWeight: '700' as const, color: colors.text },
  body: { fontSize: 15, color: colors.text, lineHeight: 22 },
  small: { fontSize: 13, color: colors.textMuted, lineHeight: 19 },
  urdu: { fontSize: 17, color: colors.text, lineHeight: 32, textAlign: 'right' as const, writingDirection: 'rtl' as const },
};

export const shadow = {
  shadowColor: colors.shadow,
  shadowOpacity: 0.08,
  shadowRadius: 12,
  shadowOffset: { width: 0, height: 4 },
  elevation: 3,
} as const;
