/**
 * The SRS charts' shared look: the risk bar chart's and the national statistics' line chart's. Every
 * colour is an IDS token, so the charts follow the theme and its light and dark mode; each is set
 * through `style`, where a CSS variable resolves, not through an SVG attribute.
 */

const BAR_FILLS = ['var(--ids-color-chart-1)', 'var(--ids-color-chart-2)', 'var(--ids-color-chart-3)']

export const SRS_CHART_TEXT_COLOR = 'var(--ids-color-surface-text-on-default)'
export const SRS_CHART_LINE_COLOR = 'var(--ids-color-surface-border-default)'
export const SRS_CHART_VALUE_BOX_COLOR = 'var(--ids-color-surface-background-alternative)'
/** The statistics line, in the first bar's colour. */
export const SRS_CHART_SERIES_COLOR = BAR_FILLS[0]

// Every text in the charts is 12 px, below IDS's smallest text step (14 px), so that the ticks, the
// values, the risk levels and the tooltips fit the side panel's width and leave the bars room.
export const SRS_CHART_LABEL_TEXT = { fill: SRS_CHART_TEXT_COLOR, fontSize: '0.75rem', fontFamily: 'var(--ids-font-family-small-text)' }

const AXIS_LINE = { style: { stroke: SRS_CHART_TEXT_COLOR } }

/** Both charts' axes: the line and the ticks in the text colour, the tick labels in the charts' text. */
export const SRS_CHART_AXIS_PROPS = { axisLine: AXIS_LINE, tickLine: AXIS_LINE, tick: { style: SRS_CHART_LABEL_TEXT } }

/** The y axis's width, which holds "100%" at 12 px and its tick. */
export const SRS_CHART_Y_AXIS_WIDTH = 44

/**
 * The bars' fills in the order the chart draws its bars, by position: the first bar in chart colour
 * 1, the second in 2 and a renewal's third in 3. A first certificate draws the average and the
 * current risk; a renewal the average, the previous and the current risk.
 */
export const getRiskBarFills = (isCertificateRenewal: boolean) => BAR_FILLS.slice(0, isCertificateRenewal ? 3 : 2)

/**
 * The charts' tooltip box, Figma 1149:30701 (IDS "Tooltip"): IDS's elevated surface, its 3 px border
 * and elevated shadow, with 4/12 px padding, less than Figma's 8/20, and 12/16 px text, below IDS's
 * smallest step, so that it covers less of the chart. Recharts places it.
 */
export const SRS_CHART_TOOLTIP_CLASSES =
  'text-[0.75rem] leading-4 ids-px-3 ids-py-1 rounded-[var(--IDS-BORDER-RADIUS-MEDIUM)] border-[3px] border-solid border-[color:var(--ids-color-surface-border-elevated-2)] bg-[color:var(--ids-color-surface-background-elevated-2)] text-[color:var(--ids-color-surface-text-on-elevated-2)] [box-shadow:var(--IDS-BOX-SHADOW-ELEVATED-1)]'
