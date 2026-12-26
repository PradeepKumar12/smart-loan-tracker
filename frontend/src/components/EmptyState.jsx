import { Alert } from '@mui/material'

export default function EmptyState({ message = 'No data available.' }) {
  return <Alert severity="info">{message}</Alert>
}
