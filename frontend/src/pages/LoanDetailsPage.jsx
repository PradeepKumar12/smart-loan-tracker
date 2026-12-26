import { useEffect, useState } from 'react'
import { Alert, Box, Button, Dialog, DialogActions, DialogContent, DialogTitle, Stack, Typography } from '@mui/material'
import { useNavigate, useParams } from 'react-router-dom'
import LoanForm from '../components/LoanForm'
import { deleteLoan, getLoan, updateLoan } from '../services/loanApi'
import { getPayments } from '../services/paymentApi'
import LoadingState from '../components/LoadingState'
import EmptyState from '../components/EmptyState'

export default function LoanDetailsPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [loan, setLoan] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [confirmDelete, setConfirmDelete] = useState(false)
  const [payments, setPayments] = useState([])

  useEffect(() => {
    Promise.all([getLoan(id), getPayments({ loanId: id })])
      .then(([loanData, paymentData]) => {
        setLoan(loanData)
        setPayments(paymentData)
      })
      .catch((requestError) => setError(requestError.response?.data?.message || 'Unable to load the loan.'))
      .finally(() => setLoading(false))
  }, [id])

  const submit = async (payload) => {
    const updated = await updateLoan(id, payload)
    setLoan(updated)
  }

  const remove = async () => {
    try {
      await deleteLoan(id)
      navigate('/loans')
    } catch (requestError) {
      setError(requestError.response?.data?.message || 'Unable to delete the loan.')
      setConfirmDelete(false)
    }
  }

  if (loading) return <LoadingState label="Loading loan" />
  if (error) return <Alert severity="error">{error}</Alert>
  if (!loan) return <Alert severity="info">Loan not found.</Alert>

  return (
    <Box>
      <Stack direction="row" justifyContent="space-between" alignItems="center" mb={2}>
        <Typography variant="h4" component="h1">Loan Details</Typography>
        <Button color="error" variant="outlined" onClick={() => setConfirmDelete(true)}>Delete</Button>
      </Stack>
      <LoanForm
        initialValue={{ ...loan, endDateConfirmed: false }}
        onSubmit={submit}
        submitLabel="Update Loan"
      />
      <Typography variant="h5" component="h2" mt={3} mb={1}>EMI Payment History</Typography>
      {payments.length === 0 ? (
        <EmptyState message="No EMI payments found." />
      ) : (
        <Stack spacing={1}>
          {payments.map((payment) => (
            <Alert key={payment.id} severity={payment.status === 'PAID' ? 'success' : 'warning'}>
              {payment.month}: Due {payment.emiDue}, Paid {payment.amountPaid}, {payment.status}
            </Alert>
          ))}
        </Stack>
      )}
      <Dialog open={confirmDelete} onClose={() => setConfirmDelete(false)}>
        <DialogTitle>Delete loan?</DialogTitle>
        <DialogContent>A loan with existing payment records cannot be deleted.</DialogContent>
        <DialogActions>
          <Button onClick={() => setConfirmDelete(false)}>Cancel</Button>
          <Button color="error" onClick={remove}>Delete</Button>
        </DialogActions>
      </Dialog>
    </Box>
  )
}
