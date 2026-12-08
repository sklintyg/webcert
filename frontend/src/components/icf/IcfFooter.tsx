import { CustomButton } from '../Inputs/CustomButton'
import ExternalLinkIcon from '../image/image/ExternalLinkIcon'
import { ButtonWrapper, Footer } from './Styles'

interface IcfFooterProps {
  handleToggleDropdownButtonClick: () => void
}

const IcfFooter = ({ handleToggleDropdownButtonClick }: IcfFooterProps) => {
  return (
    <Footer className="ids-p-2">
      <a rel="noreferrer" target={'_blank'} href={'https://www.socialstyrelsen.se/statistik-och-data/klassifikationer-och-koder/icf'}>
        <span className="ids-icon-arrow-right-small ids-icon--text-start" aria-hidden="true" />
        Läs mer om ICF hos{' '}
        <span className="whitespace-nowrap">
          Socialstyrelsen
          <ExternalLinkIcon />
        </span>
      </a>
      <ButtonWrapper>
        <CustomButton size="s" onClick={handleToggleDropdownButtonClick}>
          Stäng
        </CustomButton>
      </ButtonWrapper>
    </Footer>
  )
}

export default IcfFooter
