import { useState } from 'react'
import {
  Alert,
  Box,
  Button,
  FormControl,
  InputLabel,
  MenuItem,
  Select,
  Stack,
  TextField,
} from '@mui/material'

const emptyLoan = {
  loanName: '',
  bank: '',
  totalAmount: '',
  monthlyEmi: '',
  startDate: '',
  endDate: '',
  interestRate: '',
  loanType: '',
  status: 'ACTIVE',
  endDateConfirmed: false,
}

export default function LoanForm({ initialValue, onSubmit, submitLabel = 'Save Loan' }) {
  const [values, setValues] = useState(initialValue || emptyLoan)
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const setField = (event) => {
    const { name, value } = event.target
    setValues((current) => ({
      ...current,
      [name]: name === 'endDateConfirmed' ? value === 'true' : value,
    }))
  }

  const submit = async (event) => {
    event.preventDefault()
    setError('')

    if (!values.loanName || !values.bank || !values.loanType) {
      setError('Loan Name, Bank and Loan Type are required.')
      return
    }
    if (!values.startDate || !values.endDate) {
      setError('Start Date and End Date are required.')
      return
    }
    if (values.endDate < values.startDate) {
      setError('End Date cannot be before Start Date.')
      return
    }
    if (Number(values.totalAmount) <= 0) {
      setError('Total Amount must be greater than zero.')
      return
    }
    if (Number(values.monthlyEmi) < 0 || Number(values.interestRate) < 0) {
      setError('Monthly EMI and Interest Rate must be non-negative.')
      return
    }
    if (values.status !== 'ACTIVE' && !values.endDateConfirmed) {
      setError('Confirm the End Date before completing or preclosing this loan.')
      return
    }

    setSubmitting(true)
    try {
      await onSubmit({
        ...values,
        totalAmount: values.totalAmount,
        monthlyEmi: values.monthlyEmi,
        interestRate: values.interestRate,
      })
    } catch (submissionError) {
      setError(submissionError.response?.data?.message || 'Unable to save the loan.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <Box component="form" onSubmit={submit} noValidate>
      <Stack spacing={2}>
        {error && <Alert severity="error">{error}</Alert>}
        <TextField label="Loan Name" name="loanName" value={values.loanName} onChange={setField} required />
        <TextField label="Bank" name="bank" value={values.bank} onChange={setField} required />
        <TextField label="Total Amount" name="totalAmount" type="number" value={values.totalAmount} onChange={setField} required />
        <TextField label="Monthly EMI" name="monthlyEmi" type="number" value={values.monthlyEmi} onChange={setField} required />
        <TextField label="Start Date" name="startDate" type="date" value={values.startDate} onChange={setField} required slotProps={{ inputLabel: { shrink: true } }} />
        <TextField label="End Date" name="endDate" type="date" value={values.endDate} onChange={setField} required slotProps={{ inputLabel: { shrink: true } }} />
        <TextField label="Interest Rate" name="interestRate" type="number" value={values.interestRate} onChange={setField} required />
        <TextField label="Loan Type" name="loanType" value={values.loanType} onChange={setField} required />
        <FormControl>
          <InputLabel>Status</InputLabel>
          <Select label="Status" name="status" value={values.status} onChange={setField}>
            <MenuItem value="ACTIVE">ACTIVE</MenuItem>
            <MenuItem value="COMPLETED">COMPLETED</MenuItem>
            <MenuItem value="PRECLOSED">PRECLOSED</MenuItem>
          </Select>
        </FormControl>
        {values.status !== 'ACTIVE' && (
          <FormControl>
            <InputLabel>Confirm End Date</InputLabel>
            <Select
              label="Confirm End Date"
              name="endDateConfirmed"
              value={String(values.endDateConfirmed)}
              onChange={setField}
            >
              <MenuItem value="false">No</MenuItem>
              <MenuItem value="true">Yes, confirm this as the last EMI date</MenuItem>
            </Select>
          </FormControl>
        )}
        <Button type="submit" variant="contained" disabled={submitting}>
          {submitting ? 'Saving...' : submitLabel}
        </Button>
      </Stack>
    </Box>
  )
}
