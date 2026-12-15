/* At 1279 px and below the date fields go under their checkbox, left-aligned with it; from 1280 px they sit beside
   it at the row's right end. 1279 px is IDS's own breakpoint (its max-width: 1279px), so the form switches where
   IDS's layout does. Both cards switch here, Bedömning's periods and Grund för medicinskt underlag's dates, every
   item of a card at once. In 7804 Grund's widest row fits beside down to about 1228 px; Bedömning's "100 procent"
   wraps to two lines beside its checkbox from 1285 px down to 1280 px. */
export const DATES_UNDER_CHECKBOX = '@media (max-width: 1279px)'
