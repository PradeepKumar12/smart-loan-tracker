import { useEffect, useState } from 'react'
import { Alert, Box, Button, CircularProgress, Dialog, DialogActions, DialogContent, DialogTitle, Stack, Typography } from '@mui/material'
import { useNavigate, useParams } from 'react-router-dom'
import LoanForm from '../components/LoanForm'
import { deleteLoan, getLoan, updateLoan } from '../services/loanApi'

export default function LoanDetailsPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [loan, setLoan] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [confirmDelete, setConfirmDelete] = useState(false)

  useEffect(() => {
    getLoan(id)
      .then(setLoan)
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

  if (loading) return <CircularProgress aria-label="Loading loan" />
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
