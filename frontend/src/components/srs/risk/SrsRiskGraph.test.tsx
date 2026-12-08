import { render, screen } from '@testing-library/react'
import { getRiskBarFills } from '../srsChartStyles'
import { CustomizedLabel } from './SrsRiskGraph'

const IDS_COLOR_TOKEN = /^var\(--ids-color-[a-z0-9-]+\)$/

describe('getRiskBarFills', () => {
  it('gives every bar an IDS colour token, never a hex colour', () => {
    const fills = [...getRiskBarFills(false), ...getRiskBarFills(true)]
    expect(fills.filter((fill) => !IDS_COLOR_TOKEN.test(fill))).toEqual([])
  })

  it('colours the bars by position: the first chart 1, the second chart 2, a renewal’s third chart 3', () => {
    expect(getRiskBarFills(false)).toEqual(['var(--ids-color-chart-1)', 'var(--ids-color-chart-2)'])
    expect(getRiskBarFills(true)).toEqual(['var(--ids-color-chart-1)', 'var(--ids-color-chart-2)', 'var(--ids-color-chart-3)'])
  })
})

describe('CustomizedLabel', () => {
  it('shows a bar’s value as a percentage centred over the bar, on its box', () => {
    render(
      <svg>
        <CustomizedLabel x={10} y={100} width={40} value={37} />
      </svg>
    )
    expect(screen.getByText('37%')).toHaveAttribute('x', '30')
    // eslint-disable-next-line testing-library/no-node-access -- the value's box is an SVG rect, which has no role
    expect(document.querySelector('rect')).toHaveAttribute('width', '40')
  })

  it('shows a dash with no box when the bar has no value', () => {
    render(
      <svg>
        <CustomizedLabel x={10} y={100} width={40} value="-" />
      </svg>
    )
    expect(screen.getByText('-')).toHaveAttribute('x', '30')
    // eslint-disable-next-line testing-library/no-node-access -- the value's box is an SVG rect, which has no role
    expect(document.querySelector('rect')).toBeNull()
  })
})
