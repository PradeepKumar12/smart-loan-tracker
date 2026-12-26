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
import { Link as RouterLink } from 'react-router-dom'
import { getLoans } from '../services/loanApi'
import LoadingState from '../components/LoadingState'
import ErrorState from '../components/ErrorState'
import EmptyState from '../components/EmptyState'

export default function LoansPage() {
  const [loans, setLoans] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [search, setSearch] = useState('')
  const [status, setStatus] = useState('')

  const load = async () => {
    setLoading(true)
    setError('')
    try {
      setLoans(await getLoans({ search: search || undefined, status: status || undefined }))
    } catch (requestError) {
      setError(requestError.response?.data?.message || 'Unable to load loans.')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [status])

  if (loading) return <LoadingState label="Loading loans" />
  if (error) return <ErrorState message={error} onRetry={load} />

  return (
    <Box>
      <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" spacing={2} mb={2}>
        <Typography variant="h4" component="h1">Loans</Typography>
        <Button component={RouterLink} to="/loans/add" variant="contained">Add Loan</Button>
      </Stack>
      <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2} mb={3}>
        <TextField label="Search" value={search} onChange={(event) => setSearch(event.target.value)} />
        <TextField label="Status" select value={status} onChange={(event) => setStatus(event.target.value)} sx={{ minWidth: 160 }}>
          <MenuItem value="">All</MenuItem>
          <MenuItem value="ACTIVE">ACTIVE</MenuItem>
          <MenuItem value="COMPLETED">COMPLETED</MenuItem>
          <MenuItem value="PRECLOSED">PRECLOSED</MenuItem>
        </TextField>
        <Button variant="outlined" onClick={load}>Apply</Button>
      </Stack>
      {loans.length === 0 ? (
        <EmptyState message="No loans found." />
      ) : (
        <Stack spacing={1}>
          {loans.map((loan) => (
            <Button
              key={loan.id}
              component={RouterLink}
              to={`/loans/${loan.id}`}
              variant="outlined"
              sx={{ justifyContent: 'flex-start', textTransform: 'none' }}
            >
              {loan.loanName} — {loan.bank} — {loan.status}
            </Button>
          ))}
        </Stack>
      )}
    </Box>
  )
}
