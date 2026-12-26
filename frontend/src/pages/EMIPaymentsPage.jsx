import { useEffect, useState } from 'react'
import {
  Alert,
  Box,
  Button,
  MenuItem,
  Stack,
  TextField,
  Typography,
} from '@mui/material'
import { getLoans } from '../services/loanApi'
import { createPayment, getPayments } from '../services/paymentApi'
import LoadingState from '../components/LoadingState'
import EmptyState from '../components/EmptyState'

function generatedUuid() {
  if (globalThis.crypto?.randomUUID) return globalThis.crypto.randomUUID()
  return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, (character) => {
    const random = Math.random() * 16 | 0
    const value = character === 'x' ? random : (random & 0x3 | 0x8)
    return value.toString(16)
  })
}

export default function EMIPaymentsPage() {
  const [loans, setLoans] = useState([])
  const [payments, setPayments] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [notification, setNotification] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [loanId, setLoanId] = useState('')
  const [month, setMonth] = useState('')
  const [amountPaid, setAmountPaid] = useState('')
  const [paymentDate, setPaymentDate] = useState('')
  const [notes, setNotes] = useState('')

  const load = async (loan = loanId, obligationMonth = month) => {
    setLoading(true)
    setError('')
    try {
      const [loanRows, paymentRows] = await Promise.all([
        getLoans(),
        getPayments({
          loanId: loan || undefined,
          month: obligationMonth || undefined,
        }),
      ])
      setLoans(loanRows)
      setPayments(paymentRows)
    } catch (requestError) {
      setError(requestError.response?.data?.message || 'Unable to load EMI payments.')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  const submit = async (event) => {
    event.preventDefault()
    setError('')
    setNotification('')
    if (!loanId || !month) {
      setError('Loan and month are required.')
      return
    }
    if (Number(amountPaid) < 0) {
      setError('Amount Paid cannot be negative.')
      return
    }
    if (Number(amountPaid) > 0 && !paymentDate) {
      setError('Payment Date is required for a positive payment.')
      return
    }
    setSubmitting(true)
    try {
      await createPayment({
        id: generatedUuid(),
        loanId,
        month,
        amountPaid: amountPaid || '0',
        paymentDate: Number(amountPaid) > 0 ? paymentDate : null,
        notes,
      })
      setNotification('EMI payment saved.')
      setAmountPaid('')
      setPaymentDate('')
      setNotes('')
      await load()
    } catch (requestError) {
      setError(requestError.response?.data?.message || 'Unable to save EMI payment.')
    } finally {
      setSubmitting(false)
    }
  }

  if (loading) return <LoadingState label="Loading EMI payments" />

  return (
    <Box>
      <Typography variant="h4" component="h1" mb={2}>EMI Payments</Typography>
      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
      {notification && <Alert severity="success" sx={{ mb: 2 }}>{notification}</Alert>}
      <Box component="form" onSubmit={submit}>
        <Stack spacing={2} mb={3}>
          <TextField select label="Loan" value={loanId} onChange={(event) => setLoanId(event.target.value)}>
            {loans.map((loan) => (
              <MenuItem key={loan.id} value={loan.id}>{loan.loanName}</MenuItem>
            ))}
          </TextField>
          <TextField label="Month" type="month" value={month} onChange={(event) => setMonth(event.target.value)} slotProps={{ inputLabel: { shrink: true } }} />
          <TextField label="Amount Paid" type="number" value={amountPaid} onChange={(event) => setAmountPaid(event.target.value)} />
          <TextField label="Payment Date" type="date" value={paymentDate} onChange={(event) => setPaymentDate(event.target.value)} slotProps={{ inputLabel: { shrink: true } }} />
          <TextField label="Notes" value={notes} onChange={(event) => setNotes(event.target.value)} />
          <Button type="submit" variant="contained" disabled={submitting}>
            {submitting ? 'Saving...' : 'Save Payment'}
          </Button>
        </Stack>
      </Box>
      <Button variant="outlined" onClick={() => load()} sx={{ mb: 2 }}>Refresh</Button>
      {payments.length === 0 ? (
        <EmptyState message="No EMI payment history found." />
      ) : (
        <Stack spacing={1}>
          {payments.map((payment) => (
            <Alert key={payment.id} severity={payment.status === 'PAID' ? 'success' : payment.status === 'PARTIAL' ? 'warning' : 'info'}>
              {payment.month}: Due {payment.emiDue}, Paid {payment.amountPaid}, {payment.status}
            </Alert>
          ))}
        </Stack>
      )}
    </Box>
  )
}
