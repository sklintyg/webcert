import { useAppSelector } from '../../../store/store'
import type { Ref } from 'react'
import { forwardRef } from 'react'
import type { LabelProps, TooltipProps } from 'recharts'
import { Bar, BarChart, Cell, LabelList, ReferenceLine, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import type { Payload } from 'recharts/types/component/DefaultTooltipContent'
import {
  getIsCertificateRenewed,
  getPredictionDiagnosisCode,
  getPredictionDiagnosisDescription,
  getRiskOpinion,
  getSickLeaveChoice,
  getSrsPredictions,
} from '../../../store/srs/srsSelectors'
import {
  getRiskBarFills,
  SRS_CHART_AXIS_PROPS,
  SRS_CHART_LABEL_TEXT,
  SRS_CHART_LINE_COLOR,
  SRS_CHART_TEXT_COLOR,
  SRS_CHART_TOOLTIP_CLASSES,
  SRS_CHART_VALUE_BOX_COLOR,
  SRS_CHART_Y_AXIS_WIDTH,
} from '../srsChartStyles'
import { getCurrentRiskDataPoint, getPreviousRiskDataPoint, getRiskDataPoint, RISK_LABELS } from '../srsUtils'

// The x axis's labels wrap within this width, so a renewal's three fit the panel side by side,
// "Genomsnittlig risk" on two lines as Figma 1100:28868 draws it.
const X_TICK_WIDTH = 72

const CustomTooltip = ({ active, payload, label }: TooltipProps<string, string>) => {
  if (active && payload && payload.length) {
    return <div>{getTooltipContent(label, payload)}</div>
  }

  return null
}

const getTooltipContent = (label: string, payload: Payload<string, string>[]) => {
  const tooltipLabels = ['Riskberäkningen gäller', label, 'Beräknades', 'Läkarens bedömning']

  const values = [
    payload[0].payload.sickLeaveChoice,
    payload[0].value,
    payload[0].payload.timestamp ? payload[0].payload.timestamp.split('T')[0] : '',
    payload[0].payload.riskOpinion,
  ]

  const units = ['', '%', '', '']

  if (label === RISK_LABELS[0]) {
    return <p className={SRS_CHART_TOOLTIP_CLASSES}>{getTooltipText(label, payload[0].value, '%')}</p>
  }

  if (!payload[0].value || payload[0].value === '-') {
    return (
      <div>
        <p className={SRS_CHART_TOOLTIP_CLASSES}>
          {getTooltipText(label, 'Ej beräknad')} <br />
          {payload[0].payload.tooltip}
        </p>
      </div>
    )
  }

  return (
    <div className={`${SRS_CHART_TOOLTIP_CLASSES} flex flex-col`}>
      {values.map((value, index) => {
        return <div key={`tooltip-content-${index}`}>{value ? getTooltipText(tooltipLabels[index], value, units[index]) : ''}</div>
      })}
    </div>
  )
}

const getTooltipText = (label: string, value: string | number | undefined, unit?: string) => {
  return (
    <>
      <span className="font-bold">{label}: </span>
      {value}
      {unit}
    </>
  )
}

/**
 * A bar's value above it, in 12 px text on a light 40 × 20 px box centred over the bar, Figma
 * 1100:28868's box; a dash when there is none. Exported for its test: the chart draws no bars in
 * a test's DOM, which has no layout.
 */
export const CustomizedLabel = ({ x, y, width, value }: LabelProps) => {
  const hasValue = value != null && value !== '-'
  const centre = Number(x) + Number(width) / 2
  const top = Number(y)

  if (!hasValue) {
    return (
      <text x={centre} y={top} dy={-10} fontSize={20} textAnchor="middle" style={{ fill: SRS_CHART_TEXT_COLOR }}>
        {value}
      </text>
    )
  }

  return (
    <g>
      <rect x={centre - 20} y={top - 28} width={40} height={20} style={{ fill: SRS_CHART_VALUE_BOX_COLOR }} />
      <text x={centre} y={top - 18} textAnchor="middle" dominantBaseline="central" style={SRS_CHART_LABEL_TEXT}>
        {value}%
      </text>
    </g>
  )
}

const SrsRiskGraph = forwardRef((_: unknown, ref: Ref<HTMLDivElement>) => {
  const predictions = useAppSelector(getSrsPredictions)
  const riskOpinion = useAppSelector(getRiskOpinion)
  const isCertificateRenewal = useAppSelector(getIsCertificateRenewed)
  const sickLeaveChoice = useAppSelector(getSickLeaveChoice)
  const diagnosisCode = useAppSelector(getPredictionDiagnosisCode)
  const diagnosisDescription = useAppSelector(getPredictionDiagnosisDescription)
  const barFills = getRiskBarFills(isCertificateRenewal)

  const getData = () => {
    if (!(predictions && predictions.length > 0)) {
      return []
    }

    const averageDataPoint = getRiskDataPoint(RISK_LABELS[0], predictions[0].prevalence, sickLeaveChoice)
    const currentDataPoint = getCurrentRiskDataPoint(sickLeaveChoice, predictions, riskOpinion)
    const previousDataPoint = getPreviousRiskDataPoint(predictions, sickLeaveChoice)

    return isCertificateRenewal ? [averageDataPoint, previousDataPoint, currentDataPoint] : [averageDataPoint, currentDataPoint]
  }

  // Figma 1100:28868: the axes in the text colour, the risk levels horizontal in a column right of
  // the plot at their reference lines, in the charts' 12 px text. The x axis draws every label
  // (interval 0), wrapped, and is tall enough for two lines. The right margin, 100 px, holds
  // "Mycket hög risk" at 12 px. The chart is 300 px high, the minimum it had: in the panel's flex
  // column a height of 100% follows the chart's own height, and the container's resize observer
  // then grows it without end.
  return (
    <div ref={ref}>
      <p className="ids-small font-bold">
        Risken gäller {diagnosisCode} {diagnosisDescription}
      </p>
      <ResponsiveContainer width="100%" height={300}>
        <BarChart data={getData()} margin={{ top: 36, right: 100 }}>
          <XAxis
            dataKey="name"
            interval={0}
            height={36}
            {...SRS_CHART_AXIS_PROPS}
            tick={{ ...SRS_CHART_AXIS_PROPS.tick, width: X_TICK_WIDTH }}
          />
          <YAxis
            ticks={[0, 20, 40, 60, 80, 100]}
            tickFormatter={(tick) => {
              return `${tick}%`
            }}
            width={SRS_CHART_Y_AXIS_WIDTH}
            {...SRS_CHART_AXIS_PROPS}
          />
          {/* Recharts 2.5 paints its children in this order: the reference lines first, behind the bars. */}
          <ReferenceLine
            y={39}
            label={{ position: 'right', value: 'Måttlig risk', style: SRS_CHART_LABEL_TEXT }}
            style={{ stroke: SRS_CHART_LINE_COLOR }}
          />
          <ReferenceLine
            y={62}
            label={{ position: 'right', value: 'Hög risk', style: SRS_CHART_LABEL_TEXT }}
            style={{ stroke: SRS_CHART_LINE_COLOR }}
          />
          <ReferenceLine
            y={100}
            label={{ position: 'right', value: 'Mycket hög risk', style: SRS_CHART_LABEL_TEXT }}
            style={{ stroke: SRS_CHART_LINE_COLOR }}
          />
          <Bar dataKey="risk" isAnimationActive={false}>
            {getData().map((entry, index) => (
              <Cell key={entry.name} style={{ fill: barFills[index] }} />
            ))}
            <LabelList content={<CustomizedLabel />} />
          </Bar>
          <Tooltip content={<CustomTooltip />} cursor={{ fill: 'transparent' }} />
        </BarChart>
      </ResponsiveContainer>
    </div>
  )
})

export default SrsRiskGraph
