import { fillTypeLabel, isTypeAheadMatch, issuerOf, statusLabel, versionLabel } from './welcomeCertificateTypeLabels'

describe('issuerOf', () => {
  it.each([
    ['FK7804', 'lisjp', 'FK'],
    ['fk7426', 'fk7426', 'FK'],
    ['AG1-14', 'ag114', 'AG'],
    ['AG7804', 'ag7804', 'AG'],
    ['TSTRK1007', 'ts-bas', 'TS'],
    ['ts8071', 'ts8071', 'TS'],
    ['AF00213', 'af00213', 'AF'],
    ['lts', 'lts', 'SOS'],
  ])('puts the code %s (internal type %s) under %s', (type, internalType, issuer) => {
    expect(issuerOf({ type, internalType })).toBe(issuer)
  })

  it.each([
    ['db', 'SKV'],
    ['DOI', 'SOS'],
  ])('puts a type with no code and the internal type %s under %s', (internalType, issuer) => {
    expect(issuerOf({ type: '', internalType })).toBe(issuer)
  })

  it('puts an unknown code under no issuer, so it is found under "Alla" only', () => {
    expect(issuerOf({ type: 'LUAE_NA', internalType: 'luae_na' })).toBeUndefined()
  })

  it('puts a type with no code under no issuer unless its internal type is db, doi or lts', () => {
    expect(issuerOf({ type: '', internalType: 'dbx' })).toBeUndefined()
    expect(issuerOf({ type: '', internalType: 'doi2' })).toBeUndefined()
  })
})

describe('statusLabel', () => {
  it.each([
    ['UNSIGNED', 'Utkast'],
    ['SIGNED', 'Signerat'],
    ['LOCKED', 'Låst'],
  ])('labels %s as %s', (status, label) => {
    expect(statusLabel(status)).toBe(label)
  })

  it('shows an unknown status as itself', () => {
    expect(statusLabel('REVOKED')).toBe('REVOKED')
  })
})

describe('fillTypeLabel', () => {
  it.each([
    ['EMPTY', 'Tomt'],
    ['MINIMAL', 'Minimalt'],
    ['WITH_VALUES', 'Med värden'],
    ['MAXIMAL', 'Maximalt'],
  ])('labels %s as %s', (fillType, label) => {
    expect(fillTypeLabel(fillType)).toBe(label)
  })

  it('shows an unknown fill type as itself', () => {
    expect(fillTypeLabel('RANDOM')).toBe('RANDOM')
  })
})

describe('versionLabel', () => {
  it('marks the last version as the latest', () => {
    expect(versionLabel('1.1', ['1.0', '1.1'])).toBe('Senaste (1.1)')
  })

  it('shows an earlier version as itself', () => {
    expect(versionLabel('1.0', ['1.0', '1.1'])).toBe('1.0')
  })

  it('marks the only version as the latest', () => {
    expect(versionLabel('1.0', ['1.0'])).toBe('Senaste (1.0)')
  })
})

describe('isTypeAheadMatch', () => {
  const lisjp = { type: 'FK 7804', name: 'Läkarintyg för sjukpenning' }

  it.each(['FK7804', 'fk 7804', '7804', '780'])('finds a type by %s anywhere in its code, ignoring spaces and case', (query) => {
    expect(isTypeAheadMatch(lisjp, query)).toBe(true)
  })

  it('finds a type by the start of its name, ignoring case', () => {
    expect(isTypeAheadMatch(lisjp, 'läkarint')).toBe(true)
  })

  it('does not find a type by a part of its name after the start', () => {
    expect(isTypeAheadMatch(lisjp, 'sjukpenning')).toBe(false)
  })

  it('does not find a type with no code by a code', () => {
    expect(isTypeAheadMatch({ type: '', name: 'Dödsbevis' }, '00213')).toBe(false)
  })
})
