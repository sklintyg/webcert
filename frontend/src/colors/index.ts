// The Tailwind colour map: only the keys the app uses, each an IDS semantic token of the theme on
// <html>, so it follows the theme and its light and dark mode.
export const colors = {
  black: 'var(--ids-color-surface-text-on-default)',
  white: 'var(--ids-color-surface-background-default)',
  error: 'var(--ids-color-feedback-text-error)',
  neutral: {
    20: 'var(--ids-color-surface-text-on-default)',
    40: 'var(--ids-color-surface-border-default)',
    50: 'var(--ids-color-surface-border-default)',
  },
} as const
