import type { MockUser } from '../../store/welcome/welcomeReducer'

/** The role chips of the welcome page's user list, in order after "Alla". */
export const userRoles = ['Läkare', 'Sjuksköterska', 'Vårdadmin', 'Privatläkare', 'Övriga'] as const

export type UserRole = (typeof userRoles)[number]

/** The user's role as the list's badge shows it: the first yrkesgrupp as written in the data, or Vårdadmin without one. */
export function roleLabel(user: MockUser): string {
  return user.legitimeradeYrkesgrupper?.[0] ?? 'Vårdadmin'
}

/** The role chip a user is listed under. */
export function roleOf(user: MockUser): UserRole {
  const yrkesgrupp = user.legitimeradeYrkesgrupper?.[0]
  if (yrkesgrupp === undefined) {
    return 'Vårdadmin'
  }
  if (yrkesgrupp === 'Läkare' || yrkesgrupp === 'Sjuksköterska') {
    return yrkesgrupp
  }
  if (yrkesgrupp.startsWith('Privatläkare')) {
    return 'Privatläkare'
  }
  return 'Övriga'
}

const normalize = (text: string) => text.trim().toLocaleLowerCase('sv')

/** Whether the search matches the user's name, role label or HSA-id, ignoring case; an empty search matches every user. */
export function userMatchesQuery(user: MockUser, query: string): boolean {
  const needle = normalize(query)
  return [`${user.forNamn} ${user.efterNamn}`, roleLabel(user), user.hsaId].some((field) => normalize(field).includes(needle))
}

/**
 * A user row's identity: sit1 lists the same HSA-id once per unit, so the HSA-id alone does not tell the rows apart. It has
 * no whitespace, as it is part of an element id that `aria-describedby` names.
 */
export function userKey(user: MockUser): string {
  return `${user.hsaId}/${user.enhetId}`
}
