import type { MockUser } from '../../store/welcome/welcomeReducer'
import { roleLabel, roleOf, userMatchesQuery } from './welcomeUserFilters'

const user = (forNamn: string, efterNamn: string, hsaId: string, legitimeradeYrkesgrupper?: string[]): MockUser => ({
  hsaId,
  forNamn,
  efterNamn,
  enhetId: 'TSTNMT2321000156-ALMC',
  legitimeradeYrkesgrupper,
})

const ajla = user('Ajla', 'Doktor', 'TSTNMT2321000156-DRAA', ['Läkare'])
const anna = user('Anna', 'Sjuksköterska', 'TSTNMT2321000156-SKAA', ['Sjuksköterska'])
const alva = user('Alva', 'Vårdadministratör', 'TSTNMT2321000156-VAAA')
const maj = user('Maj', 'Pärsson', '199001092387', ['Privatläkare, Godkänd'])
const bertil = user('Bertil', 'Barnmorska', 'TSTNMT2321000156-BMBL', ['Barnmorska'])
const beata = user('Beata', 'Doktor', 'TSTNMT2321000156-DRBE', ['Läkare'])

describe('roleOf', () => {
  it.each([
    ['Ajla, Läkare,', 'Läkare', ajla],
    ['Anna, Sjuksköterska,', 'Sjuksköterska', anna],
    ['Alva, with no yrkesgrupp,', 'Vårdadmin', alva],
    ['Maj, "Privatläkare, Godkänd",', 'Privatläkare', maj],
    ['Bertil, Barnmorska,', 'Övriga', bertil],
  ])('puts %s under %s', (_name, role, mockUser) => {
    expect(roleOf(mockUser)).toBe(role)
  })

  it('puts a user with an empty list of yrkesgrupper under Vårdadmin', () => {
    expect(roleOf({ ...alva, legitimeradeYrkesgrupper: [] })).toBe('Vårdadmin')
  })
})

describe('roleLabel', () => {
  it('is the first yrkesgrupp as written in the data', () => {
    expect(roleLabel(maj)).toBe('Privatläkare, Godkänd')
  })

  it('is Vårdadmin for a user with no yrkesgrupp', () => {
    expect(roleLabel(alva)).toBe('Vårdadmin')
  })
})

describe('userMatchesQuery', () => {
  it('finds a user by first name', () => {
    expect(userMatchesQuery(ajla, 'ajla')).toBe(true)
  })

  it('finds a user by first and last name across the space', () => {
    expect(userMatchesQuery(ajla, 'Ajla Doktor')).toBe(true)
  })

  it('finds a user by part of the role label', () => {
    expect(userMatchesQuery(anna, 'sjuk')).toBe(true)
  })

  it('finds a user by part of the HSA-id', () => {
    expect(userMatchesQuery(beata, 'DRBE')).toBe(true)
  })

  it('ignores case', () => {
    expect(userMatchesQuery(ajla, 'AJLA DOKTOR')).toBe(true)
    expect(userMatchesQuery(beata, 'drbe')).toBe(true)
  })

  it('finds no user by a text in none of the fields', () => {
    expect(userMatchesQuery(ajla, 'xyz')).toBe(false)
  })

  it('finds every user by an empty query', () => {
    expect(userMatchesQuery(ajla, '  ')).toBe(true)
  })
})
