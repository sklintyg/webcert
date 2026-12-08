import { render, screen } from '@testing-library/react'
import SimpleTable from './SimpleTable'
import { Table } from './Table'

describe('Table', () => {
  it('renders the IDS data table in place of the legacy table classes', () => {
    render(
      <Table>
        <tbody>
          <tr>
            <td>Vårdenhet</td>
          </tr>
        </tbody>
      </Table>
    )
    const table = screen.getByRole('table')
    expect(table).toHaveClass('ids-data-table')
    expect(table).not.toHaveClass('ic-table')
    expect(table).not.toHaveClass('iu-fullwidth')
  })
})

describe('SimpleTable', () => {
  it('shows the spinner and not the children while the content loads', () => {
    render(
      <SimpleTable headings={[{ title: 'Vårdenhet', adjustCellToText: false }]} isLoadingContent>
        <tr>
          <td>Enhet 1</td>
        </tr>
      </SimpleTable>
    )
    expect(screen.getByTestId('spinner')).toBeInTheDocument()
    expect(screen.queryByText('Enhet 1')).not.toBeInTheDocument()
  })
})
