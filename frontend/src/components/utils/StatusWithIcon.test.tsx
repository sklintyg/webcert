import { render, screen } from '@testing-library/react'
import { StyleSheetManager } from 'styled-components'
import StatusWithIcon from './StatusWithIcon'

describe('StatusWithIcon', () => {
  it('renders the status text in IDS small text, spaced from its icon by ids-ml-2', () => {
    render(<StatusWithIcon icon="CheckIcon">Utkastet är sparat</StatusWithIcon>)
    const text = screen.getByText('Utkastet är sparat')
    expect(text).toHaveClass('ids-ml-2', 'ids-small')
    expect(text).not.toHaveClass('iu-ml-200')
    expect(text).not.toHaveClass('iu-fs-100')
  })

  it("renders the CheckIcon status as IDS's small check in preset 1 blue, hidden from assistive technology, not the old image", () => {
    render(<StatusWithIcon icon="CheckIcon">Utkastet är sparat</StatusWithIcon>)
    const check = screen.getByText(() => true, { selector: '.ids-icon-check-small' })
    expect(check).toHaveClass('ids-icon-check-small ids-icon--color-preset-1', { exact: true })
    expect(check).toHaveAttribute('aria-hidden', 'true')
    expect(check).not.toHaveAttribute('role')
    expect(check).not.toHaveAttribute('tabindex')
    expect(check).not.toHaveAttribute('aria-label')
    expect(check).not.toHaveAttribute('src')
    expect(screen.queryByRole('img')).not.toBeInTheDocument()
  })

  it('leaves the text size and colour to the dialog when isModal is set', () => {
    render(
      <StatusWithIcon icon="CheckIcon" isModal>
        Utkastet är sparat
      </StatusWithIcon>
    )
    const text = screen.getByText('Utkastet är sparat')
    expect(text).toHaveClass('ids-ml-2')
    expect(text).not.toHaveClass('ids-small')
    expect(text).not.toHaveClass('iu-color-secondary-dark')
  })

  // happy-dom does not apply styled-components' rules to the element, so the wrapper's rules are read from a sheet of
  // this test's own, without an icon so the sheet holds the wrapper's alone; its 14 px link rule shows it was read.
  it('leaves the status text in the inherited text colour, with no legacy colour class', () => {
    const sheetTarget = document.createElement('div')
    render(
      <StyleSheetManager target={sheetTarget}>
        <StatusWithIcon>Utkastet är sparat</StatusWithIcon>
      </StyleSheetManager>
    )
    expect(screen.getByText('Utkastet är sparat')).not.toHaveClass('iu-color-secondary-dark')
    expect(sheetTarget).toHaveTextContent('font-size:0.875rem')
    expect(sheetTarget).not.toHaveTextContent(/[{;]color:/)
  })
})
