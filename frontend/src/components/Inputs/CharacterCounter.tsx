import styled from 'styled-components'

interface Props {
  limit?: number
  value: string
}

const Wrapper = styled.p`
  text-align: right;
  font-style: italic;
`

const CharacterCounter = (props: Props) => {
  const { limit, value } = props

  if (!limit || limit <= 35 || limit > 2000) {
    return null
  }

  return (
    <Wrapper>
      {value ? value.length : 0} av {limit} tecken
    </Wrapper>
  )
}

export default CharacterCounter
