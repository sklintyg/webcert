import { useAppSelector } from '../../../store/store'
import { isEqual } from 'lodash-es'
import MandatoryIcon from '../../../components/utils/MandatoryIcon'
import { getQuestion } from '../../../store/certificate/certificateSelectors'
import { HelpTextToggle } from '../Question/HelpTextToggle'
import CategoryHeader from './CategoryHeader'
import CategoryTitle from './CategoryTitle'

interface CategoryProps {
  id: string
}

const Category = ({ id }: CategoryProps) => {
  const category = useAppSelector(getQuestion(id), isEqual)
  const displayMandatory = (!category?.readOnly && category?.mandatory && !category.disabled) ?? false

  if (!category) return null

  const isEditable = !category.readOnly && !category.disabled
  const showTitleWithDescription = !!category.config.description && isEditable

  return category.visible ? (
    <CategoryHeader>
      {showTitleWithDescription ? (
        <div id={category.id}>
          <HelpTextToggle
            id={`${category.id}-help-text`}
            heading={
              <>
                {displayMandatory && <MandatoryIcon />}
                <CategoryTitle>{category.config.text}</CategoryTitle>
              </>
            }
            description={category.config.description}
            // CategoryHeader draws the divider, under the open text too
            divider={false}
          />
        </div>
      ) : (
        <>
          {displayMandatory && <MandatoryIcon />}
          <CategoryTitle titleId={category.id}>{category.config.text}</CategoryTitle>
        </>
      )}
    </CategoryHeader>
  ) : null
}

export default Category
