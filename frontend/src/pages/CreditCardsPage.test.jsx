import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import CreditCardsPage from './CreditCardsPage'

vi.mock('../services/cardApi', () => ({
  getCards: vi.fn(),
  createCard: vi.fn(),
}))

import { getCards } from '../services/cardApi'

describe('CreditCardsPage', () => {
  beforeEach(() => {
    getCards.mockResolvedValue([])
  })

  it('rejects a full card number in the card name', async () => {
    render(<CreditCardsPage />)
    await waitFor(() => expect(getCards).toHaveBeenCalled())

    fireEvent.change(document.querySelector('[name="cardName"]'), {
      target: { value: '4111 1111 1111 1111' },
    })
    fireEvent.change(document.querySelector('[name="bank"]'), {
      target: { value: 'Test Bank' },
    })
    fireEvent.change(document.querySelector('[name="creditLimit"]'), {
      target: { value: '50000' },
    })
    fireEvent.change(document.querySelector('[name="statementDate"]'), {
      target: { value: '25' },
    })
    fireEvent.change(document.querySelector('[name="dueDate"]'), {
      target: { value: '5' },
    })
    fireEvent.click(screen.getByRole('button', { name: 'Add Card' }))

    expect(await screen.findByText('Full card numbers must not be stored.')).toBeInTheDocument()
  })
})
