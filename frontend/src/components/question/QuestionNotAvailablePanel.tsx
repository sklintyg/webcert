import PanelHeader from '../../feature/certificate/CertificateSidePanel/PanelHeader'
import emailSentIllustration from './illustration-email-sent.svg'

/**
 * The Ärenden panel on a certificate not sent to Försäkringskassan, Figma 91:5376: the email-sent
 * illustration at 96 px over the two lines of text.
 */
const QuestionNotAvailablePanel = () => {
  return (
    <div>
      <PanelHeader description={'Kompletteringsbegäran och administrativa frågor'} />
      <div className="flex flex-col items-center gap-5 ids-px-5 ids-py-8">
        <img className="h-24 w-24" src={emailSentIllustration} alt={'Kompletteringsbegäran och administrativa frågor'} />
        <div className="text-center">
          <p className="ids-body">Intyget är inte skickat till Försäkringskassan.</p>
          <p className="ids-body">Det går därför inte att ställa frågor på intyget.</p>
        </div>
      </div>
    </div>
  )
}

export default QuestionNotAvailablePanel
