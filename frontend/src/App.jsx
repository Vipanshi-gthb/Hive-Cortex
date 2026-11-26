import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider } from './context/AuthContext'
import Navbar from './components/Navbar'
import ProtectedRoute from './components/ProtectedRoute'
import HomePage from './pages/HomePage'
import Login from './pages/Login'
import Register from './pages/Register'
import Dashboard from './pages/Dashboard'
import PmConsole from './pages/PmConsole'
import Unauthorized from './pages/Unauthorized'
import Projects from './pages/Projects'
import ProjectDetail from './pages/ProjectDetail'
import ProjectDashboard from './pages/ProjectDashboard'
import AiProjectBuilder from './pages/AiProjectBuilder'
import DependencyGraph from './pages/DependencyGraph'

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <div className="min-h-screen bg-slate-950 text-slate-100 flex flex-col font-sans selection:bg-indigo-500 selection:text-white">
          <Navbar />
          <main className="flex-1">
            <Routes>
              {/* Public Routes */}
              <Route path="/" element={<HomePage />} />
              <Route path="/login" element={<Login />} />
              <Route path="/register" element={<Register />} />
              <Route path="/unauthorized" element={<Unauthorized />} />

              {/* Authenticated Protected Routes */}
              <Route
                path="/projects"
                element={
                  <ProtectedRoute>
                    <Projects />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/projects/:id"
                element={
                  <ProtectedRoute>
                    <ProjectDetail />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/projects/:id/dashboard"
                element={
                  <ProtectedRoute>
                    <ProjectDashboard />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/projects/:id/graph"
                element={
                  <ProtectedRoute>
                    <DependencyGraph />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/dashboard"
                element={
                  <ProtectedRoute>
                    <Dashboard />
                  </ProtectedRoute>
                }
              />

              {/* Role-Restricted Protected Route (PROJECT_MANAGER only) */}
              <Route
                path="/ai-builder"
                element={
                  <ProtectedRoute allowedRoles={['PROJECT_MANAGER']}>
                    <AiProjectBuilder />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/pm-console"
                element={
                  <ProtectedRoute allowedRoles={['PROJECT_MANAGER']}>
                    <PmConsole />
                  </ProtectedRoute>
                }
              />

              {/* Fallback */}
              <Route path="*" element={<Navigate to="/" replace />} />
            </Routes>
          </main>
        </div>
      </AuthProvider>
    </BrowserRouter>
  )
}

export default App
