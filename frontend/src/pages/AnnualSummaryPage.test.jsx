import { render, screen, waitFor } from '@testing-library/react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import AnnualSummaryPage from './AnnualSummaryPage'

vi.mock('../services/annualReportApi', () => ({
  getAnnualReport: vi.fn(),
}))
vi.mock('../services/loanApi', () => ({
  getLoans: vi.fn(),
}))

import { getAnnualReport } from '../services/annualReportApi'
import { getLoans } from '../services/loanApi'

describe('AnnualSummaryPage', () => {
  beforeEach(() => {
    getLoans.mockResolvedValue([])
    getAnnualReport.mockResolvedValue({
      fy: 2026,
      fyLabel: 'FY 2026-27',
      startMonth: '2026-04',
      endMonth: '2027-03',
      annualEmiDue: 10000,
      annualPaid: 4000,
      annualUnpaid: 6000,
      months: [{
        month: '2026-04',
        emiDue: 10000,
        loanPaid: 4000,
        cardPaid: 0,
        unpaidEmi: 6000,
        emiStatus: 'PARTIAL',
        cardStatus: 'No bill',
      }],
    })
  })

  it('renders the Indian financial year summary', async () => {
    render(<AnnualSummaryPage />)
    await waitFor(() => expect(getAnnualReport).toHaveBeenCalled())

    expect(screen.getByRole('heading', { name: 'Annual Summary' })).toBeInTheDocument()
    expect(screen.getByText('FY 2026-27: 2026-04 to 2027-03')).toBeInTheDocument()
    expect(screen.getByText('PARTIAL')).toBeInTheDocument()
  })
})
