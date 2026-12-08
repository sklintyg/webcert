export const replaceDecimalSeparator = (text: string): string => {
  return text.replace(/\./gm, ',')
}

interface FilterUnsupportedCharactersResult {
  sanitized: string
  hasRemovedCharacters: boolean
}

/**
 * Characters outside ISO-8859-1 that are replaced by an ISO-8859-1 equivalent instead of being
 * removed, so that e.g. "1–2 veckor" does not become "12 veckor". Deleting an entry makes that
 * character fall back to being removed.
 */
const REPLACEMENTS = new Map<string, string>([
  // Dashes (from the ticket)
  ['\u2010', '-'], // HYPHEN
  ['\u2011', '-'], // NON-BREAKING HYPHEN
  ['\u2012', '-'], // FIGURE DASH
  ['\u2013', '-'], // EN DASH
  ['\u2014', '-'], // EM DASH
  ['\u2015', '-'], // HORIZONTAL BAR
  ['\u2212', '-'], // MINUS SIGN
  ['\u2022', '-'], // BULLET
  // Commas (from the ticket)
  ['\u060C', ','], // ARABIC COMMA
  ['\uFF0C', ','], // FULLWIDTH COMMA
  ['\u201A', ','], // SINGLE LOW-9 QUOTATION MARK
  // Commas (addition: look-alikes from PDFs and CJK or Arabic input)
  ['\uFE50', ','], // SMALL COMMA
  ['\uFE51', ','], // SMALL IDEOGRAPHIC COMMA
  ['\u3001', ','], // IDEOGRAPHIC COMMA
  ['\uFF64', ','], // HALFWIDTH IDEOGRAPHIC COMMA
  ['\u066B', ','], // ARABIC DECIMAL SEPARATOR
  // Periods (from the ticket)
  ['\uFF0E', '.'], // FULLWIDTH FULL STOP
  ['\u2024', '.'], // ONE DOT LEADER
  // Single quotes (addition: typographic quotes, e.g. from Word)
  ['\u2018', "'"], // LEFT SINGLE QUOTATION MARK
  ['\u2019', "'"], // RIGHT SINGLE QUOTATION MARK
  ['\u201B', "'"], // SINGLE HIGH-REVERSED-9 QUOTATION MARK
  ['\u2032', "'"], // PRIME
  // Double quotes (addition: typographic quotes, e.g. from Word)
  ['\u201C', '"'], // LEFT DOUBLE QUOTATION MARK
  ['\u201D', '"'], // RIGHT DOUBLE QUOTATION MARK
  ['\u201E', '"'], // DOUBLE LOW-9 QUOTATION MARK
  ['\u201F', '"'], // DOUBLE HIGH-REVERSED-9 QUOTATION MARK
  ['\u2033', '"'], // DOUBLE PRIME
  // Spaces (addition: every Unicode space separator outside ISO-8859-1 but OGHAM SPACE MARK)
  ['\u2000', ' '], // EN QUAD
  ['\u2001', ' '], // EM QUAD
  ['\u2002', ' '], // EN SPACE
  ['\u2003', ' '], // EM SPACE
  ['\u2004', ' '], // THREE-PER-EM SPACE
  ['\u2005', ' '], // FOUR-PER-EM SPACE
  ['\u2006', ' '], // SIX-PER-EM SPACE
  ['\u2007', ' '], // FIGURE SPACE
  ['\u2008', ' '], // PUNCTUATION SPACE
  ['\u2009', ' '], // THIN SPACE
  ['\u200A', ' '], // HAIR SPACE
  ['\u202F', ' '], // NARROW NO-BREAK SPACE
  ['\u205F', ' '], // MEDIUM MATHEMATICAL SPACE
  ['\u3000', ' '], // IDEOGRAPHIC SPACE
])

/**
 * Filters out characters not supported by ISO-8859-1 or unsuitable for
 * certificate text fields (e.g. emojis, tabs, hidden Unicode formatting).
 *
 * Dashes, commas, periods, typographic quotes and spaces outside ISO-8859-1 are
 * first replaced by their ISO-8859-1 equivalent (see REPLACEMENTS).
 * A replaced character does not count as removed: it does not set hasRemovedCharacters.
 *
 * Allowed code points:
 *   0x0A (\n) – newline, needed in multi-line fields
 *   0x0D (\r) – carriage return
 *   0x20–0x7E – standard printable ASCII
 *   0xA0–0xFF – Latin-1 supplement
 */
export const filterUnsupportedCharacters = (text: string): FilterUnsupportedCharactersResult => {
  let hasRemovedCharacters = false
  const sanitized = Array.from(text)
    .map((char) => {
      const replacement = REPLACEMENTS.get(char)
      if (replacement !== undefined) {
        return replacement
      }
      const code = char.codePointAt(0) ?? 0
      const isAllowed =
        code === 0x0a || // newline
        code === 0x0d || // carriage return
        code === 0x09 || // horizontal tab
        (code >= 0x20 && code <= 0x7e) || // standard ASCII printable
        (code >= 0xa0 && code <= 0xff) // Latin-1 supplement
      if (!isAllowed) {
        hasRemovedCharacters = true
        return ''
      }
      return char
    })
    .join('')
  return { sanitized, hasRemovedCharacters }
}
