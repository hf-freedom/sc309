import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

export default {
  getLeads() {
    return api.get('/leads')
  },
  createLead(data) {
    return api.post('/leads', data)
  },
  followUpLead(id, note) {
    return api.put(`/leads/${id}/follow`, { note })
  },
  convertToOpportunity(id) {
    return api.post(`/leads/${id}/convert`)
  },
  getScanResult() {
    return api.get('/leads/scan-result')
  },
  triggerScan() {
    return api.post('/leads/scan')
  },
  getSalespersons() {
    return api.get('/salespersons')
  },
  createSalesperson(data) {
    return api.post('/salespersons', data)
  },
  getCustomers() {
    return api.get('/customers')
  }
}