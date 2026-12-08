import { formatDouble } from './formatDouble'

describe('formatDouble', () => {
  it.each([
    [2.5, '2,5'],
    [2, '2,0'],
    [0, '0,0'],
    [12, '12,0'],
  ])('formats %s as %s', (value, expected) => {
    expect(formatDouble(value)).toBe(expected)
  })
})
