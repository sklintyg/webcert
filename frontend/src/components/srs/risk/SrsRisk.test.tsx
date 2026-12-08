import { getByType } from '@frontend/utils'
import type { EnhancedStore } from '@reduxjs/toolkit'
import { act, render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Provider } from 'react-redux'
import { vi } from 'vitest'
import { fakeSrsInfo, fakeSrsPrediction, fakeSrsQuestion } from '../../../faker'
import { configureApplicationStore } from '../../../store/configureApplicationStore'
import {
  logSrsInteraction,
  updateSickLeaveChoice,
  updateSrsInfo,
  updateSrsPredictions,
  updateSrsQuestions,
} from '../../../store/srs/srsActions'
import { srsMiddleware } from '../../../store/srs/srsMiddleware'
import dispatchHelperMiddleware, { clearDispatchedActions, dispatchedActions } from '../../../store/test/dispatchHelperMiddleware'
import { SrsSickLeaveChoice } from '../../../types'
import SrsRisk, { SRS_RISK_BUTTON_TEXT } from './SrsRisk'

let store: EnhancedStore
const renderComponent = () => {
  render(
    <Provider store={store}>
      <SrsRisk />
    </Provider>
  )
}

describe('SrsRisk', () => {
  beforeEach(() => {
    store = configureApplicationStore([dispatchHelperMiddleware, srsMiddleware])
    vi.spyOn(HTMLElement.prototype, 'scrollIntoView').mockImplementation(() => undefined)

    vi.stubGlobal(
      'ResizeObserver',
      vi.fn().mockImplementation(() => ({
        observe: vi.fn(),
        unobserve: vi.fn(),
        disconnect: vi.fn(),
      }))
    )
  })

  afterEach(() => {
    clearDispatchedActions()
  })

  it('should render without problems', () => {
    expect(() => renderComponent()).not.toThrow()
  })

  describe('title', () => {
    it('should show title including diagnosis from srs info if predictions is not set', () => {
      const prediction = fakeSrsPrediction()
      const srsInfo = fakeSrsInfo({ predictions: [prediction] })
      store.dispatch(updateSrsInfo(srsInfo))
      store.dispatch(updateSrsPredictions([]))
      renderComponent()
      expect(screen.getByText(`Risken gäller ${prediction.diagnosisCode} ${prediction.diagnosisDescription}`)).toBeInTheDocument()
    })

    it('should show title including diagnosis from predictions if set', () => {
      const prediction = fakeSrsPrediction()
      store.dispatch(updateSrsInfo(undefined))
      store.dispatch(updateSrsPredictions([prediction]))
      renderComponent()
      expect(screen.getByText(`Risken gäller ${prediction.diagnosisCode} ${prediction.diagnosisDescription}`)).toBeInTheDocument()
    })

    it('should show title including diagnosis from predictions if both predictions and srs info is set', () => {
      const prediction = fakeSrsPrediction()
      const srsInfo = fakeSrsInfo()
      store.dispatch(updateSrsInfo(srsInfo))
      store.dispatch(updateSrsPredictions([prediction]))
      renderComponent()
      expect(screen.getByText(`Risken gäller ${prediction.diagnosisCode} ${prediction.diagnosisDescription}`)).toBeInTheDocument()
    })

    it('should show title including diagnosis from last predictions matching chosen diagnosis code', () => {
      const chosenPrediction = fakeSrsPrediction('J201')
      const predictions = [fakeSrsPrediction('J20'), fakeSrsPrediction('J30'), chosenPrediction]
      const srsInfo = fakeSrsInfo()
      store.dispatch(updateSrsInfo(srsInfo))
      store.dispatch(updateSrsPredictions(predictions))
      renderComponent()
      expect(
        screen.getByText(`Risken gäller ${chosenPrediction.diagnosisCode} ${chosenPrediction.diagnosisDescription}`)
      ).toBeInTheDocument()
    })
  })

  describe('show risk form button', () => {
    it('should show title for calculating risk button', () => {
      renderComponent()
      expect(screen.getByText(SRS_RISK_BUTTON_TEXT)).toBeInTheDocument()
    })

    it('draws the accordion at IDS size s, as Figma 1100:29408', () => {
      renderComponent()
      expect(screen.getByRole('button', { name: SRS_RISK_BUTTON_TEXT })).toHaveClass('ids-accordion__button--s')
    })

    it('labels the accordion with text, no heading inside its button', () => {
      renderComponent()
      const button = screen.getByRole('button', { name: SRS_RISK_BUTTON_TEXT })
      expect(within(button).queryByRole('heading')).not.toBeInTheDocument()
      expect(within(button).getByText(SRS_RISK_BUTTON_TEXT)).toHaveClass('ids-heading-s')
    })

    it('should show the button collapsed when it has not been pressed', () => {
      renderComponent()
      expect(screen.getByRole('button', { name: SRS_RISK_BUTTON_TEXT })).toHaveAttribute('aria-expanded', 'false')
    })

    it('should show the button expanded when it has been pressed', async () => {
      renderComponent()
      await userEvent.click(screen.getByText(SRS_RISK_BUTTON_TEXT))
      expect(screen.getByRole('button', { name: SRS_RISK_BUTTON_TEXT })).toHaveAttribute('aria-expanded', 'true')
    })

    it('should show questions when clicking button', async () => {
      renderComponent()
      const question = fakeSrsQuestion()
      store.dispatch(updateSrsQuestions([question]))
      await userEvent.click(screen.getByText(SRS_RISK_BUTTON_TEXT))
      expect(screen.getByText(question.text)).toBeInTheDocument()
    })

    it('should log when clicking button', async () => {
      renderComponent()
      await userEvent.click(screen.getByText(SRS_RISK_BUTTON_TEXT))
      expect(getByType(dispatchedActions, logSrsInteraction.type)).not.toBeUndefined()
    })

    it('ties the button to the content holding the risk form', async () => {
      renderComponent()
      const button = screen.getByRole('button', { name: SRS_RISK_BUTTON_TEXT })
      await userEvent.click(button)
      const content = screen.getByRole('region', { name: SRS_RISK_BUTTON_TEXT })
      expect(button).toHaveAttribute('aria-controls', content.id)
      expect(content).toContainElement(screen.getByRole('button', { name: 'Beräkna' }))
    })

    it('disables and collapses the open form when the sick leave becomes an extension after 60 days', async () => {
      renderComponent()
      const button = screen.getByRole('button', { name: SRS_RISK_BUTTON_TEXT })
      await userEvent.click(button)
      act(() => {
        store.dispatch(updateSickLeaveChoice(SrsSickLeaveChoice.EXTENSION_AFTER_60_DAYS))
      })
      expect(button).toBeDisabled()
      expect(button).toHaveAttribute('aria-expanded', 'false')
      expect(screen.queryByRole('button', { name: 'Beräkna' })).not.toBeInTheDocument()
    })
  })

  describe('calculate risk button', () => {
    it('should show button when opening form', async () => {
      renderComponent()
      await userEvent.click(screen.getByText(SRS_RISK_BUTTON_TEXT))
      expect(screen.getByText('Beräkna')).toBeInTheDocument()
    })

    it('should log when clicking button', async () => {
      renderComponent()
      await userEvent.click(screen.getByText(SRS_RISK_BUTTON_TEXT))
      await userEvent.click(screen.getByText('Beräkna'))
      expect(getByType(dispatchedActions, logSrsInteraction.type)).not.toBeUndefined()
    })

    it('should close risk form after calculating the risk', async () => {
      renderComponent()
      const question = fakeSrsQuestion()
      store.dispatch(updateSrsQuestions([question]))
      await userEvent.click(screen.getByText(SRS_RISK_BUTTON_TEXT))
      await userEvent.click(screen.getByText('Beräkna'))
      expect(screen.queryByText(question.text)).not.toBeInTheDocument()
    })
  })
})
