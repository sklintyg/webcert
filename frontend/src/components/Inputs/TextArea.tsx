import { useEffect, useId, useRef } from 'react'
import styled from 'styled-components'
import { classNames } from '../../commonComponents'
import CharacterCounter from './CharacterCounter'
import { FieldLabel } from './FieldLabel'

// resize: IDS gives a plain ids-textarea no resize rule, so the browser would resize it both ways;
// Figma asks for the height only. A textarea that sizes itself to its content gets no handle, since
// its next change would undo a drag.
const Root = styled.textarea<{
  hideOverflow: boolean
}>`
  cursor: auto;
  overflow-y: ${(props) => (props.hideOverflow ? 'hidden' : '')};
  vertical-align: top;
  resize: ${(props) => (props.hideOverflow ? 'none' : 'vertical')};
`

/**
 * The IDS 9.6.1 textarea, CSS only: `ids-textarea` > `ids-textarea__textarea` from
 * `@inera/ids-design/styles.css`, the markup `IDSTextarea` in `@inera/ids-react` renders. A set `label` is IDS's
 * label, for the textarea's id: its `id`, else its `name`, else one of its own.
 */

const TextArea = ({
  additionalStyles,
  autoResize,
  disableCounter,
  hasValidationError,
  id: controlledId,
  label,
  light,
  maxLength,
  name,
  rows = 6,
  value = '',
  ...props
}: {
  additionalStyles?: string
  autoResize?: boolean
  disableCounter?: boolean
  hasValidationError?: boolean
  label?: string
  /** IDS's light variant, a white field, for a field on a beige surface, set on the textarea as `IDSTextarea`'s `light` sets it. */
  light?: boolean
} & React.TextareaHTMLAttributes<HTMLTextAreaElement>) => {
  const textareaRef = useRef<HTMLTextAreaElement | null>(null)
  const uncontrolledId = useId()
  const id = controlledId ?? (name || uncontrolledId)

  useEffect(() => {
    if (autoResize && textareaRef && textareaRef.current) {
      textareaRef.current.style.height = '0px'
      textareaRef.current.style.height = `${textareaRef.current.scrollHeight}px`
    }
  }, [autoResize, value])

  // w-full on both: IDS's textarea is 12.5rem wide in an inline-block wrapper, and the fields
  // have always taken the width of their container.
  return (
    <div className="ids-textarea w-full">
      {label && <FieldLabel id={id} label={label} />}
      <Root
        hideOverflow={Boolean(autoResize)}
        className={classNames('ids-textarea__textarea w-full', light && 'ids-input--light', additionalStyles)}
        aria-invalid={hasValidationError || undefined}
        rows={rows}
        ref={textareaRef}
        name={name ?? ''}
        id={id}
        maxLength={maxLength}
        value={value}
        {...props}
      />
      {!disableCounter && <CharacterCounter limit={maxLength} value={`${value}`} />}
    </div>
  )
}

export default TextArea
