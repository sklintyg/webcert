import bookIllustration from '../../fmb/illustration-book.svg'

/**
 * SRS's empty state, Figma 1848:13503: IDS's book pictogram at 96 px over the text, 20 px apart, in a centred column. The panel
 * body pads its sides and 12 px of its top; the column's 8 px makes the 20 px below the heading.
 */
const SrsPanelEmptyInfo = () => {
  return (
    <div className="flex flex-col items-center gap-5 ids-pt-2">
      <img className="h-24 w-24" src={bookIllustration} alt="Ingen diagnos vald" />
      <p className="ids-body text-center">Ange minst en diagnos för att få stöd för sjukskrivning.</p>
    </div>
  )
}

export default SrsPanelEmptyInfo
