import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import type { ComponentProps } from 'react'
import { vi } from 'vitest'
import type { Suggestion } from './Typeahead'
import Typeahead from './Typeahead'

const suggestions: Suggestion[] = [
  { label: 'Hello, World!', disabled: false, title: null },
  { label: 'Suggestion 2', disabled: false, title: null },
  { label: 'Test', disabled: false, title: null },
  { label: 'String', disabled: true, title: null },
]

const renderComponent = ({ ...args }: Partial<ComponentProps<typeof Typeahead>>) =>
  render(<Typeahead onSuggestionSelected={vi.fn()} suggestions={[]} onClose={vi.fn()} {...args} />)

describe('Typeahead component', () => {
  beforeEach(() => {
    vi.spyOn(HTMLElement.prototype, 'scrollIntoView').mockImplementation(() => undefined)
  })

  it('Should render without crashing', async () => {
    expect(() => renderComponent({})).not.toThrow()
  })

  it('Should not render suggestions when array is empty', async () => {
    renderComponent({})
    expect(screen.queryByRole('list')).not.toBeInTheDocument()
  })

  it('Should not render suggestions when open is false', async () => {
    renderComponent({ moreResults: false, suggestions })
    expect(screen.queryByRole('list')).not.toBeInTheDocument()
  })

  it('Should render suggestions when open is true', async () => {
    renderComponent({ moreResults: false, suggestions })
    await userEvent.click(screen.getByRole('textbox'))
    expect(screen.queryAllByRole('option')).toHaveLength(suggestions.length)
    suggestions.forEach((s) => expect(screen.getByText(s.label)).toBeInTheDocument())
  })

  it('Should select first suggestion when opened', async () => {
    renderComponent({ moreResults: false, suggestions })
    await userEvent.click(screen.getByRole('textbox'))
    expect(screen.getByTestId('typeahead-list-option-0')).toHaveClass('active')
  })

  it('Should select first suggestion when re-opened', async () => {
    renderComponent({ moreResults: false, suggestions })
    await userEvent.click(screen.getByRole('textbox'))
    await userEvent.keyboard('{arrowDown}')
    expect(screen.getByTestId('typeahead-list-option-1')).toHaveClass('active')
    await userEvent.keyboard('{Escape}')
    await userEvent.click(screen.getByRole('textbox'))
    await waitFor(() => expect(screen.getByTestId('typeahead-list-option-0')).toHaveClass('active'))
  })

  it("Should close list if input doesn't have focus", async () => {
    const onClose = vi.fn()
    renderComponent({ onClose })
    render(<button type="button" />)
    expect(onClose).toHaveBeenCalledTimes(0)
    await userEvent.click(screen.getByRole('textbox'))
    await userEvent.click(screen.getByRole('button'))
    expect(onClose).toHaveBeenCalledTimes(1)
  })

  it('Should show information suggestion if there are more results', async () => {
    renderComponent({ moreResults: true, suggestions })
    await userEvent.click(screen.getByRole('textbox'))
    expect(screen.getByText('Det finns fler träffar än vad som kan visas i listan, förfina sökningen.')).toBeInTheDocument()
  })

  it('Should allow user to choose option using click', async () => {
    const onSuggestionSelected = vi.fn()
    renderComponent({ moreResults: false, suggestions, onSuggestionSelected })
    await userEvent.click(screen.getByRole('textbox'))
    expect(onSuggestionSelected).toHaveBeenCalledTimes(0)
    await userEvent.click(screen.getAllByRole('option')[1])
    expect(onSuggestionSelected).toHaveBeenCalledTimes(1)
    expect(onSuggestionSelected).toHaveBeenNthCalledWith(1, suggestions[1].label)
  })

  it('Should allow user to choose option using enter key', async () => {
    const onSuggestionSelected = vi.fn()
    renderComponent({ moreResults: false, suggestions, onSuggestionSelected })
    await userEvent.click(screen.getByRole('textbox'))
    expect(onSuggestionSelected).toHaveBeenCalledTimes(0)
    await userEvent.keyboard('{enter}')
    expect(onSuggestionSelected).toHaveBeenCalledTimes(1)
    expect(onSuggestionSelected).toHaveBeenNthCalledWith(1, suggestions[0].label)
  })

  it('Should allow user to choose option using tab', async () => {
    const onSuggestionSelected = vi.fn()
    renderComponent({ moreResults: false, suggestions, onSuggestionSelected })
    await userEvent.click(screen.getByRole('textbox'))
    expect(onSuggestionSelected).toHaveBeenCalledTimes(0)
    await userEvent.tab()
    expect(onSuggestionSelected).toHaveBeenCalledTimes(1)
    expect(onSuggestionSelected).toHaveBeenNthCalledWith(1, suggestions[0].label)
  })

  it('Should allow user to tab when there are no suggestions', async () => {
    renderComponent({ moreResults: false, suggestions: [] })
    await userEvent.click(screen.getByRole('textbox'))
    expect(screen.getByRole('textbox')).toHaveFocus()
    await userEvent.tab()
    expect(screen.getByRole('textbox')).not.toHaveFocus()
  })

  it('Should allow user to navigate list through hover or arrow keys', async () => {
    const onSuggestionSelected = vi.fn()
    renderComponent({ moreResults: false, suggestions, onSuggestionSelected })
    await userEvent.click(screen.getByRole('textbox'))
    expect(onSuggestionSelected).toHaveBeenCalledTimes(0)
    await userEvent.keyboard('{arrowDown}')
    await userEvent.keyboard('{arrowDown}')
    expect(onSuggestionSelected).toHaveBeenCalledTimes(0)
    await userEvent.keyboard('{enter}')
    expect(onSuggestionSelected).toHaveBeenCalledTimes(1)
    expect(onSuggestionSelected).toHaveBeenNthCalledWith(1, suggestions[2].label)
    await userEvent.keyboard('{arrowUp}')
    expect(onSuggestionSelected).toHaveBeenCalledTimes(1)
  })

  it('Should closes list on escape key', async () => {
    const onClose = vi.fn()
    renderComponent({ moreResults: false, suggestions, onClose })
    await userEvent.click(screen.getByRole('textbox'))
    expect(onClose).toHaveBeenCalledTimes(0)
    await userEvent.keyboard('{arrowUp}')
    await userEvent.keyboard('{arrowDown}')
    expect(onClose).toHaveBeenCalledTimes(0)
    await userEvent.keyboard('{escape}')
    expect(onClose).toHaveBeenCalledTimes(1)
  })

  it('Should calls on change when user types in textbox', async () => {
    const onChange = vi.fn()
    renderComponent({ moreResults: false, suggestions, onChange })
    expect(onChange).toHaveBeenCalledTimes(0)
    await userEvent.type(screen.getByRole('textbox'), 'test')
    expect(onChange).toHaveBeenCalledTimes(4)
  })

  it('Should limit the height of the open list to 17.5rem', async () => {
    renderComponent({ moreResults: false, suggestions })
    await userEvent.click(screen.getByRole('textbox'))
    expect(getComputedStyle(screen.getByTestId('typeahead-list')).maxHeight).toBe('280px')
  })

  it('Should keep the list open when the list is pressed outside an option', async () => {
    renderComponent({ moreResults: false, suggestions })
    await userEvent.click(screen.getByRole('textbox'))
    await userEvent.pointer({ keys: '[MouseLeft>]', target: screen.getByTestId('typeahead-list') })
    expect(screen.getByTestId('typeahead-list')).toBeInTheDocument()
  })

  it('Should keep the list open when the more results note is pressed', async () => {
    renderComponent({ moreResults: true, suggestions })
    await userEvent.click(screen.getByRole('textbox'))
    await userEvent.pointer({
      keys: '[MouseLeft>]',
      target: screen.getByText('Det finns fler träffar än vad som kan visas i listan, förfina sökningen.'),
    })
    expect(screen.getByTestId('typeahead-list')).toBeInTheDocument()
  })

  it('Should not mark a clicked option hovered when the list is reopened', async () => {
    renderComponent({ moreResults: false, suggestions })
    await userEvent.click(screen.getByRole('textbox'))
    await userEvent.click(screen.getByTestId('typeahead-list-option-1'))
    await userEvent.click(screen.getByRole('textbox'))
    screen.getAllByRole('option').forEach((option) => expect(option).not.toHaveClass('hovered'))
  })

  describe('option markers', () => {
    const legacyClassesOf = (options: HTMLElement[]) => options.flatMap((option) => Array.from(option.classList)).filter((c) => c.startsWith('iu-'))

    it('marks the cursor option active and a hovered option the cursor left hovered, with no inera-core-css class', async () => {
      renderComponent({ moreResults: false, suggestions })
      await userEvent.click(screen.getByRole('textbox'))
      expect(screen.getByTestId('typeahead-list-option-0')).toHaveClass('active')

      await userEvent.hover(screen.getByTestId('typeahead-list-option-1'))
      await userEvent.keyboard('{arrowDown}')

      expect(screen.getByTestId('typeahead-list-option-1')).toHaveClass('hovered')
      expect(screen.getByTestId('typeahead-list-option-2')).toHaveClass('active')
      expect(legacyClassesOf(screen.getAllByRole('option'))).toEqual([])
    })

    it('moves the active marker to the option the mouse enters', async () => {
      renderComponent({ moreResults: false, suggestions })
      await userEvent.click(screen.getByRole('textbox'))

      await userEvent.hover(screen.getByTestId('typeahead-list-option-1'))

      expect(screen.getByTestId('typeahead-list-option-1')).toHaveClass('active')
      expect(screen.getByTestId('typeahead-list-option-0')).not.toHaveClass('active')
    })

    it('marks a disabled option disabled, and the arrow keys move the cursor past it', async () => {
      renderComponent({ moreResults: false, suggestions })
      await userEvent.click(screen.getByRole('textbox'))

      await userEvent.keyboard('{arrowDown}{arrowDown}{arrowDown}')

      const disabledOption = screen.getByTestId('typeahead-list-option-3')
      expect(disabledOption).toHaveClass('disabled')
      expect(screen.getByTestId('typeahead-list-option-0')).toHaveClass('active')
      expect(legacyClassesOf([disabledOption])).toEqual([])
    })
  })
})
