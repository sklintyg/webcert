import TextInput from '../../../../components/Inputs/TextInput'
import { useGetHOSPInformationQuery } from '../../../../store/pp/ppApi'

const NO_INFORMATION_FETCHED = 'Inga uppgifter hämtade'

const orNoInformation = (value: string | null | undefined) => value || NO_INFORMATION_FETCHED

// Only the placeholder is italic, as the review draws it; a fetched value is upright.
const italicWhenNoInformation = (value: string) => (value === NO_INFORMATION_FETCHED ? 'italic' : undefined)

export function PPStep03Fields() {
  const { data } = useGetHOSPInformationQuery()

  const licensedHealthcareProfessions = orNoInformation(
    data?.licensedHealthcareProfessions.map(({ description }) => description).join(', ')
  )
  const specialities = orNoInformation(data?.specialities.map(({ description }) => description).join(', '))
  const personalPrescriptionCode = data?.personalPrescriptionCode ?? NO_INFORMATION_FETCHED

  return (
    <>
      <div>
        <TextInput
          label="Legitimerad yrkesgrupp"
          className={italicWhenNoInformation(licensedHealthcareProfessions)}
          value={licensedHealthcareProfessions}
          readOnly
        />
      </div>

      <div>
        <TextInput label="Specialitet" className={italicWhenNoInformation(specialities)} value={specialities} readOnly />
      </div>

      <div>
        <TextInput
          label="Förskrivarkod"
          className={italicWhenNoInformation(personalPrescriptionCode)}
          value={personalPrescriptionCode}
          readOnly
        />
      </div>
    </>
  )
}
