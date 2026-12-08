type PPStep03IntroProps = {
  /** Heading M on the step, as steps 1's and 2's designs draw theirs; Heading S on `/edit`, as the edit page's design draws it. */
  headingSize?: 'm' | 's'
}

const headingClass = {
  m: 'ids-heading-m ids-mb-3',
  s: 'ids-heading-s ids-mb-3',
}

export function PPStep03Intro({ headingSize = 'm' }: Readonly<PPStep03IntroProps>) {
  return (
    <div className="ids-mb-5">
      <h2 className={headingClass[headingSize]}>Socialstyrelsens uppgifter</h2>
      <p className="ids-body">Nedanstående uppgifter är hämtade från Socialstyrelsen och kan inte ändras.</p>
    </div>
  )
}
