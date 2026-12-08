import type { CertificateType } from '../../store/welcome/welcomeReducer'

/** The issuer chips of the welcome page's certificate types, in order after "Alla". */
export const issuers = ['FK', 'AG', 'TS', 'SKV', 'SOS', 'AF'] as const

export type Issuer = (typeof issuers)[number]

/** The issuers a form code starts with; the Transportstyrelsen codes TSTRK… among them. */
const issuerPrefixes: readonly Issuer[] = ['FK', 'AG', 'TS', 'AF']

/**
 * The issuers of the types whose form code names none, by their internal type: Skatteverket's and Socialstyrelsen's from
 * `common` have no form code, and Läkarintyg till socialnämnden from certificate-service has the code "lts".
 */
const issuerInternalTypes: Readonly<Record<string, Issuer>> = { db: 'SKV', doi: 'SOS', lts: 'SOS' }

/**
 * The issuer of a certificate type, from the start of its form code, else from its internal type, ignoring case: some
 * types have no form code, or one that names no issuer. The types carry no issuer of their own; a type this does not
 * know has none, and is listed under "Alla" only.
 */
export function issuerOf({ type, internalType }: Readonly<Pick<CertificateType, 'type' | 'internalType'>>): Issuer | undefined {
  const upperCode = type.toUpperCase()
  return issuerPrefixes.find((prefix) => upperCode.startsWith(prefix)) ?? issuerInternalTypes[internalType.toLowerCase()]
}

const statusLabels: Readonly<Record<string, string>> = { UNSIGNED: 'Utkast', SIGNED: 'Signerat', LOCKED: 'Låst' }

const fillTypeLabels: Readonly<Record<string, string>> = {
  EMPTY: 'Tomt',
  MINIMAL: 'Minimalt',
  WITH_VALUES: 'Med värden',
  MAXIMAL: 'Maximalt',
}

/** The status of a new certificate as the page shows it; one it does not know, as itself. */
export function statusLabel(status: string): string {
  return statusLabels[status] ?? status
}

/** How a new certificate is filled in, as the page shows it; a fill type it does not know, as itself. */
export function fillTypeLabel(fillType: string): string {
  return fillTypeLabels[fillType] ?? fillType
}

/** A version as the page shows it: the last of the type's versions is the latest. */
export function versionLabel(version: string, versions: readonly string[]): string {
  return version === versions.at(-1) ? `Senaste (${version})` : version
}

const compact = (text: string) => text.replace(/\s/g, '').toLowerCase()

/**
 * Whether a type-ahead query finds the type: anywhere in its code, spaces and case ignored, so the form number alone
 * finds it, or at the start of its name, case ignored.
 */
export function isTypeAheadMatch({ type, name }: Readonly<Pick<CertificateType, 'type' | 'name'>>, query: string): boolean {
  return compact(type).includes(compact(query)) || name.toLowerCase().startsWith(query.toLowerCase())
}
