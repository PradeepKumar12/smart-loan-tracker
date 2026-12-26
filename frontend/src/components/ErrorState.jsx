import { Alert, Button, Stack } from '@mui/material'

export default function ErrorState({ message, onRetry }) {
  return (
    <Stack spacing={2}>
      <Alert severity="error" role="alert">{message}</Alert>
      {onRetry && (
        <Button variant="outlined" onClick={onRetry} sx={{ alignSelf: 'flex-start' }}>
          Retry
        </Button>
      )}
    </Stack>
  )
}
