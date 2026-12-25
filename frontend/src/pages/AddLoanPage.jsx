import { useState } from 'react'
import { Alert, Box, Typography } from '@mui/material'
import { useNavigate } from 'react-router-dom'
import LoanForm from '../components/LoanForm'
import { createLoan } from '../services/loanApi'

export default function AddLoanPage() {
  const navigate = useNavigate()
  const [created, setCreated] = useState(false)

  const submit = async (payload) => {
    await createLoan(payload)
    setCreated(true)
    navigate('/loans')
  }

  return (
    <Box>
      <Typography variant="h4" component="h1" mb={2}>Add Loan</Typography>
      {created && <Alert severity="success">Loan added.</Alert>}
      <LoanForm onSubmit={submit} submitLabel="Create Loan" />
    </Box>
  )
}
