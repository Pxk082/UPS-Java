import { Bar, BarChart, CartesianGrid, Legend, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'

export default function SkillChart({ data }) {
  return (
    <div className="chart" role="img" aria-label="Bar chart of matched and missing skills across analyses">
      <ResponsiveContainer width="100%" height={300}>
        <BarChart data={data} margin={{ top: 8, right: 8, left: -16, bottom: 0 }}>
          <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#e4e6f2" />
          <XAxis dataKey="skill" tick={{ fontSize: 12, fill: '#5b6180' }} interval={0} angle={-25} textAnchor="end" height={60} />
          <YAxis allowDecimals={false} tick={{ fontSize: 12, fill: '#5b6180' }} />
          <Tooltip cursor={{ fill: 'rgba(124,92,255,0.08)' }} />
          <Legend verticalAlign="top" height={32} />
          <Bar dataKey="matched" name="Matched" fill="#7c5cff" radius={[6, 6, 0, 0]} />
          <Bar dataKey="missing" name="Missing" fill="#f2a93b" radius={[6, 6, 0, 0]} />
        </BarChart>
      </ResponsiveContainer>
    </div>
  )
}
