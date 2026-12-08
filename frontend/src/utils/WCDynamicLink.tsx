import { useAppSelector } from '../store/store'
import { shallowEqual } from 'react-redux'
import DynamicLink from '../components/utils/DynamicLink'
import { getDynamicLink } from '../store/utils/utilsSelectors'

interface Props {
  linkKey: string
}

const WCDynamicLink = ({ linkKey }: Props) => {
  const link = useAppSelector(getDynamicLink(linkKey), shallowEqual)

  return <DynamicLink link={link} />
}

export default WCDynamicLink
