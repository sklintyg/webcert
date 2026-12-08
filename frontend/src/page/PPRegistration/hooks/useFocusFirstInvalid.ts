import { useEffect, useState } from 'react'

/**
 * Returns the function a page calls on a failed submit. It moves the focus to the first control marked
 * `aria-invalid="true"` in the document, which on these pages is the first field shown invalid, in page order.
 *
 * The focus moves in an effect, after the render that marks the fields invalid: in the submit handler the fields
 * have not rendered their invalid state yet. A failed submit with no field marked invalid moves no focus.
 */
export function useFocusFirstInvalid() {
  const [failedSubmits, setFailedSubmits] = useState(0)

  useEffect(() => {
    if (failedSubmits === 0) {
      return
    }
    document.querySelector<HTMLElement>('[aria-invalid="true"]')?.focus()
  }, [failedSubmits])

  return () => setFailedSubmits((count) => count + 1)
}
