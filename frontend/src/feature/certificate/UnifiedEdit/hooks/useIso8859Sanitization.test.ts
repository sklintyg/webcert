import { act, renderHook } from '@testing-library/react'
import useIso8859Sanitization from './useIso8859Sanitization'

describe('useIso8859Sanitization', () => {
  it('should return showWarning=false initially', () => {
    const { result } = renderHook(() => useIso8859Sanitization())
    expect(result.current.showWarning).toBe(false)
  })

  it.each([
    {
      description: 'return the sanitized text and set showWarning when unsupported characters are removed',
      input: 'Hello 😀',
      expected: 'Hello ',
      warning: true,
    },
    {
      description: 'preserve Swedish characters without triggering warning',
      input: 'åäöÅÄÖ',
      expected: 'åäöÅÄÖ',
      warning: false,
    },
    {
      description: 'replace a dash outside ISO-8859-1 without triggering warning',
      input: '1–2 veckor',
      expected: '1-2 veckor',
      warning: false,
    },
  ])('should $description', ({ input, expected, warning }) => {
    const { result } = renderHook(() => useIso8859Sanitization())
    let sanitized: string
    act(() => {
      sanitized = result.current.sanitize(input)
    })
    expect(sanitized!).toBe(expected)
    expect(result.current.showWarning).toBe(warning)
  })

  it('should not set showWarning when no unsupported characters are present', () => {
    const { result } = renderHook(() => useIso8859Sanitization())
    act(() => {
      result.current.sanitize('Hello, World!')
    })
    expect(result.current.showWarning).toBe(false)
  })

  it('should reset showWarning to false when the input is emptied', () => {
    const { result } = renderHook(() => useIso8859Sanitization())
    act(() => {
      result.current.sanitize('Hello 😀')
    })
    expect(result.current.showWarning).toBe(true)

    act(() => {
      result.current.sanitize('')
    })
    expect(result.current.showWarning).toBe(false)
  })

  it('should keep showWarning=true when text still contains valid characters after sanitization', () => {
    const { result } = renderHook(() => useIso8859Sanitization())
    act(() => {
      result.current.sanitize('text 😀')
    })
    expect(result.current.showWarning).toBe(true)

    act(() => {
      result.current.sanitize('text ')
    })
    expect(result.current.showWarning).toBe(true)
  })
})

describe('useIso8859Sanitization with initialValue', () => {
  it.each([
    {
      description: 'return showWarning=true and sanitized value when initialValue contains unsupported characters',
      initialValue: 'Prefilled 😀',
      expected: 'Prefilled ',
      warning: true,
    },
    {
      description: 'return showWarning=false and unchanged value when initialValue is clean',
      initialValue: 'Clean text åäö',
      expected: 'Clean text åäö',
      warning: false,
    },
    {
      description: 'return showWarning=false and the replaced value when initialValue only contains replaceable characters',
      initialValue: '10‚5 grader',
      expected: '10,5 grader',
      warning: false,
    },
    {
      description: 'return showWarning=false when initialValue is empty',
      initialValue: '',
      expected: '',
      warning: false,
    },
  ])('should $description', ({ initialValue, expected, warning }) => {
    const { result } = renderHook(() => useIso8859Sanitization(initialValue))
    expect(result.current.showWarning).toBe(warning)
    expect(result.current.sanitizedInitialValue).toBe(expected)
  })

  it('should return showWarning=false when no initialValue is provided (backwards compatible)', () => {
    const { result } = renderHook(() => useIso8859Sanitization())
    expect(result.current.showWarning).toBe(false)
    expect(result.current.sanitizedInitialValue).toBe('')
  })

  it('should still allow sanitize() calls after initialValue was used', () => {
    const { result } = renderHook(() => useIso8859Sanitization('Clean'))
    expect(result.current.showWarning).toBe(false)
    act(() => {
      result.current.sanitize('New 😀')
    })
    expect(result.current.showWarning).toBe(true)
  })
})
