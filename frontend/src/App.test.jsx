import { render, screen } from '@testing-library/react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import App from './App'

vi.mock('./services/dashboardApi', () => ({
  getDashboard: vi.fn(),
}))

vi.mock('./services/authApi', () => ({
  getMe: vi.fn(),
  logout: vi.fn(),
}))

import { getDashboard } from './services/dashboardApi'
import { getMe } from './services/authApi'

describe('App', () => {
  beforeEach(() => {
    getMe.mockResolvedValue({ authenticated: true, username: 'test-admin' })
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

    expect(await screen.findByText('Smart Loan Tracker')).toBeInTheDocument()
    expect(await screen.findByRole('heading', { name: 'Dashboard' })).toBeInTheDocument()
  })
})
