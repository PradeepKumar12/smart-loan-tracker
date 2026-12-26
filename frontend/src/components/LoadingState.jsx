import { Box, Skeleton, Stack } from '@mui/material'

export default function LoadingState({ label = 'Loading data' }) {
  return (
    <Stack spacing={2} aria-label={label} role="status">
      <Skeleton variant="text" width="35%" height={48} />
      <Skeleton variant="rectangular" height={72} />
      <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', md: 'repeat(2, 1fr)' }, gap: 2 }}>
        <Skeleton variant="rectangular" height={180} />
        <Skeleton variant="rectangular" height={180} />
      </Box>
    </Stack>
  )
}
