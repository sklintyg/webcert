import { readFileSync } from 'node:fs'
import path from 'node:path'
import { colors } from './colors'

// The frontend directory, the parent of src, where index.html and node_modules are.
const readFrontendFile = (relativePath: string) => readFileSync(path.resolve(__dirname, '..', relativePath), 'utf8')

const colorValues = (value: unknown): string[] => {
  if (typeof value === 'string') return [value]
  if (typeof value === 'object' && value !== null) return Object.values(value).flatMap(colorValues)
  return []
}

// The custom property a colour value reads, or the value itself when it reads none (a hex).
const tokenOf = (value: string) => /^var\((--[A-Za-z0-9-]+)\)$/.exec(value)?.[1] ?? value

const colorTokensIn = (css: string) => Array.from(css.matchAll(/var\((--ids-color-[A-Za-z0-9-]+)\)/g), (match) => match[1])

const lightThemeBlock = () => {
  const css = readFrontendFile('node_modules/@inera/ids-design/tokens/themes/1177-admin-tokens.css')
  return /\.ids--1177-admin\.ids--light\s*\{([^}]*)\}/.exec(css)?.[1] ?? ''
}

const tokensDefinedIn = (block: string) => new Set(Array.from(block.matchAll(/(--ids-color-[a-z0-9-]+)\s*:/g), (match) => match[1]))

// Every module a source file imports, whatever the import binds, stylesheets included.
const moduleImports = (source: string) => Array.from(source.matchAll(/^import (?:[^']* from )?'([^']+)'/gm), (match) => match[1])

const stylesheetImports = (source: string) => moduleImports(source).filter((module) => module.endsWith('.css'))

describe('the IDS theme', () => {
  it('the root carries the 1177-admin light theme', () => {
    const html = new DOMParser().parseFromString(readFrontendFile('index.html'), 'text/html')

    expect(Array.from(html.documentElement.classList)).toEqual(expect.arrayContaining(['ids--1177-admin', 'ids--light']))
  })

  it('the app loads its element reset first, then the IDS global CSS and the 1177-admin tokens, and no inera-core-css', () => {
    const source = readFrontendFile('src/App.tsx')
    const imports = stylesheetImports(source).filter((file) => /^\.\/reset\.css$|@inera\/ids-design/.test(file))

    expect(imports).toEqual([
      './reset.css',
      '@inera/ids-design/styles.css',
      '@inera/ids-design/tokens/themes/1177-admin-tokens.css',
    ])
    expect(source).not.toContain('inera-core-css')
  })

  it('the colour map keeps the keys the tooltip uses', () => {
    expect(colors).toMatchObject({
      white: expect.any(String),
      black: expect.any(String),
      neutral: { 20: expect.any(String), 40: expect.any(String), 50: expect.any(String) },
    })
  })

  it('every Tailwind colour is an IDS semantic token', () => {
    const notSemantic = colorValues(colors).filter((value) => !/^var\(--ids-color-(?!light-|dark-)[a-z0-9-]+\)$/.test(value))

    expect(notSemantic).toEqual([])
  })

  it('every colour token the colour map and index.css name is defined by the 1177-admin light theme', () => {
    const block = lightThemeBlock()
    expect(block).not.toBe('')

    const defined = tokensDefinedIn(block)
    const named = [...colorValues(colors).map(tokenOf), ...colorTokensIn(readFrontendFile('src/index.css'))]

    expect(named.filter((token) => !defined.has(token))).toEqual([])
  })
})
