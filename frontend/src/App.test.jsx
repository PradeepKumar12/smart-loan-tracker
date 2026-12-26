import { render, screen } from '@testing-library/react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import App from './App'

vi.mock('./services/dashboardApi', () => ({
  getDashboard: vi.fn(),
}))

import { getDashboard } from './services/dashboardApi'

describe('App', () => {
  beforeEach(() => {
    getDashboard.mockResolvedValue({
      month: '2026-12',
      kpis: {
        totalOriginalLoanAmount: 0,
        totalEmiDue: 0,
        totalLoanEmiPaid: 0,
        totalUnpaidEmi: 0,
        totalCreditCardBills: 0,
        totalCreditCardPayments: 0,
        totalCreditCardOutstanding: 0,
        totalMonthlyPaymentDue: 0,
        outstandingPrincipal: 'Not Available',
      },
      charts: {
        emiDueVsPaid: [],
        cardBillsVsPaid: [],
        yearlyPaymentSummary: [],
        loanWisePaymentDistribution: [],
      },
      tables: {
        activeLoans: [],
        recentPayments: [],
        upcomingEmi: [],
        cardOutstanding: [],
      },
      labels: [],
    })
  })

  it('renders the responsive application navigation', async () => {
    render(<App />)

    expect(screen.getByText('Smart Loan Tracker')).toBeInTheDocument()
    expect(await screen.findByRole('heading', { name: 'Dashboard' })).toBeInTheDocument()
  })
})
