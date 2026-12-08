import type { ChangeEvent } from 'react'
import { useId } from 'react'
import { useDispatch } from 'react-redux'
import { useAppSelector } from '../../store/store'
import { updateIntegrationParameters, updateIntegrationParametersDisablers } from '../../store/welcome/welcomeActions'
import type { IntegrationParameters, IntegrationParametersDisablers } from '../../store/welcome/welcomeReducer'
import { getIntegrationParameters, getIntegrationParametersDisablers } from '../../store/welcome/welcomeSelectors'
import Checkbox from '../Inputs/Checkbox'
import { FieldLabel } from '../Inputs/FieldLabel'
import TextInput from '../Inputs/TextInput'

type IncludableParameter = keyof IntegrationParametersDisablers

type TextField = { label: string; placeholder: string } & (
  | { parameter: IncludableParameter; includeId: string }
  | { parameter: 'alternatePatientSSN' | 'ref' | 'unitId' | 'responsibleHospName'; includeId?: never }
)

type FieldGroup = { heading: string; fields: TextField[] }

type CheckboxField = { parameter: 'coherentJournaling' | 'allowCopy' | 'inactiveUnit'; label: string; id: string }

const fieldGroups: FieldGroup[] = [
  {
    heading: 'Patient',
    fields: [
      { parameter: 'alternatePatientSSN', label: 'Nytt personnummer', placeholder: 'alternatePatientSSN' },
      { parameter: 'firstName', label: 'Förnamn', placeholder: 'fornamn', includeId: 'includeFirstName' },
      { parameter: 'middleName', label: 'Mellannamn', placeholder: 'mellannamn', includeId: 'includeMiddleName' },
      { parameter: 'lastName', label: 'Efternamn', placeholder: 'efternamn', includeId: 'includeLastname' },
      { parameter: 'address', label: 'Postadress', placeholder: 'postadress', includeId: 'includeAddress' },
      { parameter: 'zipcode', label: 'Postnummer', placeholder: 'postnummer', includeId: 'includeZipcode' },
      { parameter: 'city', label: 'Postort', placeholder: 'postort', includeId: 'includeCity' },
    ],
  },
  {
    heading: 'Anrop',
    fields: [
      { parameter: 'ref', label: 'Ref', placeholder: 'ref' },
      { parameter: 'unitId', label: 'Enhetsid', placeholder: 'enhetsid' },
      { parameter: 'responsibleHospName', label: 'Ansvarig läkare', placeholder: 'responsibleHospName' },
      { parameter: 'launchId', label: 'LaunchId', placeholder: 'launchId', includeId: 'includeLaunchId' },
    ],
  },
]

const checkboxFields: CheckboxField[] = [
  { parameter: 'coherentJournaling', label: 'Sammanhållen journalföring', id: 'sjf' },
  { parameter: 'allowCopy', label: 'Kopiering OK', id: 'kopieringOK' },
  { parameter: 'inactiveUnit', label: 'Inaktiv enhet', id: 'inaktivEnhet' },
]

// The columns: the label 170 px, the field the rest, "Skicka med" 96 px. Below 640 px the label goes above, and a
// field with no "Skicka med" takes that column too.
const rowClasses = 'grid grid-cols-[minmax(0,1fr)_6rem] items-center gap-x-3 gap-y-1 sm:grid-cols-[10.625rem_minmax(0,1fr)_6rem]'

const groupHeadingClasses = 'ids-heading-xs m-0'

/**
 * The integration parameters, on the alternative surface: the groups "Patient" and "Anrop" as rows of
 * label, field and "Skicka med", then the "Flaggor". An unticked "Skicka med" disables its field and leaves the
 * parameter out; each is named "Skicka med <label>" for screen readers, and the column's header is shown once.
 */
const WelcomeIntegrationParameters = () => {
  const integrationParameters = useAppSelector(getIntegrationParameters())
  const integrationParametersDisablers = useAppSelector(getIntegrationParametersDisablers())
  const dispatch = useDispatch()
  const id = useId()
  const flagsHeadingId = `${id}-flags`

  const setParameter = (changed: Partial<IntegrationParameters>) => {
    dispatch(updateIntegrationParameters({ ...integrationParameters, ...changed }))
  }

  const setIncluded = (parameter: IncludableParameter, included: boolean) => {
    dispatch(updateIntegrationParametersDisablers({ ...integrationParametersDisablers, [parameter]: !included }))
  }

  return (
    <div className="flex flex-col gap-6 rounded-lg bg-[color:var(--ids-color-surface-background-alternative)] p-5">
      {fieldGroups.map((group, index) => {
        const headingId = `${id}-group-${index}`
        return (
          <fieldset key={group.heading} aria-labelledby={headingId} className="m-0 flex min-w-0 flex-col gap-2 border-0 p-0">
            <div className={rowClasses}>
              <h3 id={headingId} className={`${groupHeadingClasses} sm:col-span-2`}>
                {group.heading}
              </h3>
              {index === 0 && (
                <span className="ids-small text-center" aria-hidden="true">
                  Skicka med
                </span>
              )}
            </div>
            {group.fields.map((field) => {
              const fieldId = `integration-parameter-${field.parameter}`
              const disabled = field.includeId !== undefined && integrationParametersDisablers[field.parameter]
              return (
                <div key={field.parameter} className={rowClasses}>
                  <div className="col-span-2 sm:col-span-1">
                    <FieldLabel id={fieldId} label={field.label} italic={disabled} />
                  </div>
                  <div className={field.includeId === undefined ? 'col-span-2 min-w-0 sm:col-span-1' : 'min-w-0'}>
                    <TextInput
                      id={fieldId}
                      placeholder={field.placeholder}
                      value={integrationParameters[field.parameter]}
                      disabled={disabled}
                      onChange={(event: ChangeEvent<HTMLInputElement>) => setParameter({ [field.parameter]: event.currentTarget.value })}
                      light
                    />
                  </div>
                  {field.includeId !== undefined && (
                    <div className="flex justify-center">
                      <Checkbox
                        label={<span className="sr-only">Skicka med {field.label}</span>}
                        id={field.includeId}
                        checked={!integrationParametersDisablers[field.parameter]}
                        onChange={(event: ChangeEvent<HTMLInputElement>) => setIncluded(field.parameter, event.currentTarget.checked)}
                        light
                      />
                    </div>
                  )}
                </div>
              )
            })}
          </fieldset>
        )
      })}
      <fieldset aria-labelledby={flagsHeadingId} className="m-0 flex min-w-0 flex-col gap-2 border-0 p-0">
        <h3 id={flagsHeadingId} className={groupHeadingClasses}>
          Flaggor
        </h3>
        <div className="flex flex-wrap gap-x-6 gap-y-2">
          {checkboxFields.map((field) => (
            <Checkbox
              key={field.parameter}
              label={field.label}
              id={field.id}
              checked={integrationParameters[field.parameter]}
              onChange={(event: ChangeEvent<HTMLInputElement>) => setParameter({ [field.parameter]: event.currentTarget.checked })}
              light
            />
          ))}
        </div>
      </fieldset>
    </div>
  )
}

export default WelcomeIntegrationParameters
