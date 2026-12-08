import '@inera/ids-design/components/alert/alert.css'
import { useAppSelector } from '../../../store/store'
import { useState } from 'react'
import RadioButton from '../../../components/Inputs/RadioButton'
import TextArea from '../../../components/Inputs/TextArea'
import MandatoryIcon from '../../../components/utils/MandatoryIcon'
import type { RevokeCertificateReason } from '../../../store/certificate/certificateActions'
import { getIsLocked, getRecipient } from '../../../store/certificate/certificateSelectors'
import { getHasUnhandledQuestions } from '../../../store/question/questionSelectors'
import WCDynamicLink from '../../../utils/WCDynamicLink'

interface Props {
  onChange: (obj: RevokeCertificateReason) => void
  type?: string
}

export const RevokeCertificateModalContent = ({ onChange, type }: Props) => {
  const [textArea, setTextArea] = useState({ display: false, name: '', value: '' })
  const locked = useAppSelector(getIsLocked)
  const hasUnhandledQuestions = useAppSelector(getHasUnhandledQuestions)
  const sentTo = useAppSelector(getRecipient)
  const recipient = sentTo ? `för ${sentTo}` : ''

  const handleRadioButtonChange = (event: React.ChangeEvent<HTMLInputElement>) => {
    setTextArea({ ...textArea, display: true, name: event.target.id, value: '' })
    onChange({ reason: event.target.value, message: '', title: '' })
  }

  const handleTextAreaChange = (event: React.ChangeEvent<HTMLTextAreaElement>, title: string) => {
    setTextArea({ ...textArea, value: event.target.value })
    onChange({ reason: textArea.name, message: event.target.value, title: title })
  }

  const unhandledQuestionsText = 'Om du går vidare och makulerar intyget kommer dina ej hanterade ärenden markeras som hanterade.'

  const infoBoxText = locked
    ? 'Om du fått ny information om patienten eller av annan anledning behöver korrigera innehållet i utkastet, bör du istället kopiera utkastet och skapa ett nytt intyg'
    : 'Om du fått ny information om patienten eller av annan anledning behöver korrigera innehållet i intyget, bör du istället ersätta intyget med ett nytt intyg.'

  const infoText = locked ? (
    'Ett låst utkast kan makuleras om det innehåller allvarliga fel. Exempel på ett allvarligt fel är om det är skapat för fel patient.'
  ) : (
    <>
      Ett intyg kan makuleras om det innehåller allvarliga fel. Exempel på ett allvarligt fel är om intyget är utfärdat på fel patient. Om
      intyget har skickats elektroniskt till en mottagare kommer denna att informeras om makuleringen. Invånaren kan inte se makluerade
      intyg på <WCDynamicLink linkKey={'minaintyg'} />. {hasUnhandledQuestions && unhandledQuestionsText}
    </>
  )

  const getRevokeReasonText = (): string => {
    if (locked) {
      return `Ange ${recipient} varför du makulerar det låsta utkastet:`
    } else {
      return `Ange ${recipient} varför du makulerar intyget:`
    }
  }

  const textLabel = locked ? 'Utkastet har skapats på fel patient' : 'Intyget har utfärdats på fel patient'

  return (
    <>
      {/* IDS's attention alert at its own size, as Figma 1363:17844 draws it, not InfoBox's smaller one. */}
      <div className="ids-alert ids-alert--attention ids-alert--compact">
        <div className="ids-alert__content">
          <span className="ids-alert__content-icon" aria-hidden="true" />
          <div className="ids-alert__content-text">
            <p>{infoBoxText}</p>
          </div>
        </div>
      </div>
      <p>{infoText}</p>
      {/* Figma 1363:18228: the question 8 px above its radios, the radios 8 px apart, a reason's text field indented 32 px under it. */}
      <div className="flex flex-col gap-2">
        <p className="ids-heading-xs">{getRevokeReasonText()}</p>
        <div role="radiogroup" aria-label="Radiogrupp ge anledning för makulering" className="flex flex-col gap-2">
          <RadioButton
            id="FEL_PATIENT"
            onChange={handleRadioButtonChange}
            label={textLabel}
            value="FEL_PATIENT"
            name="radio_invoke_reason"
          />
          {textArea.display && textArea.name === 'FEL_PATIENT' && (
            <div className="pl-8">
              <p className="ids-heading-xs">Förtydliga vid behov</p>
              <TextArea
                rows={3}
                name={textArea.name}
                value={textArea.value}
                onChange={(e) => handleTextAreaChange(e, textLabel)}
                maxLength={3500}
              />
            </div>
          )}
          <RadioButton
            id="ANNAT_ALLVARLIGT_FEL"
            onChange={handleRadioButtonChange}
            label="Annat allvarligt fel"
            value="ANNAT_ALLVARLIGT_FEL"
            name="radio_invoke_reason"
          />
          {textArea.display && textArea.name === 'ANNAT_ALLVARLIGT_FEL' && (
            <div className="pl-8">
              <p className="ids-heading-xs">
                {textArea.value.length < 1 && <MandatoryIcon />}
                Ange orsaken till felet.
              </p>
              <TextArea
                rows={3}
                name={textArea.name}
                value={textArea.value}
                onChange={(e) => handleTextAreaChange(e, 'Annat allvarligt fel')}
                maxLength={3500}
              />
            </div>
          )}
        </div>
      </div>
    </>
  )
}
