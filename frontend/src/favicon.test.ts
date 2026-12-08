import { readFileSync } from 'node:fs'
import path from 'node:path'

// The frontend directory, the parent of src, where public/ is.
const readFrontendFile = (relativePath: string) => readFileSync(path.resolve(__dirname, '..', relativePath))

interface IconEntry {
  width: number
  height: number
  bitCount: number
}

// An ICONDIR: reserved (0), type (1 for an icon) and the entry count, each a little-endian 16-bit
// word, then one 16-byte ICONDIRENTRY per image. An entry's width and height are a byte each, 0
// meaning 256, and its bit count is the 16-bit word at offset 6.
const ICONDIR_SIZE = 6
const ICONDIRENTRY_SIZE = 16
const sizeFromByte = (value: number) => (value === 0 ? 256 : value)

const iconDirectory = (ico: Buffer) => ({
  reserved: ico.readUInt16LE(0),
  type: ico.readUInt16LE(2),
  entries: Array.from({ length: ico.readUInt16LE(4) }, (_, index): IconEntry => {
    const offset = ICONDIR_SIZE + index * ICONDIRENTRY_SIZE
    return {
      width: sizeFromByte(ico.readUInt8(offset)),
      height: sizeFromByte(ico.readUInt8(offset + 1)),
      bitCount: ico.readUInt16LE(offset + 6),
    }
  }),
})

interface ManifestIcon {
  src: string
  sizes: string
}

const faviconInManifest = () =>
  (JSON.parse(readFrontendFile('public/manifest.json').toString('utf8')) as { icons: ManifestIcon[] }).icons.find(
    (icon) => icon.src === 'favicon.ico'
  )

describe('the favicon', () => {
  it('the favicon holds the 48, 32 and 16 px icons at 32 bpp', () => {
    expect(iconDirectory(readFrontendFile('public/favicon.ico'))).toEqual({
      reserved: 0,
      type: 1,
      entries: [
        { width: 48, height: 48, bitCount: 32 },
        { width: 32, height: 32, bitCount: 32 },
        { width: 16, height: 16, bitCount: 32 },
      ],
    })
  })

  it('the manifest states the sizes the favicon holds', () => {
    const held = iconDirectory(readFrontendFile('public/favicon.ico')).entries.map(({ width, height }) => `${width}x${height}`)

    expect(faviconInManifest()?.sizes.split(' ')).toEqual(held)
  })
})
