import { cleanup, render, screen, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import LoansPage from './LoansPage'

vi.mock('../services/loanApi', () => ({
  getLoans: vi.fn(),
}))

import { getLoans } from '../services/loanApi'

describe('LoansPage', () => {
  afterEach(() => cleanup())

  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('renders an empty state', async () => {
    getLoans.mockResolvedValue([])
    render(
      <MemoryRouter>
        <LoansPage />
      </MemoryRouter>,
    )

    expect(await screen.findByText('No loans found.')).toBeInTheDocument()
  })

  it('renders an API error', async () => {
    getLoans.mockRejectedValue({
      response: { data: { message: 'Unable to load loans.' } },
    })
    render(
      <MemoryRouter>
        <LoansPage />
      </MemoryRouter>,
    )

    await waitFor(() => {
      expect(screen.getByRole('alert')).toHaveTextContent('Unable to load loans.')
    })
  })
})
