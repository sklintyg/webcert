import Icon from '../../../../components/image/image/Icon'

export function TotalDays({ total }: { total: number }) {
  return total > 0 ? (
    <div className="ids-mt-4 ids-mb-4">
      <p>
        <Icon iconType={'lightbulb_outline'} includeTooltip={true} />
        Intyget motsvarar en period på {total} dagar.{' '}
      </p>
    </div>
  ) : null
}
