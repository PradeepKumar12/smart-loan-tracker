import { useEffect, useState } from 'react'
import {
  Alert,
  Box,
  Button,
  MenuItem,
  Paper,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableRow,
  TextField,
  Typography,
} from '@mui/material'
import { getAnnualReport } from '../services/annualReportApi'
import { getLoans } from '../services/loanApi'
import LoadingState from '../components/LoadingState'
import ErrorState from '../components/ErrorState'
import EmptyState from '../components/EmptyState'

const inr = new Intl.NumberFormat('en-IN', {
  style: 'currency',
  currency: 'INR',
  maximumFractionDigits: 2,
})

export default function AnnualSummaryPage() {
  const [loans, setLoans] = useState([])
  const [loanId, setLoanId] = useState('')
  const [bank, setBank] = useState('')
  const [fy, setFy] = useState('2026')
  const [report, setReport] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const load = async () => {
    setLoading(true)
    setError('')
    try {
      const [loanRows, annualReport] = await Promise.all([
        getLoans(),
        getAnnualReport({ fy: Number(fy), loanId, bank }),
      ])
      setLoans(loanRows)
      setReport(annualReport)
    } catch (requestError) {
      setError(requestError.response?.data?.message || 'Unable to load annual summary.')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  if (loading) return <LoadingState label="Loading annual summary" />
  if (error) return <ErrorState message={error} onRetry={load} />
  if (!report) return <Alert severity="info">No annual summary available.</Alert>

  const banks = [...new Set(loans.map((loan) => loan.bank).filter(Boolean))]

  return (
    <Box>
      <Typography variant="h4" component="h1" mb={2}>Annual Summary</Typography>
      <Alert severity="info" sx={{ mb: 2 }}>
        Amounts are grouped by obligation month, not Payment Date.
      </Alert>
      <Stack direction={{ xs: 'column', md: 'row' }} spacing={2} mb={3}>
        <TextField
          label="Financial Year"
          type="number"
          value={fy}
          onChange={(event) => setFy(event.target.value)}
          sx={{ minWidth: 180 }}
        />
        <TextField
          select
          label="Loan"
          value={loanId}
          onChange={(event) => setLoanId(event.target.value)}
          sx={{ minWidth: 220 }}
        >
          <MenuItem value="">All loans</MenuItem>
          {loans.map((loan) => (
            <MenuItem key={loan.id} value={loan.id}>{loan.loanName}</MenuItem>
          ))}
        </TextField>
        <TextField
          select
          label="Bank"
          value={bank}
          onChange={(event) => setBank(event.target.value)}
          sx={{ minWidth: 180 }}
        >
          <MenuItem value="">All banks</MenuItem>
          {banks.map((bankName) => (
            <MenuItem key={bankName} value={bankName}>{bankName}</MenuItem>
          ))}
        </TextField>
        <Button variant="contained" onClick={load}>Apply</Button>
      </Stack>

      <Typography variant="h6" mb={2}>
        {report.fyLabel}: {report.startMonth} to {report.endMonth}
      </Typography>
      <Stack direction={{ xs: 'column', md: 'row' }} spacing={2} mb={3}>
        <Paper sx={{ p: 2, flex: 1 }}>
          <Typography color="text.secondary">Annual EMI Due</Typography>
          <Typography variant="h5">{inr.format(report.annualEmiDue)}</Typography>
        </Paper>
        <Paper sx={{ p: 2, flex: 1 }}>
          <Typography color="text.secondary">Annual Paid</Typography>
          <Typography variant="h5">{inr.format(report.annualPaid)}</Typography>
        </Paper>
        <Paper sx={{ p: 2, flex: 1 }}>
          <Typography color="text.secondary">Annual Unpaid EMI</Typography>
          <Typography variant="h5">{inr.format(report.annualUnpaid)}</Typography>
        </Paper>
      </Stack>

      {report.months.length === 0 ? (
        <EmptyState message="No monthly data available." />
      ) : (
        <Paper sx={{ overflowX: 'auto' }}>
          <Table size="small">
            <TableHead>
              <TableRow>
                <TableCell>Month</TableCell>
                <TableCell align="right">EMI Due</TableCell>
                <TableCell align="right">Loan Paid</TableCell>
                <TableCell align="right">Card Paid</TableCell>
                <TableCell align="right">Unpaid EMI</TableCell>
                <TableCell>EMI Status</TableCell>
                <TableCell>Card Status</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {report.months.map((row) => (
                <TableRow key={row.month}>
                  <TableCell>{row.month}</TableCell>
                  <TableCell align="right">{inr.format(row.emiDue)}</TableCell>
                  <TableCell align="right">{inr.format(row.loanPaid)}</TableCell>
                  <TableCell align="right">{inr.format(row.cardPaid)}</TableCell>
                  <TableCell align="right">{inr.format(row.unpaidEmi)}</TableCell>
                  <TableCell>{row.emiStatus}</TableCell>
                  <TableCell>{row.cardStatus}</TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </Paper>
      )}
    </Box>
  )
}
