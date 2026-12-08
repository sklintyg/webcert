import { shallowEqual } from 'react-redux'
import { useAppDispatch, useAppSelector } from '../../store/store'
import { updateIsCareProviderModalOpen } from '../../store/user/userActions'
import { getTotalDraftsAndUnhandledQuestionsOnOtherUnits, getUser, getUserResourceLink } from '../../store/user/userSelectors'
import type { ResourceLink } from '../../types'
import { ResourceLinkType } from '../../types'

/** The avatar menu's entries for the chosen unit, each present only when it is shown. */
export type UnitEntries = {
  /** The link for changing unit, behind the button that opens the care provider dialog */
  changeUnitLink?: ResourceLink
  /** The unhandled questions and unsigned drafts on the user's other units, when the user can change unit and there are any */
  otherUnitsCount?: number
  /** That the unit is inactive */
  inactive: boolean
}

/** Which of the unit's entries the avatar menu shows: none when no unit is chosen. */
export function useUnitEntries(): UnitEntries {
  const user = useAppSelector(getUser, shallowEqual)
  const totalDraftsAndUnhandledQuestionsOnOtherUnits = useAppSelector(getTotalDraftsAndUnhandledQuestionsOnOtherUnits)
  const changeUnitLink = useAppSelector(getUserResourceLink(ResourceLinkType.CHANGE_UNIT))

  if (!user?.loggedInUnit.unitId) return { inactive: false }

  return {
    changeUnitLink,
    otherUnitsCount:
      changeUnitLink && totalDraftsAndUnhandledQuestionsOnOtherUnits > 0 ? totalDraftsAndUnhandledQuestionsOnOtherUnits : undefined,
    inactive: !!user.loggedInUnit.isInactive,
  }
}

type WebcertHeaderUnitProps = {
  entries: UnitEntries
  /** Closes the avatar menu the entry is in; called before the entry acts */
  closeMenu: (entry: HTMLElement) => void
}

/**
 * The avatar menu's entries for the chosen unit: the button that opens the care provider dialog, the count on the user's other
 * units, and the line that says the unit is inactive.
 */
const WebcertHeaderUnit = ({ entries: { changeUnitLink, otherUnitsCount, inactive }, closeMenu }: Readonly<WebcertHeaderUnitProps>) => {
  const dispatch = useAppDispatch()

  return (
    <>
      {changeUnitLink && (
        <button
          type="button"
          className="ids-link ids-link--icon"
          onClick={(event) => {
            closeMenu(event.currentTarget)
            dispatch(updateIsCareProviderModalOpen(true))
          }}
        >
          <span className="ids-icon-swap-horizontal ids-icon--text-start" aria-hidden="true" />
          {changeUnitLink.name}
        </button>
      )}
      {otherUnitsCount !== undefined && (
        <p className="m-0 text-sm">
          <strong>{otherUnitsCount}</strong> ej hanterade ärenden och ej signerade utkast på andra vårdenheter
        </p>
      )}
      {inactive && (
        <div className="text-sm">
          <strong>Inaktiv enhet</strong>
          <p className="m-0">
            Enheten är markerad som inaktiv i journalsystemet, vilket innebär att viss funktionalitet ej är tillgänglig.
          </p>
        </div>
      )}
    </>
  )
}

export default WebcertHeaderUnit
