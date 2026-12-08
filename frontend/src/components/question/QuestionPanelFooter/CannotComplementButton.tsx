import { useState } from 'react'
import { answerComplementCertificate, complementCertificate } from '../../../store/certificate/certificateActions'
import { useAppDispatch } from '../../../store/store'
import type { ResourceLink } from '../../../types'
import { CannotComplementOption, ResourceLinkType } from '../../../types'
import RadioButton from '../../Inputs/RadioButton'
import InfoBox from '../../utils/InfoBox'
import ButtonWithConfirmModal from '../../utils/Modal/ButtonWithConfirmModal'
import { CannotComplementTextarea } from './CannotComplementTextarea'

export function CannotComplementButton({ link }: { link: ResourceLink }) {
  const dispatch = useAppDispatch()
  const [option, setOption] = useState<string | null>()
  const [message, setMessage] = useState('')

  const onCannotComplementClick = () => {
    if (!option) return

    if (
      option === CannotComplementOption.NO_FURTHER_MED_INFO &&
      link.type !== ResourceLinkType.CANNOT_COMPLEMENT_CERTIFICATE_ONLY_MESSAGE
    ) {
      dispatch(complementCertificate({ message: message }))
    } else {
      dispatch(answerComplementCertificate(message))
    }
  }

  function getOptionLable(opt: CannotComplementOption) {
    switch (opt) {
      case CannotComplementOption.NO_FURTHER_MED_INFO:
        return 'Ingen ytterligare medicinsk information kan anges.'
      case CannotComplementOption.NO_RESP_MEDICAL_CONTENT:
        return 'Ingen på vårdenheten kan ansvara för det medicinska innehållet i intyget.'
    }
  }

  return (
    <ButtonWithConfirmModal
      disabled={!link.enabled}
      confirmButtonDisabled={!(option && message)}
      onConfirm={onCannotComplementClick}
      modalTitle="Kan ej komplettera"
      confirmButtonText="Skicka svar"
      name={link.name}
      description={link.description}
      buttonStyle="secondary"
      size="s"
      buttonClasses="ids-button--block"
      icon="chat"
    >
      <div>
        <div className="ids-mb-3">
          <InfoBox type="observe">
            <p>Ingen medicinsk information får anges.</p>
          </InfoBox>
        </div>

        <p className="ids-heading-xs ids-mb-3">
          {link.type === ResourceLinkType.CANNOT_COMPLEMENT_CERTIFICATE
            ? 'Ange varför intyget inte kan kompletteras med ett nytt intyg:'
            : 'Ange varför du inte kan komplettera med ett nytt intyg:'}
        </p>

        <div className="ids-form-group__fieldset ids-form-group__fieldset--compact">
          <div
            role="radiogroup"
            aria-label="Radiogrupp ge anledning för varför komplettering inte går"
            className="ids-form-group__content ids-form-group__content--no-legend"
          >
            {Object.values(CannotComplementOption).map((id) => {
              return (
                <div key={id}>
                  <RadioButton
                    id={id}
                    onChange={(event) => {
                      setMessage('')
                      setOption(event.target.value)
                    }}
                    label={getOptionLable(id)}
                    value={id}
                    checked={option === id}
                    name="radio_cannot_complement_reason"
                  />
                  {option === id && <CannotComplementTextarea option={option} message={message} link={link} onChange={setMessage} />}
                </div>
              )
            })}
          </div>
        </div>
      </div>
    </ButtonWithConfirmModal>
  )
}
