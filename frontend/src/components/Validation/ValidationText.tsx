import { IDSErrorMessage } from '@inera/ids-react'

interface Props {
  id: string
  message: string
}

/**
 * A field's validation message as `IDSErrorMessage` from `@inera/ids-react` 9.6.1, the box with
 * the notch under its field (Figma 117:13291). It spans its field's or group's width, where IDS
 * fits it to its text, and is a polite live region, which `IDSErrorMessage` is not, so a screen
 * reader reads it when it appears.
 */
const ValidationText = ({ id, message }: Props) => {
  return (
    <IDSErrorMessage show id={id} aria-live="polite" className="w-full justify-start">
      {message}
    </IDSErrorMessage>
  )
}

export default ValidationText
