import { useEffect, useState } from 'react'
import {
  Alert,
  Box,
  Button,
  Stack,
  TextField,
  Typography,
} from '@mui/material'
import { createCard, getCards } from '../services/cardApi'
import LoadingState from '../components/LoadingState'
import ErrorState from '../components/ErrorState'
import EmptyState from '../components/EmptyState'

export default function CreditCardsPage() {
  const [cards, setCards] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [form, setForm] = useState({
    cardName: '',
    bank: '',
    creditLimit: '',
    statementDate: '',
    dueDate: '',
  })

  const load = async () => {
    setLoading(true)
    setError('')
    try {
      setCards(await getCards())
    } catch (requestError) {
      setError(requestError.response?.data?.message || 'Unable to load cards.')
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
    if (Number(form.creditLimit) < 0) {
      setError('Credit Limit cannot be negative.')
      return
    }
    if (Number(form.statementDate) < 1 || Number(form.statementDate) > 31
        || Number(form.dueDate) < 1 || Number(form.dueDate) > 31) {
      setError('Statement Date and Due Date must be between 1 and 31.')
      return
    }
    const digits = form.cardName.replace(/[ -]/g, '')
    if ((digits.match(/\d/g) || []).length >= 12) {
      setError('Full card numbers must not be stored.')
      return
    }
    setSubmitting(true)
    try {
      await createCard({
        ...form,
        creditLimit: form.creditLimit,
        statementDate: Number(form.statementDate),
        dueDate: Number(form.dueDate),
      })
      setForm({ cardName: '', bank: '', creditLimit: '', statementDate: '', dueDate: '' })
      await load()
    } catch (requestError) {
      setError(requestError.response?.data?.message || 'Unable to save the card.')
    } finally {
      setSubmitting(false)
    }
  }

  if (loading) return <LoadingState label="Loading cards" />

  return (
    <Box>
      <Typography variant="h4" component="h1" mb={2}>Credit Cards</Typography>
      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
      <Box component="form" onSubmit={submit}>
        <Stack spacing={2} mb={3}>
          <TextField label="Card Name" name="cardName" value={form.cardName} onChange={setField} required />
          <TextField label="Bank" name="bank" value={form.bank} onChange={setField} required />
          <TextField label="Credit Limit" name="creditLimit" type="number" value={form.creditLimit} onChange={setField} required />
          <TextField label="Statement Date" name="statementDate" type="number" value={form.statementDate} onChange={setField} required />
          <TextField label="Due Date" name="dueDate" type="number" value={form.dueDate} onChange={setField} required />
          <Button type="submit" variant="contained" disabled={submitting}>
            {submitting ? 'Saving...' : 'Add Card'}
          </Button>
        </Stack>
      </Box>
      {cards.length === 0 ? (
        <EmptyState message="No credit cards found." />
      ) : (
        <Stack spacing={1}>
          {cards.map((card) => (
            <Alert key={card.id} severity="info">
              {card.cardName} — {card.bank} — Credit limit {card.creditLimit}
            </Alert>
          ))}
        </Stack>
      )}
    </Box>
  )
}
