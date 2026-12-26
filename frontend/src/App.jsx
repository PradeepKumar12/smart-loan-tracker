import { useEffect, useState } from 'react'
import {
  AppBar,
  Box,
  Button,
  CssBaseline,
  Drawer,
  IconButton,
  List,
  ListItemButton,
  ListItemIcon,
  ListItemText,
  Toolbar,
  Typography,
  useMediaQuery,
} from '@mui/material'
import MenuIcon from '@mui/icons-material/Menu'
import DashboardIcon from '@mui/icons-material/Dashboard'
import AccountBalanceIcon from '@mui/icons-material/AccountBalance'
import CreditCardIcon from '@mui/icons-material/CreditCard'
import AssessmentIcon from '@mui/icons-material/Assessment'
import SettingsIcon from '@mui/icons-material/Settings'
import { BrowserRouter, NavLink, Route, Routes } from 'react-router-dom'
import theme from './theme'
import { ThemeProvider } from '@mui/material/styles'
import LoansPage from './pages/LoansPage'
import AddLoanPage from './pages/AddLoanPage'
import LoanDetailsPage from './pages/LoanDetailsPage'
import EMIPaymentsPage from './pages/EMIPaymentsPage'
import CreditCardsPage from './pages/CreditCardsPage'
import CardPaymentsPage from './pages/CardPaymentsPage'
import DashboardPage from './pages/DashboardPage'
import AnnualSummaryPage from './pages/AnnualSummaryPage'
import SettingsPage from './pages/SettingsPage'
import LoginPage from './pages/LoginPage'
import { getMe, logout } from './services/authApi'

const drawerWidth = 256

const navigation = [
  { label: 'Dashboard', path: '/', icon: <DashboardIcon /> },
  { label: 'Loans', path: '/loans', icon: <AccountBalanceIcon /> },
  { label: 'EMI Payments', path: '/emi-payments', icon: <AccountBalanceIcon /> },
  { label: 'Credit Cards', path: '/cards', icon: <CreditCardIcon /> },
  { label: 'Card Payments', path: '/card-payments', icon: <CreditCardIcon /> },
  { label: 'Annual Summary', path: '/annual-summary', icon: <AssessmentIcon /> },
  { label: 'Settings', path: '/settings', icon: <SettingsIcon /> },
]

function PlaceholderPage({ title }) {
  return (
    <Box>
      <Typography variant="h4" component="h1" gutterBottom>
        {title}
      </Typography>
      <Typography color="text.secondary">This page will be implemented in a later phase.</Typography>
    </Box>
  )
}

function AppShell({ onLogout }) {
  const [mobileOpen, setMobileOpen] = useState(false)
  const isDesktop = useMediaQuery(theme.breakpoints.up('md'))

  const drawer = (
    <Box>
      <Toolbar>
        <Typography variant="h6" component="div" fontWeight={700}>
          Smart Loan Tracker
        </Typography>
      </Toolbar>
      <List component="nav" aria-label="Main navigation">
        {navigation.map((item) => (
          <ListItemButton
            key={item.path}
            component={NavLink}
            to={item.path}
            onClick={() => setMobileOpen(false)}
            sx={{
              '&.active': {
                bgcolor: 'primary.main',
                color: 'primary.contrastText',
                '& .MuiListItemIcon-root': { color: 'inherit' },
              },
            }}
          >
            <ListItemIcon sx={{ minWidth: 40 }}>{item.icon}</ListItemIcon>
            <ListItemText primary={item.label} />
          </ListItemButton>
        ))}
      </List>
    </Box>
  )

  return (
    <Box sx={{ display: 'flex', minHeight: '100vh' }}>
      <CssBaseline />
      <Box
        component="a"
        href="#main-content"
        sx={{
          position: 'absolute',
          left: -9999,
          top: 8,
          zIndex: 2000,
          bgcolor: 'background.paper',
          px: 2,
          py: 1,
          '&:focus': { left: 8 },
        }}
      >
        Skip to main content
      </Box>
      <AppBar
        position="fixed"
        sx={{ zIndex: (currentTheme) => currentTheme.zIndex.drawer + 1 }}
      >
        <Toolbar>
          {!isDesktop && (
            <IconButton
              color="inherit"
              aria-label="Open navigation"
              edge="start"
              onClick={() => setMobileOpen(true)}
              sx={{ mr: 2 }}
            >
              <MenuIcon />
            </IconButton>
          )}
          <Typography variant="h6" noWrap component="div">
            Finance Tracker
          </Typography>
          <Button
            color="inherit"
            onClick={onLogout}
            sx={{ ml: 'auto' }}
          >
            Logout
          </Button>
        </Toolbar>
      </AppBar>
      <Box component="nav" sx={{ width: { md: drawerWidth }, flexShrink: { md: 0 } }}>
        <Drawer
          variant={isDesktop ? 'permanent' : 'temporary'}
          open={isDesktop ? true : mobileOpen}
          onClose={() => setMobileOpen(false)}
          sx={{
            '& .MuiDrawer-paper': { boxSizing: 'border-box', width: drawerWidth },
          }}
        >
          {drawer}
        </Drawer>
      </Box>
      <Box
        id="main-content"
        component="main"
        tabIndex={-1}
        sx={{ flexGrow: 1, p: { xs: 2, md: 3 }, mt: 8, minWidth: 0 }}
      >
        <Routes>
          <Route path="/" element={<DashboardPage />} />
          <Route path="/loans" element={<LoansPage />} />
          <Route path="/loans/add" element={<AddLoanPage />} />
          <Route path="/loans/:id" element={<LoanDetailsPage />} />
          <Route path="/emi-payments" element={<EMIPaymentsPage />} />
          <Route path="/cards" element={<CreditCardsPage />} />
          <Route path="/card-payments" element={<CardPaymentsPage />} />
          <Route path="/annual-summary" element={<AnnualSummaryPage />} />
          <Route path="/settings" element={<SettingsPage />} />
          <Route path="*" element={<PlaceholderPage title="Page not found" />} />
        </Routes>
      </Box>
    </Box>
  )
}

export default function App() {
  const [authenticated, setAuthenticated] = useState(null)

  useEffect(() => {
    getMe()
      .then((result) => setAuthenticated(result.authenticated))
      .catch(() => setAuthenticated(false))

    const handleUnauthorized = () => setAuthenticated(false)
    window.addEventListener('loantracker:unauthorized', handleUnauthorized)
    return () => window.removeEventListener('loantracker:unauthorized', handleUnauthorized)
  }, [])

  const handleLogout = async () => {
    try {
      await logout()
    } finally {
      setAuthenticated(false)
    }
  }

  if (authenticated === null) {
    return null
  }

  if (!authenticated) {
    return (
      <ThemeProvider theme={theme}>
        <LoginPage onAuthenticated={() => setAuthenticated(true)} />
      </ThemeProvider>
    )
  }

  return (
    <ThemeProvider theme={theme}>
      <BrowserRouter>
        <AppShell onLogout={handleLogout} />
      </BrowserRouter>
    </ThemeProvider>
  )
}
