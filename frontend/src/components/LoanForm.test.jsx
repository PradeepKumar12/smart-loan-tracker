import { fireEvent, render, screen } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'
import LoanForm from './LoanForm'

describe('LoanForm', () => {
  it('rejects an End Date before the Start Date', async () => {
    const onSubmit = vi.fn()
    render(<LoanForm onSubmit={onSubmit} />)

    fireEvent.change(document.querySelector('[name="loanName"]'), { target: { value: 'Home Loan' } })
    fireEvent.change(document.querySelector('[name="bank"]'), { target: { value: 'Test Bank' } })
    fireEvent.change(document.querySelector('[name="totalAmount"]'), { target: { value: '100000' } })
    fireEvent.change(document.querySelector('[name="monthlyEmi"]'), { target: { value: '5000' } })
    fireEvent.change(document.querySelector('[name="startDate"]'), { target: { value: '2026-10-01' } })
    fireEvent.change(document.querySelector('[name="endDate"]'), { target: { value: '2026-09-01' } })
    fireEvent.change(document.querySelector('[name="interestRate"]'), { target: { value: '8' } })
    fireEvent.change(document.querySelector('[name="loanType"]'), { target: { value: 'HOME' } })
    fireEvent.click(screen.getByRole('button', { name: 'Save Loan' }))

    expect(await screen.findByText('End Date cannot be before Start Date.')).toBeInTheDocument()
    expect(onSubmit).not.toHaveBeenCalled()
  })
})
