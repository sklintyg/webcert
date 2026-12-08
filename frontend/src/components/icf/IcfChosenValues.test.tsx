import { render, screen } from '@testing-library/react'
import IcfChosenValues from './IcfChosenValues'

const LABEL = 'Problem som påverkar patientens möjlighet att utföra sin sysselsättning:'
const VALUES = ['Andning', 'Energinivå, motivation, aptit, begär, impulskontroll']

describe('IcfChosenValues', () => {
  it('shows the label and each chosen value as an IDS tag', () => {
    render(<IcfChosenValues collectionsLabel={LABEL} chosenIcfCodeValues={VALUES} />)

    expect(screen.getByText(LABEL)).toBeInTheDocument()
    for (const value of VALUES) {
      // eslint-disable-next-line testing-library/no-node-access -- a tag has no role; its text is in its content element
      expect(screen.getByText(value).parentElement).toHaveClass('ids-tag')
    }
  })
})
