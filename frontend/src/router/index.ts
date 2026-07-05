import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Layout from '../views/Layout.vue'
import Dashboard from '../views/Dashboard.vue'
import Upload from '../views/Upload.vue'
import FileList from '../views/FileList.vue'
import CreateTask from '../views/CreateTask.vue'
import TaskList from '../views/TaskList.vue'
import TaskDetail from '../views/TaskDetail.vue'
import Logs from '../views/Logs.vue'
import Executors from '../views/Executors.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: Login },
    {
      path: '/',
      component: Layout,
      redirect: '/dashboard',
      children: [
        { path: 'dashboard', component: Dashboard },
        { path: 'upload', component: Upload },
        { path: 'files', component: FileList },
        { path: 'tasks/create', component: CreateTask },
        { path: 'tasks', component: TaskList },
        { path: 'tasks/:id', component: TaskDetail },
        { path: 'logs', component: Logs },
        { path: 'executors', component: Executors }
      ]
    }
  ]
})

router.beforeEach((to) => {
  if (to.path !== '/login' && !localStorage.getItem('token')) return '/login'
})

export default router
