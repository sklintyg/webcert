import { render, screen } from '@testing-library/react'

import type { PatientStatusType } from './PatientStatusNotification'
import PatientStatusNotification from './PatientStatusNotification'

const INFO_TEXT = 'Patientstatus'

const renderDefaultComponent = (status: boolean) => {
  render(<PatientStatusNotification status={status} title={INFO_TEXT} type="info" />)
}

// The flag's markup, read from a wrapper of the test's own: the badge is all the flag renders.
const renderFlag = (type: PatientStatusType) => {
  render(
    <div data-testid="flag">
      <PatientStatusNotification status title={INFO_TEXT} type={type} />
    </div>
  )
  return screen.getByTestId('flag').innerHTML
}

const badgeMarkup = (type: string, icon: string) =>
  `<div class="ids-badge ids-badge--${type}"><div class="ids-badge__inner"><span class="ids-badge__icon"><span class="ids-icon-${icon}-small" aria-hidden="true"></span></span>${INFO_TEXT}</div></div>`

// The flags the deceased and info cases leave out: the flag type, then its badge type and icon.
const FLAG_BADGES: [PatientStatusType, string, string][] = [
  ['protected_person', 'attention', 'locked'],
  ['observe', 'info', 'attention'],
  ['test_indicated', 'attention', 'information'],
]

describe('PatientStatusNotification', () => {
  it('shall render notification if status is set', () => {
    renderDefaultComponent(true)
    expect(screen.getByText(INFO_TEXT)).toBeInTheDocument()
  })

  it('shall not render notification if status is not set', () => {
    renderDefaultComponent(false)
    expect(screen.queryByText(INFO_TEXT)).not.toBeInTheDocument()
  })

  it('shows a deceased patient as an attention badge with the attention triangle', () => {
    expect(renderFlag('deceased')).toBe(badgeMarkup('attention', 'attention'))
  })

  it('shows an info flag as an info badge with the information icon', () => {
    expect(renderFlag('info')).toBe(badgeMarkup('info', 'information'))
  })

  it.each(FLAG_BADGES)('shows the %s flag as the %s badge with the %s icon', (type, badgeType, icon) => {
    expect(renderFlag(type)).toBe(badgeMarkup(badgeType, icon))
  })
})
