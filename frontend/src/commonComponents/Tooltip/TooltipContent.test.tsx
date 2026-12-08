import { render, screen } from '@testing-library/react'
import { Tooltip } from './Tooltip'
import { TooltipContent } from './TooltipContent'
import { TooltipTrigger } from './TooltipTrigger'

describe('TooltipContent', () => {
  it("uses IDS's tooltip layer class, not Tailwind z-50", async () => {
    render(
      <Tooltip initialOpen>
        <TooltipTrigger>Antalet timmar per vecka</TooltipTrigger>
        <TooltipContent>Hjälptext</TooltipContent>
      </Tooltip>
    )

    const tooltip = await screen.findByRole('tooltip')
    expect(tooltip).toHaveClass('z-[var(--IDS-Z-TOOLTIPS)]')
    expect(tooltip).not.toHaveClass('z-50')
  })
})
