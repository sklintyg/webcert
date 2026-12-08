import { getDiagnosisItemText } from './useDiagnosisTypeahead'

describe('getDiagnosisItemText', () => {
  it('wraps the typed part of a suggestion in a bold span', () => {
    expect(getDiagnosisItemText('F50 | Anorexia nervosa', 'nervos')).toBe('F50 | Anorexia <span class="font-bold">nervos</span>a')
  })
})
