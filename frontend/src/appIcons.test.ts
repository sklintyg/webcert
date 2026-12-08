import { readFileSync } from 'node:fs'
import path from 'node:path'

// The frontend directory, the parent of src, where index.html and public/ are.
const readFrontendFile = (relativePath: string) => readFileSync(path.resolve(__dirname, '..', relativePath))

interface ManifestIcon {
  src: string
  sizes: string
  type: string
}

interface Manifest {
  name: string
  short_name: string
  theme_color: string
  icons: ManifestIcon[]
}

const manifest = () => JSON.parse(readFrontendFile('public/manifest.json').toString('utf8')) as Manifest

const page = () => new DOMParser().parseFromString(readFrontendFile('index.html').toString('utf8'), 'text/html')

const metaContent = (name: string) => page().querySelector(`meta[name="${name}"]`)?.getAttribute('content')

// A root path such as /logo192.png is served from public/; a relative one such as ./src/… is
// resolved by Vite from the frontend directory.
const linkedFile = (href: string) => (href.startsWith('/') ? path.join('public', href) : href)

// A PNG is the 8-byte signature, then chunks: a 4-byte big-endian length, a 4-byte type, the data
// and a 4-byte CRC. The first chunk is IHDR: width and height (32-bit each), bit depth, colour type.
const PNG_SIGNATURE_SIZE = 8
const CHUNK_OVERHEAD = 12

const pngHeader = (png: Buffer) => ({
  width: png.readUInt32BE(16),
  height: png.readUInt32BE(20),
  colorType: png.readUInt8(25),
})

const pngChunkTypes = (png: Buffer) => {
  const types: string[] = []
  for (let offset = PNG_SIGNATURE_SIZE; offset < png.length; offset += png.readUInt32BE(offset) + CHUNK_OVERHEAD) {
    types.push(png.toString('ascii', offset + 4, offset + 8))
  }
  return types
}

// PNG colour types 0 (grey) and 2 (RGB) have no alpha channel; 4 and 6 do, and 3 (palette) can
// carry transparency only in a tRNS chunk, as can 0 and 2.
const COLOR_TYPES_WITHOUT_ALPHA = [0, 2]

describe('the app icons, name and description', () => {
  it('the manifest names the app Webcert', () => {
    const { name, short_name } = manifest()

    expect({ name, short_name }).toEqual({ name: 'Webcert', short_name: 'Webcert' })
  })

  it('the theme colour is #396291 in the manifest and the page', () => {
    expect({ manifest: manifest().theme_color, page: metaContent('theme-color') }).toEqual({
      manifest: '#396291',
      page: '#396291',
    })
  })

  it("the page's description is UX's text", () => {
    expect(metaContent('description')).toBe('Webcert är en tjänst som drivs av Inera AB')
  })

  it('the iOS icon is a 180 px PNG without transparency', () => {
    const href = page().querySelector('link[rel="apple-touch-icon"]')?.getAttribute('href') ?? ''
    const icon = readFrontendFile(linkedFile(href))
    const { width, height, colorType } = pngHeader(icon)

    expect({ width, height, alphaChannel: !COLOR_TYPES_WITHOUT_ALPHA.includes(colorType) }).toEqual({
      width: 180,
      height: 180,
      alphaChannel: false,
    })
    expect(pngChunkTypes(icon)).not.toContain('tRNS')
  })

  it('each manifest PNG is the size the manifest says', () => {
    const pngs = manifest().icons.filter((icon) => icon.type === 'image/png')

    expect(pngs).not.toHaveLength(0)
    expect(
      pngs.map(({ src }) => {
        const { width, height } = pngHeader(readFrontendFile(path.join('public', src)))
        return `${width}x${height}`
      })
    ).toEqual(pngs.map(({ sizes }) => sizes))
  })
})
