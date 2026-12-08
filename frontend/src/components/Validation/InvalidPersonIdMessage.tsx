import { IDSErrorMessage } from '@inera/ids-react'
import styled from 'styled-components'

interface Props {
  display: boolean
  /** The id of the message, for the field's `aria-describedby`. */
  id?: string
}

const Wrapper = styled.div`
  width: 100%;
  position: absolute;
`

/**
 * The person-id validation message as `IDSErrorMessage` from `@inera/ids-react` 9.6.1, out of the
 * flow under the field, so it moves neither the field's row nor the button beside it. It takes the
 * width of its nearest positioned ancestor, so the field's wrapper is to be positioned.
 */
const InvalidPersonIdMessage = ({ display, id }: Props) => {
  if (!display) return null
  return (
    <Wrapper>
      <IDSErrorMessage show id={id}>
        Ange ett giltigt person- eller samordningsnummer.
      </IDSErrorMessage>
    </Wrapper>
  )
}
export default InvalidPersonIdMessage
