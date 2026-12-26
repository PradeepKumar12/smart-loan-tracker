import api from './api'

export async function getAnnualReport({ fy, loanId, bank }) {
  const response = await api.get('/api/reports/annual', {
    params: {
      fy,
      loanId: loanId || undefined,
      bank: bank || undefined,
    },
  })
  return response.data
}
