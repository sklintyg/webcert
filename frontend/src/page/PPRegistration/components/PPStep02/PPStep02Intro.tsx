type PPStep02IntroProps = {
  /** Heading M on the step, as its design draws it; Heading S on `/edit`, as the edit page's design draws it. */
  headingSize?: 'm' | 's'
}

const headingClass = {
  m: 'ids-heading-m ids-mb-3',
  s: 'ids-heading-s ids-mb-3',
}

export function PPStep02Intro({ headingSize = 'm' }: Readonly<PPStep02IntroProps>) {
  return (
    <div className="ids-mb-5">
      <h2 className={headingClass[headingSize]}>Kontaktuppgifter till verksamheten</h2>
      <p className="ids-body ids-mb-6">
        Ange de kontaktuppgifter du vill ska användas när Inera eller intygsmottagare behöver kontakta dig. Uppgifter om postort, kommun och
        län fylls i automatiskt.
      </p>
      <p className="ids-body">Fält markerade med asterisk (*) är obligatoriska.</p>
    </div>
  )
}
