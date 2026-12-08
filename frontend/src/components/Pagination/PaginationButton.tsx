import type { MouseEventHandler, ReactNode } from 'react'

type TextButtonProps = {
  variant?: 'text'
  disabled?: boolean
  active?: never
}

type PageButtonProps = {
  variant: 'page'
  active?: boolean
  disabled?: never
}

export type PaginationButtonProps = (TextButtonProps | PageButtonProps) & {
  onClick: MouseEventHandler<HTMLButtonElement>
  children: ReactNode
}

const getClassName = (props: TextButtonProps | PageButtonProps) => {
  if (props.variant === 'page') {
    return props.active ? 'ids-list-pagination__button ids-list-pagination__button--current' : 'ids-list-pagination__button'
  }
  return 'ids-button ids-button--tertiary ids-button--s'
}

/**
 * A pagination button in CSS only, `@inera/ids-design` 9.6.1: a text button ("Visa färre",
 * "Föregående", "Nästa", "Visa mer") is a tertiary small `ids-button` and may be disabled; a page
 * number is `list-pagination`'s `ids-list-pagination__button`, `--current` on the current page.
 */
export function PaginationButton(props: PaginationButtonProps) {
  const { onClick, children } = props
  const disabled = props.variant === 'page' ? false : Boolean(props.disabled)
  return (
    <button
      type="button"
      disabled={disabled}
      className={getClassName(props)}
      onClick={(e) => {
        if (!disabled) {
          onClick(e)
        }
      }}
    >
      {children}
    </button>
  )
}
