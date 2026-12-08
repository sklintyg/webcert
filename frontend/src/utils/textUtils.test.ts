import { filterUnsupportedCharacters, replaceDecimalSeparator } from './textUtils'

describe('Text utils tests', () => {
  it('should return comma instead of dot', () => {
    const numberWithComma = replaceDecimalSeparator('1.5')

    expect(numberWithComma).toBe('1,5')
  })
})

describe('filterUnsupportedCharacters', () => {
  it.each([
    {
      description: 'pass through plain ASCII text unchanged',
      input: 'Hello, World!',
      expected: 'Hello, World!',
      removed: false,
    },
    {
      description: 'pass through Latin-1 supplement characters (e.g. Swedish letters)',
      input: 'åäöÅÄÖéàü',
      expected: 'åäöÅÄÖéàü',
      removed: false,
    },
    {
      description: 'remove emojis and set hasRemovedCharacters to true',
      input: 'Hello 😀 World',
      expected: 'Hello  World',
      removed: true,
    },
    { description: 'preserve tab characters', input: 'before\tafter', expected: 'before\tafter', removed: false },
    { description: 'preserve newline characters', input: 'line1\nline2', expected: 'line1\nline2', removed: false },
    {
      description: 'preserve carriage return characters',
      input: 'line1\r\nline2',
      expected: 'line1\r\nline2',
      removed: false,
    },
    { description: 'return empty string and false for empty input', input: '', expected: '', removed: false },
    { description: 'handle text with only invalid characters', input: '😀🎉', expected: '', removed: true },
    {
      description: 'remove C1 control characters (0x80–0x9F)',
      input: 'text\x80text',
      expected: 'texttext',
      removed: true,
    },
    {
      description: 'keep a range written with an en dash as a range',
      input: 'Återbesök om 1–2 veckor',
      expected: 'Återbesök om 1-2 veckor',
      removed: false,
    },
    {
      description: 'keep a decimal written with a low-9 quotation mark as a decimal comma',
      input: '10‚5 grader',
      expected: '10,5 grader',
      removed: false,
    },
    { description: 'keep the Latin-1 middle dot unchanged', input: '10·5', expected: '10·5', removed: false },
    {
      description: 'replace a mapped character and still report a removed one in the same text',
      input: '1–2 😀',
      expected: '1-2 ',
      removed: true,
    },
    {
      description: 'remove the horizontal ellipsis and report it as removed',
      input: '1\u20263 dagar',
      expected: '13 dagar',
      removed: true,
    },
  ])('should $description', ({ input, expected, removed }) => {
    const { sanitized, hasRemovedCharacters } = filterUnsupportedCharacters(input)
    expect(sanitized).toBe(expected)
    expect(hasRemovedCharacters).toBe(removed)
  })

  it('should remove hidden Unicode formatting characters', () => {
    const zeroWidthSpace = '\u200B'
    const { sanitized, hasRemovedCharacters } = filterUnsupportedCharacters(`text${zeroWidthSpace}text`)
    expect(sanitized).toBe('texttext')
    expect(hasRemovedCharacters).toBe(true)
  })

  it.each([
    { name: 'HYPHEN', char: '\u2010', replacement: '-' },
    { name: 'NON-BREAKING HYPHEN', char: '\u2011', replacement: '-' },
    { name: 'FIGURE DASH', char: '\u2012', replacement: '-' },
    { name: 'EN DASH', char: '\u2013', replacement: '-' },
    { name: 'EM DASH', char: '\u2014', replacement: '-' },
    { name: 'HORIZONTAL BAR', char: '\u2015', replacement: '-' },
    { name: 'MINUS SIGN', char: '\u2212', replacement: '-' },
    { name: 'BULLET', char: '\u2022', replacement: '-' },
    { name: 'ARABIC COMMA', char: '\u060C', replacement: ',' },
    { name: 'FULLWIDTH COMMA', char: '\uFF0C', replacement: ',' },
    { name: 'SINGLE LOW-9 QUOTATION MARK', char: '\u201A', replacement: ',' },
    { name: 'SMALL COMMA', char: '\uFE50', replacement: ',' },
    { name: 'SMALL IDEOGRAPHIC COMMA', char: '\uFE51', replacement: ',' },
    { name: 'IDEOGRAPHIC COMMA', char: '\u3001', replacement: ',' },
    { name: 'HALFWIDTH IDEOGRAPHIC COMMA', char: '\uFF64', replacement: ',' },
    { name: 'ARABIC DECIMAL SEPARATOR', char: '\u066B', replacement: ',' },
    { name: 'FULLWIDTH FULL STOP', char: '\uFF0E', replacement: '.' },
    { name: 'ONE DOT LEADER', char: '\u2024', replacement: '.' },
    { name: 'LEFT SINGLE QUOTATION MARK', char: '\u2018', replacement: "'" },
    { name: 'RIGHT SINGLE QUOTATION MARK', char: '\u2019', replacement: "'" },
    { name: 'SINGLE HIGH-REVERSED-9 QUOTATION MARK', char: '\u201B', replacement: "'" },
    { name: 'PRIME', char: '\u2032', replacement: "'" },
    { name: 'LEFT DOUBLE QUOTATION MARK', char: '\u201C', replacement: '"' },
    { name: 'RIGHT DOUBLE QUOTATION MARK', char: '\u201D', replacement: '"' },
    { name: 'DOUBLE LOW-9 QUOTATION MARK', char: '\u201E', replacement: '"' },
    { name: 'DOUBLE HIGH-REVERSED-9 QUOTATION MARK', char: '\u201F', replacement: '"' },
    { name: 'DOUBLE PRIME', char: '\u2033', replacement: '"' },
    { name: 'EN QUAD', char: '\u2000', replacement: ' ' },
    { name: 'EM QUAD', char: '\u2001', replacement: ' ' },
    { name: 'EN SPACE', char: '\u2002', replacement: ' ' },
    { name: 'EM SPACE', char: '\u2003', replacement: ' ' },
    { name: 'THREE-PER-EM SPACE', char: '\u2004', replacement: ' ' },
    { name: 'FOUR-PER-EM SPACE', char: '\u2005', replacement: ' ' },
    { name: 'SIX-PER-EM SPACE', char: '\u2006', replacement: ' ' },
    { name: 'FIGURE SPACE', char: '\u2007', replacement: ' ' },
    { name: 'PUNCTUATION SPACE', char: '\u2008', replacement: ' ' },
    { name: 'THIN SPACE', char: '\u2009', replacement: ' ' },
    { name: 'HAIR SPACE', char: '\u200A', replacement: ' ' },
    { name: 'NARROW NO-BREAK SPACE', char: '\u202F', replacement: ' ' },
    { name: 'MEDIUM MATHEMATICAL SPACE', char: '\u205F', replacement: ' ' },
    { name: 'IDEOGRAPHIC SPACE', char: '\u3000', replacement: ' ' },
  ])('should replace $name with $replacement without counting it as removed', ({ char, replacement }) => {
    const { sanitized, hasRemovedCharacters } = filterUnsupportedCharacters(`a${char}b`)
    expect(sanitized).toBe(`a${replacement}b`)
    expect(hasRemovedCharacters).toBe(false)
  })
})
