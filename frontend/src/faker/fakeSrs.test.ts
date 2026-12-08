import { describe, expect, it } from 'vitest'
import { fakeSrsAnswerOption, fakeSrsQuestion } from './fakeSrs'

describe('fakeSrs', () => {
  it('draws distinct answer option ids', () => {
    const ids = Array.from({ length: 1000 }, () => fakeSrsAnswerOption().id)
    expect(new Set(ids).size).toBe(ids.length)
  })

  it('draws distinct question ids', () => {
    const ids = Array.from({ length: 1000 }, () => fakeSrsQuestion().questionId)
    expect(new Set(ids).size).toBe(ids.length)
  })
})
