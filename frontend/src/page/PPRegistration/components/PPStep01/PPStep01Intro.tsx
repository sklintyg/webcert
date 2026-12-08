type PPStep01IntroProps = {
  /** Heading M on the step, as its design draws it; Heading S on `/edit`, as the edit page's design draws it. */
  headingSize?: 'm' | 's'
}

const headingClass = {
  m: 'ids-heading-m ids-mb-3',
  s: 'ids-heading-s ids-mb-3',
}

export function PPStep01Intro({ headingSize = 'm' }: Readonly<PPStep01IntroProps>) {
  return (
    <div className="ids-mb-5">
      <h2 className={headingClass[headingSize]}>Dina och verksamhetens uppgifter</h2>
      <p className="ids-body ids-mb-6">
        Vissa uppgifter kan inte ändras eftersom de hämtas från folkbokföringsregistret eller är förvalda.
      </p>
      <p className="ids-body">Fält markerade med asterisk (*) är obligatoriska.</p>
    </div>
  )
}
