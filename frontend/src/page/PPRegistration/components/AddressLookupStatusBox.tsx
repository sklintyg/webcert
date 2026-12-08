import { api } from '../../../store/api'
import { useAppSelector } from '../../../store/store'
import { StatusBox } from './StatusBox'

type AddressLookupStatusBoxProps = {
  wrapperClassName?: string
}

/**
 * The error alert of step 2 and `/edit` when the address lookup for the current "Postnummer" failed: on `/edit` the
 * lookup the load fires as well as a changed postcode's. `wrapperClassName` puts the alert in a `div` with it, which
 * renders only with the alert.
 */
export function AddressLookupStatusBox({ wrapperClassName }: AddressLookupStatusBoxProps) {
  const zipCode = useAppSelector((state) => state.ui.pp.step02.data.zipCode)
  const { isError } = api.endpoints.getZipCodeInfo.useQueryState(zipCode)

  if (!isError) {
    return null
  }

  const statusBox = <StatusBox type="ERROR">Ett tekniskt fel har uppstått. Adressuppgifter kan inte hämtas. Försök igen senare.</StatusBox>

  return wrapperClassName ? <div className={wrapperClassName}>{statusBox}</div> : statusBox
}
