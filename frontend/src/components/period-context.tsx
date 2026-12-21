import * as React from 'react'

export type PeriodOption = '24h' | '7d' | '30d'

interface PeriodContextValue {
  period: PeriodOption
  setPeriod: (period: PeriodOption) => void
}

const PeriodContext = React.createContext<PeriodContextValue | null>(null)

export function PeriodProvider({ children }: { children: React.ReactNode }) {
  const [period, setPeriod] = React.useState<PeriodOption>('7d')

  return (
    <PeriodContext.Provider value={{ period, setPeriod }}>
      {children}
    </PeriodContext.Provider>
  )
}

export function usePeriod(): PeriodContextValue {
  const context = React.useContext(PeriodContext)

  if (!context) {
    throw new Error('usePeriod deve ser usado dentro de PeriodProvider')
  }

  return context
}
