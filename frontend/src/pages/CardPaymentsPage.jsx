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
import { getCards } from '../services/cardApi'
import { createCardPayment, getCardPayments } from '../services/cardPaymentApi'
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

export default function CardPaymentsPage() {
  const [cards, setCards] = useState([])
  const [payments, setPayments] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [notification, setNotification] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [form, setForm] = useState({
    cardId: '',
    month: '',
    billAmount: '',
    amountPaid: '',
    paymentDate: '',
    notes: '',
  })

  const load = async () => {
    setLoading(true)
    setError('')
    try {
      const [cardRows, paymentRows] = await Promise.all([
        getCards(),
        getCardPayments({
          cardId: form.cardId || undefined,
          month: form.month || undefined,
        }),
      ])
      setCards(cardRows)
      setPayments(paymentRows)
    } catch (requestError) {
      setError(requestError.response?.data?.message || 'Unable to load card payments.')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  const setField = (event) => {
    setForm((current) => ({ ...current, [event.target.name]: event.target.value }))
  }

  const submit = async (event) => {
    event.preventDefault()
    setError('')
    setNotification('')
    if (!form.cardId || !form.month) {
      setError('Card and month are required.')
      return
    }
    if (Number(form.amountPaid) < 0) {
      setError('Amount Paid cannot be negative.')
      return
    }
    if (Number(form.amountPaid) > 0 && !form.paymentDate) {
      setError('Payment Date is required for a positive payment.')
      return
    }
    setSubmitting(true)
    try {
      await createCardPayment({
        id: generatedUuid(),
        cardId: form.cardId,
        month: form.month,
        billAmount: form.billAmount || '0',
        amountPaid: form.amountPaid || '0',
        paymentDate: Number(form.amountPaid) > 0 ? form.paymentDate : null,
        notes: form.notes,
      })
      setNotification('Card payment saved.')
      setForm((current) => ({
        ...current,
        billAmount: '',
        amountPaid: '',
        paymentDate: '',
        notes: '',
      }))
      await load()
    } catch (requestError) {
      setError(requestError.response?.data?.message || 'Unable to save card payment.')
    } finally {
      setSubmitting(false)
    }
  }

  if (loading) return <LoadingState label="Loading card payments" />

  return (
    <Box>
      <Typography variant="h4" component="h1" mb={2}>Card Payments</Typography>
      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
      {notification && <Alert severity="success" sx={{ mb: 2 }}>{notification}</Alert>}
      <Box component="form" onSubmit={submit}>
        <Stack spacing={2} mb={3}>
          <TextField select label="Card" name="cardId" value={form.cardId} onChange={setField}>
            {cards.map((card) => (
              <MenuItem key={card.id} value={card.id}>{card.cardName}</MenuItem>
            ))}
          </TextField>
          <TextField label="Statement Month" name="month" type="month" value={form.month} onChange={setField} slotProps={{ inputLabel: { shrink: true } }} />
          <TextField label="Bill Amount" name="billAmount" type="number" value={form.billAmount} onChange={setField} />
          <TextField label="Amount Paid" name="amountPaid" type="number" value={form.amountPaid} onChange={setField} />
          <TextField label="Payment Date" name="paymentDate" type="date" value={form.paymentDate} onChange={setField} slotProps={{ inputLabel: { shrink: true } }} />
          <TextField label="Notes" name="notes" value={form.notes} onChange={setField} />
          <Button type="submit" variant="contained" disabled={submitting}>
            {submitting ? 'Saving...' : 'Save Payment'}
          </Button>
        </Stack>
      </Box>
      {payments.length === 0 ? (
        <EmptyState message="No card payment history found." />
      ) : (
        <Stack spacing={1}>
          {payments.map((payment) => (
            <Alert key={payment.id} severity={payment.status === 'PAID' ? 'success' : 'warning'}>
              {payment.month}: Bill {payment.billAmount}, Paid {payment.amountPaid}, {payment.status}
            </Alert>
          ))}
        </Stack>
      )}
    </Box>
  )
}
