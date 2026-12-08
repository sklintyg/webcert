import { useAppSelector } from '../../../store/store'
import type { LabelProps, TooltipProps } from 'recharts'
import { CartesianGrid, LabelList, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { getSrsInfo } from '../../../store/srs/srsSelectors'
import {
  SRS_CHART_AXIS_PROPS,
  SRS_CHART_LABEL_TEXT,
  SRS_CHART_LINE_COLOR,
  SRS_CHART_SERIES_COLOR,
  SRS_CHART_TOOLTIP_CLASSES,
  SRS_CHART_Y_AXIS_WIDTH,
} from '../srsChartStyles'

// Each x label wraps within this width, "30" above "dagar", so that all four are drawn at the
// narrowest panel (407 px at 1024), where "30 dagar" on one line would touch "90 dagar" and recharts
// would leave it out.
const X_TICK_WIDTH = 40

const CustomTooltip = ({ active, payload, label }: TooltipProps<number, string>) => {
  if (active && payload && payload.length) {
    return (
      <div className={SRS_CHART_TOOLTIP_CLASSES}>
        <p>
          {label} dagar <span className="font-bold">{payload[0].value}%</span>
        </p>
      </div>
    )
  }

  return null
}

const CustomizedLabel = ({ x, y, value }: LabelProps) => {
  return (
    <text x={x} y={y} dy={-8} dx={-8} textAnchor="middle" style={SRS_CHART_LABEL_TEXT}>
      {value}%
    </text>
  )
}

/**
 * The share of finished sick leaves over time. No frame draws it, so it takes the risk chart's look,
 * its axes, ticks, grid, labels and tooltip, its width the panel's, and its line is IDS's chart
 * colour 1.
 */
const SrsNationalStatistics = () => {
  const srsInfo = useAppSelector(getSrsInfo)
  const statistics = srsInfo && srsInfo.statistikNationellStatistik.length > 0 ? srsInfo.statistikNationellStatistik : []
  const xLabels = [30, 90, 180, 365]
  const statisticsTotalNumber = statistics[statistics.length - 1]
  const data = xLabels.map((xLabel, index) => ({ name: xLabel, value: Math.round((statistics[index] / statisticsTotalNumber) * 100) }))

  return (
    <ResponsiveContainer width="100%" height={300}>
      <LineChart data={data}>
        <CartesianGrid vertical={false} style={{ stroke: SRS_CHART_LINE_COLOR }} />
        <Line
          type="monotone"
          dataKey="value"
          strokeWidth={3}
          isAnimationActive={false}
          style={{ stroke: SRS_CHART_SERIES_COLOR }}
          activeDot={{ style: { fill: SRS_CHART_SERIES_COLOR } }}
        >
          <LabelList content={<CustomizedLabel />} />
        </Line>
        <XAxis
          type="number"
          dataKey="name"
          ticks={xLabels}
          interval={0}
          height={36}
          tickFormatter={(tick) => {
            return `${tick} dagar`
          }}
          {...SRS_CHART_AXIS_PROPS}
          tick={{ ...SRS_CHART_AXIS_PROPS.tick, width: X_TICK_WIDTH }}
        />
        <YAxis
          tickFormatter={(tick) => {
            return `${tick}%`
          }}
          width={SRS_CHART_Y_AXIS_WIDTH}
          {...SRS_CHART_AXIS_PROPS}
        />
        <Tooltip content={<CustomTooltip />} />
      </LineChart>
    </ResponsiveContainer>
  )
}

export default SrsNationalStatistics
