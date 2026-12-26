import { createTheme } from '@mui/material/styles'

const theme = createTheme({
  palette: {
    primary: { main: '#102A43', contrastText: '#FFFFFF' },
    secondary: { main: '#0F766E' },
    background: { default: '#F4F7FA', paper: '#FFFFFF' },
    success: { main: '#2E7D32' },
    warning: { main: '#ED6C02' },
    error: { main: '#D32F2F' },
  },
  typography: {
    fontFamily: '"Inter", "Segoe UI", Arial, sans-serif',
  },
  components: {
    MuiButton: {
      defaultProps: { disableElevation: true },
      styleOverrides: {
        root: { textTransform: 'none', minHeight: 40 },
        containedPrimary: { '&:hover': { backgroundColor: '#1B4B70' } },
      },
    },
    MuiLink: {
      defaultProps: { underline: 'hover' },
    },
    MuiCard: {
      styleOverrides: {
        root: { boxShadow: '0 2px 10px rgba(16, 42, 67, 0.08)' },
      },
    },
  },
})

export default theme
