import { useId, useState } from 'react'
import { classNames, IDSBadge, IDSCard } from '../../commonComponents'
import type { MockUser } from '../../store/welcome/welcomeReducer'
import { CustomButton } from '../Inputs/CustomButton'
import RadioButton from '../Inputs/RadioButton'
import TextInput from '../Inputs/TextInput'
import { WelcomeFilterChips } from './WelcomeFilterChips'
import { roleLabel, roleOf, userKey, userMatchesQuery, userRoles } from './welcomeUserFilters'

const roleChips = ['Alla', ...userRoles] as const

type RoleChip = (typeof roleChips)[number]

export type WelcomeUsersProps = {
  users: MockUser[]
  selectedUser: MockUser
  onSelect: (user: MockUser) => void
}

const hasRole = (user: MockUser, role: RoleChip) => role === 'Alla' || roleOf(user) === role

/** The rows shown before "Visa alla", so the list stays short. */
const SHORT_LIST_LENGTH = 5

/** IDS's subtle text on the card, for the count and the HSA-ids. */
const subtleText = 'text-[color:var(--ids-color-surface-text-subtle-on-default)]'

/** The HSA-ids listed more than once: sit1 lists an HSA-id once per unit. */
function repeatedHsaIds(users: readonly MockUser[]): ReadonlySet<string> {
  const seen = new Set<string>()
  const repeated = new Set<string>()
  for (const { hsaId } of users) {
    if (seen.has(hsaId)) {
      repeated.add(hsaId)
    }
    seen.add(hsaId)
  }
  return repeated
}

/**
 * "Användare": a search and a role chip that combine, the count of the rows listed out of all users, and one
 * radio per user. A chosen user that the filters hide stays chosen. Each row is a user at a unit, since sit1 lists an
 * HSA-id once per unit. Of more than 5 matches the first 5 are listed until "Visa alla" is pressed, and again after any
 * change of the filters; a chosen user among the matches but past the fifth is listed as a sixth row, so the checked
 * radio is always in view.
 */
export function WelcomeUsers({ users, selectedUser, onSelect }: Readonly<WelcomeUsersProps>) {
  const [query, setQuery] = useState('')
  const [role, setRole] = useState<RoleChip>('Alla')
  const [showAll, setShowAll] = useState(false)
  const id = useId()

  const visibleUsers = users.filter((user) => hasRole(user, role) && userMatchesQuery(user, query))
  const repeated = repeatedHsaIds(users)
  const selectedKey = userKey(selectedUser)
  const isLong = visibleUsers.length > SHORT_LIST_LENGTH
  const shortList = visibleUsers.slice(0, SHORT_LIST_LENGTH)
  const hiddenSelected = visibleUsers.slice(SHORT_LIST_LENGTH).find((user) => userKey(user) === selectedKey)
  const listedUsers = showAll || !isLong ? visibleUsers : [...shortList, ...(hiddenSelected ? [hiddenSelected] : [])]
  const count = `Visar ${listedUsers.length} av ${users.length} användare`

  const changeQuery = (value: string) => {
    setQuery(value)
    setShowAll(false)
  }

  const changeRole = (value: RoleChip) => {
    setRole(value)
    setShowAll(false)
  }

  return (
    <IDSCard>
      <div className="flex flex-col gap-4">
        <div className="flex items-baseline justify-between gap-4">
          <h2 className="ids-heading-m m-0 shrink-0">Användare</h2>
          <p className={classNames('m-0 text-sm', subtleText)} aria-live="polite">
            {count}
          </p>
        </div>
        <TextInput
          type="search"
          label="Sök användare"
          placeholder="Sök på namn, roll eller HSA-id"
          value={query}
          onChange={(event) => changeQuery(event.target.value)}
        />
        <WelcomeFilterChips legend="Roll" options={roleChips} value={role} onChange={changeRole} />
        {visibleUsers.length === 0 ? (
          <p className="m-0">Inga användare matchar</p>
        ) : (
          <fieldset className="m-0 min-w-0 border-0 p-0">
            <legend className="sr-only">Välj användare</legend>
            <ul className="m-0 list-none overflow-hidden rounded-lg border border-solid border-[color:var(--ids-color-surface-border-default)] p-0">
              {listedUsers.map((user) => {
                const key = userKey(user)
                const rowId = `${id}-${key}`
                const isSelected = key === selectedKey
                return (
                  <li
                    key={key}
                    className={classNames(
                      'relative flex flex-wrap items-center gap-x-3 gap-y-1 border-0 border-solid border-[color:var(--ids-color-surface-border-default)] py-2.5 pr-4 [&:not(:last-child)]:border-b',
                      isSelected
                        ? 'border-l-4 border-l-[color:var(--ids-color-interactive-background-default)] bg-[color:var(--ids-color-form-background-active)] pl-3'
                        : 'pl-4'
                    )}
                  >
                    {/* sm:w: the name column, 200 px after the radio, so the badges line up. The label covers the row,
                        so a click anywhere on it chooses the user. */}
                    <RadioButton
                      id={rowId}
                      name={`${id}-user`}
                      value={key}
                      label={`${user.forNamn} ${user.efterNamn}`}
                      checked={isSelected}
                      aria-describedby={`${rowId}-details`}
                      onChange={() => onSelect(user)}
                      wrapperAdditionalStyles="items-center sm:w-[14.5rem] sm:shrink-0"
                      labelClassName="font-semibold after:absolute after:inset-0 after:content-['']"
                    />
                    <div id={`${rowId}-details`} className="flex flex-1 flex-wrap items-center gap-x-3 gap-y-1">
                      <IDSBadge type="info">{roleLabel(user)}</IDSBadge>{' '}
                      <span
                        className={classNames(
                          'ml-auto flex flex-col items-end font-mono text-[length:var(--welcome-code-font-size)]',
                          subtleText
                        )}
                      >
                        <span>{user.hsaId}</span>
                        {repeated.has(user.hsaId) && <span> {user.enhetId}</span>}
                      </span>
                    </div>
                  </li>
                )
              })}
            </ul>
          </fieldset>
        )}
        {isLong && (
          <CustomButton buttonStyle="secondary" size="s" onClick={() => setShowAll(!showAll)}>
            {showAll ? 'Visa färre' : `Visa alla ${visibleUsers.length} användare`}
          </CustomButton>
        )}
      </div>
    </IDSCard>
  )
}
