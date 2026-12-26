import { useEffect, useState } from 'react'
import {
  Alert,
  Box,
  Button,
  Chip,
  Paper,
  Stack,
  Typography,
} from '@mui/material'
import { getHealth } from '../services/api'

export default function SettingsPage() {
  const [status, setStatus] = useState('Checking')
  const [error, setError] = useState('')
  const [checking, setChecking] = useState(false)

  const checkConnection = async () => {
    setChecking(true)
    setError('')
    try {
      const health = await getHealth()
      setStatus(health.status === 'UP' ? 'Connected' : 'Unavailable')
    } catch {
      setStatus('Unavailable')
      setError('Backend connection could not be verified.')
    } finally {
      setChecking(false)
    }
  }

  useEffect(() => {
    checkConnection()
  }, [])

  return (
    <Box>
      <Typography variant="h4" component="h1" mb={2}>Settings</Typography>
      {error && <Alert severity="error" sx={{ mb: 2 }} role="alert">{error}</Alert>}
      <Stack spacing={2}>
        <Paper sx={{ p: 2 }}>
          <Typography variant="h6" mb={1}>Connection status</Typography>
          <Stack direction="row" spacing={1} alignItems="center">
            <Chip
              label={status}
              color={status === 'Connected' ? 'success' : status === 'Checking' ? 'default' : 'error'}
            />
            <Button variant="outlined" onClick={checkConnection} disabled={checking}>
              {checking ? 'Checking...' : 'Check again'}
            </Button>
          </Stack>
        </Paper>
        <Paper sx={{ p: 2 }}>
          <Typography variant="h6" mb={1}>Non-secret preferences</Typography>
          <Typography>API base URL: {import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'}</Typography>
          <Typography>Timezone: Asia/Kolkata</Typography>
          <Typography>Currency: INR (en-IN)</Typography>
          <Typography>Tracking month: configured by the backend, not shown here</Typography>
        </Paper>
        <Alert severity="info">
          Credentials are not displayed or accepted on this page.
        </Alert>
      </Stack>
    </Box>
  )
}
