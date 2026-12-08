import { render } from '@testing-library/react'
import { createRef } from 'react'
import { LightbulpIcon } from './LightbulpIcon'

describe('LightbulpIcon', () => {
  it('forwards its ref to the svg, so a tooltip trigger can anchor to it', () => {
    const ref = createRef<SVGSVGElement>()
    render(<LightbulpIcon ref={ref} />)

    expect(ref.current).toBeInstanceOf(SVGSVGElement)
  })
})
