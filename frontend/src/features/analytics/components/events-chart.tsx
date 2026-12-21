import {
  CategoryScale,
  Chart as ChartJS,
  Filler,
  Legend,
  LineElement,
  LinearScale,
  PointElement,
  Tooltip,
  type ChartData,
  type ChartOptions,
} from 'chart.js'
import { Line } from 'react-chartjs-2'
import { useTheme } from '@/components/theme-provider'

ChartJS.register(CategoryScale, LinearScale, PointElement, LineElement, Tooltip, Filler, Legend)

interface EventsChartProps {
  labels: string[]
  values: number[]
}

export function EventsChart({ labels, values }: EventsChartProps) {
  const { theme } = useTheme()
  const isDark = theme === 'dark'

  const gridColor = isDark ? 'rgba(255, 255, 255, 0.08)' : 'rgba(15, 23, 42, 0.06)'
  const textColor = isDark ? 'rgba(244, 244, 245, 0.7)' : 'rgba(63, 63, 70, 0.8)'
  const strokeColor = isDark ? 'rgb(96, 165, 250)' : 'rgb(59, 130, 246)'
  const fillColor = isDark ? 'rgba(96, 165, 250, 0.16)' : 'rgba(59, 130, 246, 0.12)'

  const chartData: ChartData<'line'> = {
    labels,
    datasets: [
      {
        label: 'Eventos',
        data: values,
        borderColor: strokeColor,
        backgroundColor: fillColor,
        borderWidth: 2,
        fill: true,
        tension: 0.35,
        pointRadius: 3,
        pointHoverRadius: 5,
        pointBackgroundColor: strokeColor,
      },
    ],
  }

  const options: ChartOptions<'line'> = {
    responsive: true,
    maintainAspectRatio: false,
    interaction: {
      mode: 'index',
      intersect: false,
    },
    plugins: {
      legend: {
        display: false,
      },
      tooltip: {
        backgroundColor: isDark ? '#18181b' : '#0f172a',
        titleColor: '#f8fafc',
        bodyColor: '#e2e8f0',
        padding: 10,
        cornerRadius: 8,
      },
    },
    scales: {
      x: {
        grid: { display: false },
        ticks: { color: textColor, maxRotation: 0 },
      },
      y: {
        beginAtZero: true,
        grid: { color: gridColor },
        ticks: { color: textColor, precision: 0 },
      },
    },
  }

  return (
    <div className="h-[280px] w-full">
      <Line data={chartData} options={options} />
    </div>
  )
}
