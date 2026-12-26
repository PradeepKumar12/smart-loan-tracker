import { useEffect, useState } from 'react'
import {
  Alert,
  Box,
  Button,
  Grid,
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
import {
  BarChart,
  Bar,
  CartesianGrid,
  Legend,
  LineChart,
  Line,
  PieChart,
  Pie,
  Tooltip,
  XAxis,
  YAxis,
  ResponsiveContainer,
} from 'recharts'
import { getDashboard } from '../services/dashboardApi'
import LoadingState from '../components/LoadingState'

const inr = new Intl.NumberFormat('en-IN', {
  style: 'currency',
  currency: 'INR',
  maximumFractionDigits: 2,
})

function DashboardCard({ title, value, calculated }) {
  return (
    <Grid size={{ xs: 12, sm: 6, md: 3 }}>
      <Paper sx={{ p: 2, height: '100%' }}>
        <Typography variant="body2" color="text.secondary">{title}</Typography>
        <Typography variant="h5" sx={{ mt: 1 }}>{value}</Typography>
        {calculated && (
          <Typography variant="caption" color="text.secondary">
            Calculated or recorded obligation
          </Typography>
        )}
      </Paper>
    </Grid>
  )
}

function EmptyTable({ title, rows, children }) {
  if (!rows || rows.length === 0) {
    return (
      <Paper sx={{ p: 2 }}>
        <Typography variant="h6" mb={1}>{title}</Typography>
        <Alert severity="info">No data available.</Alert>
      </Paper>
    )
  }
  return (
    <Paper sx={{ p: 2, overflowX: 'auto' }}>
      <Typography variant="h6" mb={1}>{title}</Typography>
      {children}
    </Paper>
  )
}

export default function DashboardPage() {
  const [month, setMonth] = useState('')
  const [dashboard, setDashboard] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const load = async (selectedMonth = month) => {
    setLoading(true)
    setError('')
    try {
      setDashboard(await getDashboard(selectedMonth || undefined))
    } catch (requestError) {
      setError(requestError.response?.data?.message || 'Unable to load dashboard.')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load('')
  }, [])

  if (loading) return <LoadingState label="Loading dashboard" />
  if (error) return <Alert severity="error">{error}</Alert>
  if (!dashboard) return <Alert severity="info">No dashboard data available.</Alert>

  const kpis = dashboard.kpis
  const charts = dashboard.charts
  const tables = dashboard.tables

  return (
    <Box>
      <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" alignItems={{ sm: 'center' }} spacing={2} mb={2}>
        <Typography variant="h4" component="h1">Dashboard</Typography>
        <Stack direction="row" spacing={1}>
          <TextField
            label="Month"
            type="month"
            value={month}
            onChange={(event) => setMonth(event.target.value)}
            slotProps={{ inputLabel: { shrink: true } }}
          />
          <Button variant="outlined" onClick={() => load(month)}>Refresh</Button>
        </Stack>
      </Stack>

      {dashboard.labels?.length > 0 && (
        <Stack spacing={0.5} mb={2}>
          {dashboard.labels.map((label) => (
            <Alert key={label} severity="info">{label}</Alert>
          ))}
        </Stack>
      )}

      <Grid container spacing={2} mb={3}>
        <DashboardCard title="Total Original Loan Amount" value={inr.format(kpis.totalOriginalLoanAmount)} />
        <DashboardCard title="Total EMI Due" value={inr.format(kpis.totalEmiDue)} calculated />
        <DashboardCard title="Total Loan EMI Paid" value={inr.format(kpis.totalLoanEmiPaid)} />
        <DashboardCard title="Total Unpaid EMI" value={inr.format(kpis.totalUnpaidEmi)} calculated />
        <DashboardCard title="Total Credit Card Bills" value={inr.format(kpis.totalCreditCardBills)} calculated />
        <DashboardCard title="Total Credit Card Payments" value={inr.format(kpis.totalCreditCardPayments)} />
        <DashboardCard title="Total Credit Card Outstanding" value={inr.format(kpis.totalCreditCardOutstanding)} calculated />
        <DashboardCard title="Total Monthly Payment Due" value={inr.format(kpis.totalMonthlyPaymentDue)} calculated />
      </Grid>

      <Typography variant="body2" color="text.secondary" mb={2}>
        Outstanding principal: {kpis.outstandingPrincipal}
      </Typography>

      <Grid container spacing={2} mb={3}>
        <Grid size={{ xs: 12, md: 6 }}>
          <Paper sx={{ p: 2, height: 320 }}>
            <Typography variant="h6" mb={1}>EMI Due vs Paid</Typography>
            <ResponsiveContainer width="100%" height="90%">
              <BarChart data={charts.emiDueVsPaid}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="month" />
                <YAxis />
                <Tooltip />
                <Legend />
                <Bar dataKey="due" fill="#102A43" name="Due" />
                <Bar dataKey="paid" fill="#0F766E" name="Paid" />
              </BarChart>
            </ResponsiveContainer>
          </Paper>
        </Grid>
        <Grid size={{ xs: 12, md: 6 }}>
          <Paper sx={{ p: 2, height: 320 }}>
            <Typography variant="h6" mb={1}>Card Bills vs Paid</Typography>
            <ResponsiveContainer width="100%" height="90%">
              <LineChart data={charts.cardBillsVsPaid}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="month" />
                <YAxis />
                <Tooltip />
                <Legend />
                <Line type="monotone" dataKey="bill" stroke="#102A43" name="Bill" />
                <Line type="monotone" dataKey="paid" stroke="#0F766E" name="Paid" />
              </LineChart>
            </ResponsiveContainer>
          </Paper>
        </Grid>
        <Grid size={{ xs: 12, md: 6 }}>
          <Paper sx={{ p: 2, height: 320 }}>
            <Typography variant="h6" mb={1}>Yearly Payment Summary</Typography>
            <ResponsiveContainer width="100%" height="90%">
              <LineChart data={charts.yearlyPaymentSummary}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="month" />
                <YAxis />
                <Tooltip />
                <Legend />
                <Line dataKey="loanPaid" stroke="#102A43" name="Loan Paid" />
                <Line dataKey="cardPaid" stroke="#0F766E" name="Card Paid" />
              </LineChart>
            </ResponsiveContainer>
          </Paper>
        </Grid>
        <Grid size={{ xs: 12, md: 6 }}>
          <Paper sx={{ p: 2, height: 320 }}>
            <Typography variant="h6" mb={1}>Loan-wise Payment Distribution</Typography>
            <ResponsiveContainer width="100%" height="90%">
              <PieChart>
                <Tooltip />
                <Legend />
                <Pie data={charts.loanWisePaymentDistribution} dataKey="paid" nameKey="loanName" fill="#0F766E" />
              </PieChart>
            </ResponsiveContainer>
          </Paper>
        </Grid>
      </Grid>

      <Grid container spacing={2}>
        <Grid size={{ xs: 12, md: 6 }}>
          <EmptyTable title="Active Loans" rows={tables.activeLoans}>
            <Table size="small">
              <TableHead><TableRow><TableCell>Name</TableCell><TableCell>Bank</TableCell><TableCell align="right">Amount</TableCell></TableRow></TableHead>
              <TableBody>{tables.activeLoans.map((row) => (
                <TableRow key={row.id}>
                  <TableCell>{row.name}</TableCell><TableCell>{row.bank}</TableCell>
                  <TableCell align="right">{inr.format(row.totalAmount)}</TableCell>
                </TableRow>
              ))}</TableBody>
            </Table>
          </EmptyTable>
        </Grid>
        <Grid size={{ xs: 12, md: 6 }}>
          <EmptyTable title="Recent Payments" rows={tables.recentPayments}>
            <Table size="small">
              <TableHead><TableRow><TableCell>Type</TableCell><TableCell>Month</TableCell><TableCell align="right">Amount</TableCell></TableRow></TableHead>
              <TableBody>{tables.recentPayments.map((row) => (
                <TableRow key={row.id}>
                  <TableCell>{row.type}</TableCell><TableCell>{row.month}</TableCell>
                  <TableCell align="right">{inr.format(row.amount)}</TableCell>
                </TableRow>
              ))}</TableBody>
            </Table>
          </EmptyTable>
        </Grid>
        <Grid size={{ xs: 12, md: 6 }}>
          <EmptyTable title="Upcoming EMI" rows={tables.upcomingEmi}>
            <Table size="small">
              <TableHead><TableRow><TableCell>Loan</TableCell><TableCell align="right">Due</TableCell><TableCell align="right">Unpaid</TableCell></TableRow></TableHead>
              <TableBody>{tables.upcomingEmi.map((row, index) => (
                <TableRow key={`${row.loanName}-${index}`}>
                  <TableCell>{row.loanName}</TableCell>
                  <TableCell align="right">{inr.format(row.due)}</TableCell>
                  <TableCell align="right">{inr.format(row.unpaid)}</TableCell>
                </TableRow>
              ))}</TableBody>
            </Table>
          </EmptyTable>
        </Grid>
        <Grid size={{ xs: 12, md: 6 }}>
          <EmptyTable title="Card Outstanding" rows={tables.cardOutstanding}>
            <Table size="small">
              <TableHead><TableRow><TableCell>Card</TableCell><TableCell>Bank</TableCell><TableCell align="right">Outstanding</TableCell></TableRow></TableHead>
              <TableBody>{tables.cardOutstanding.map((row, index) => (
                <TableRow key={`${row.cardName}-${index}`}>
                  <TableCell>{row.cardName}</TableCell><TableCell>{row.bank}</TableCell>
                  <TableCell align="right">{inr.format(row.outstanding)}</TableCell>
                </TableRow>
              ))}</TableBody>
            </Table>
          </EmptyTable>
        </Grid>
      </Grid>
    </Box>
  )
}
