import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { Tooltip } from './Tooltip'
import { TooltipContent } from './TooltipContent'
import { TooltipTrigger } from './TooltipTrigger'

const renderTooltip = () =>
  render(
    <Tooltip>
      <TooltipTrigger asChild>
        <button>Hjälp</button>
      </TooltipTrigger>
      <TooltipContent>Hjälptext</TooltipContent>
    </Tooltip>
  )

describe('Tooltip', () => {
  it('opens on hover and closes when the pointer leaves', async () => {
    renderTooltip()
    const trigger = screen.getByText('Hjälp')

    fireEvent.mouseEnter(trigger)
    expect(await screen.findByRole('tooltip')).toBeInTheDocument()

    fireEvent.mouseLeave(trigger)
    await waitFor(() => expect(screen.queryByRole('tooltip')).not.toBeInTheDocument())
  })

  it('does not stay open after a click when the pointer leaves', async () => {
    renderTooltip()
    const trigger = screen.getByText('Hjälp')

    fireEvent.mouseEnter(trigger)
    fireEvent.click(trigger)
    fireEvent.mouseLeave(trigger)

    await waitFor(() => expect(screen.queryByRole('tooltip')).not.toBeInTheDocument())
  })

  it('does not open on a click alone', async () => {
    renderTooltip()

    fireEvent.click(screen.getByText('Hjälp'))

    await waitFor(() => expect(screen.queryByRole('tooltip')).not.toBeInTheDocument())
  })
})
