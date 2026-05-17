import { createRouter, createWebHistory } from 'vue-router'
import Dashboard from '../views/Dashboard.vue'
import Leads from '../views/Leads.vue'
import Sales from '../views/Sales.vue'
import Customers from '../views/Customers.vue'

const routes = [
  {
    path: '/',
    name: 'Dashboard',
    component: Dashboard
  },
  {
    path: '/leads',
    name: 'Leads',
    component: Leads
  },
  {
    path: '/sales',
    name: 'Sales',
    component: Sales
  },
  {
    path: '/customers',
    name: 'Customers',
    component: Customers
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router