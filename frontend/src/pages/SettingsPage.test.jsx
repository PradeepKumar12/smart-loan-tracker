import { render, screen, waitFor } from '@testing-library/react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import SettingsPage from './SettingsPage'

vi.mock('../services/api', () => ({
  getHealth: vi.fn(),
}))

import { getHealth } from '../services/api'

describe('SettingsPage', () => {
  beforeEach(() => {
    getHealth.mockResolvedValue({ status: 'UP' })
  })

  it('shows connection status without credentials', async () => {
    render(<SettingsPage />)
    await waitFor(() => expect(getHealth).toHaveBeenCalled())

    expect(screen.getByText('Connected')).toBeInTheDocument()
    expect(screen.getByText(/Credentials are not displayed or accepted/)).toBeInTheDocument()
  })
})
