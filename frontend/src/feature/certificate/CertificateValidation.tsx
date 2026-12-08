import '@inera/ids-design/components/alert/alert.css'
import { isEqual } from 'lodash-es'
import { Link } from 'react-scroll'
import styled from 'styled-components'
import { getShowValidationErrors, getValidationErrorSummary } from '../../store/certificate/certificateSelectors'
import { useAppSelector } from '../../store/store'

const ErrorLink = styled(Link)`
  cursor: pointer;

  &:first-letter {
    text-transform: capitalize;
  }
`

/**
 * The validation summary as Figma 117:13291 draws it: IDS's compact error alert, at IDS's size, on
 * its own under the last card, its sentence and, inside it, a link with an arrow to each section
 * with an error, which scrolls the form to that section. The `href` makes each link reachable with Tab and
 * followed with Enter; react-scroll's click handler prevents the hash navigation and scrolls instead.
 */
const CertificateValidation = () => {
  const isShowValidationError = useAppSelector(getShowValidationErrors)
  const validationErrors = useAppSelector(getValidationErrorSummary(), isEqual)

  if (!validationErrors || validationErrors.length === 0 || !isShowValidationError) return null

  return (
    <div data-testid="certificate-validation" className="ids-alert ids-alert--error ids-alert--compact ids-mt-5">
      <div className="ids-alert__content">
        <span className="ids-alert__content-icon" aria-hidden="true" />
        <div className="ids-alert__content-text">
          <p>Utkastet saknar uppgifter i följande avsnitt (klicka på länken för att komma till avsnittet):</p>
          <ul className="ids-mt-2 flex list-none flex-col gap-2 pl-0">
            {Array.from(new Set(validationErrors)).map((validation) => (
              <li key={validation.id}>
                <ErrorLink
                  href={`#${validation.id}`}
                  className="ids-link"
                  duration={250}
                  smooth
                  offset={-20}
                  containerId="questions-container"
                  to={validation.id}
                >
                  <span className="ids-icon-arrow-right-small ids-icon--text-start" aria-hidden="true" />
                  {validation.text}
                </ErrorLink>
              </li>
            ))}
          </ul>
        </div>
      </div>
    </div>
  )
}

export default CertificateValidation
