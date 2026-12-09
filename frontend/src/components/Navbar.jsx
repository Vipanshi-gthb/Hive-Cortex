import React, { useState } from 'react'
import { Link, NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { LogOut, LayoutDashboard, Terminal, FolderKanban, Sparkles, Menu, X } from 'lucide-react'

const ROLE_STYLES = {
  PROJECT_MANAGER: {
    bg: 'bg-purple-500/15 border-purple-500/30 text-purple-300',
    dot: 'bg-purple-400',
    label: 'Project Manager',
  },
  DEVELOPER: {
    bg: 'bg-emerald-500/15 border-emerald-500/30 text-emerald-300',
    dot: 'bg-emerald-400',
    label: 'Developer',
  },
  STAKEHOLDER: {
    bg: 'bg-amber-500/15 border-amber-500/30 text-amber-300',
    dot: 'bg-amber-400',
    label: 'Stakeholder',
  },
}

export default function Navbar() {
  const { user, isAuthenticated, role, logout } = useAuth()
  const navigate = useNavigate()
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false)

  const handleLogout = () => {
    setMobileMenuOpen(false)
    logout()
    navigate('/login')
  }

  const roleStyle = role ? ROLE_STYLES[role] : null

  return (
    <nav className="sticky top-0 z-50 bg-slate-950/80 backdrop-blur-md border-b border-slate-800">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex items-center justify-between h-16">
          {/* Logo & Brand */}
          <div className="flex items-center gap-8">
            <Link to="/" className="flex items-center gap-2.5 group">
              <div className="w-9 h-9 rounded-xl bg-gradient-to-tr from-indigo-600 via-indigo-500 to-purple-500 flex items-center justify-center shadow-md shadow-indigo-500/20 group-hover:scale-105 transition-transform">
                <span className="text-white font-black text-lg tracking-wider">H</span>
              </div>
              <div className="flex flex-col">
                <span className="font-bold text-base tracking-tight text-white group-hover:text-indigo-300 transition-colors">
                  Hive<span className="text-indigo-400">Cortex</span>
                </span>
                <span className="text-[10px] text-slate-400 -mt-1 font-mono">intelligence OS</span>
              </div>
            </Link>

            {/* Navigation links */}
            <div className="hidden md:flex items-center gap-1 text-sm font-medium">
              <NavLink
                to="/"
                end
                className={({ isActive }) =>
                  `px-3 py-1.5 rounded-lg transition-colors ${
                    isActive
                      ? 'text-white bg-slate-800/80'
                      : 'text-slate-400 hover:text-slate-200 hover:bg-slate-900'
                  }`
                }
              >
                Overview
              </NavLink>

              {isAuthenticated && (
                <NavLink
                  to="/projects"
                  className={({ isActive }) =>
                    `px-3 py-1.5 rounded-lg transition-colors flex items-center gap-1.5 ${
                      isActive
                        ? 'text-white bg-slate-800/80'
                        : 'text-slate-400 hover:text-slate-200 hover:bg-slate-900'
                    }`
                  }
                >
                  <FolderKanban className="w-4 h-4" />
                  Projects
                </NavLink>
              )}

              {isAuthenticated && (
                <NavLink
                  to="/dashboard"
                  className={({ isActive }) =>
                    `px-3 py-1.5 rounded-lg transition-colors flex items-center gap-1.5 ${
                      isActive
                        ? 'text-white bg-slate-800/80'
                        : 'text-slate-400 hover:text-slate-200 hover:bg-slate-900'
                    }`
                  }
                >
                  <LayoutDashboard className="w-4 h-4" />
                  Dashboard
                </NavLink>
              )}

              {/* Role-gated Navigation: visible ONLY to PROJECT_MANAGER */}
              {isAuthenticated && role === 'PROJECT_MANAGER' && (
                <>
                  <NavLink
                    to="/ai-builder"
                    className={({ isActive }) =>
                      `px-3 py-1.5 rounded-lg transition-colors flex items-center gap-1.5 ${
                        isActive
                          ? 'text-indigo-300 bg-indigo-950/40 border border-indigo-500/30'
                          : 'text-indigo-400/80 hover:text-indigo-300 hover:bg-indigo-950/20'
                      }`
                    }
                  >
                    <Sparkles className="w-4 h-4" />
                    AI Builder
                  </NavLink>
                  <NavLink
                    to="/pm-console"
                    className={({ isActive }) =>
                      `px-3 py-1.5 rounded-lg transition-colors flex items-center gap-1.5 ${
                        isActive
                          ? 'text-purple-300 bg-purple-950/40 border border-purple-500/30'
                          : 'text-purple-400/80 hover:text-purple-300 hover:bg-purple-950/20'
                      }`
                    }
                  >
                    <Terminal className="w-4 h-4" />
                    PM Console
                  </NavLink>
                </>
              )}
            </div>
          </div>

          {/* Right side: Auth Controls */}
          <div className="flex items-center gap-3">
            {isAuthenticated && user ? (
              <div className="flex items-center gap-3">
                {/* Role pill badge */}
                {roleStyle && (
                  <div
                    className={`hidden sm:inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full border text-xs font-semibold ${roleStyle.bg}`}
                  >
                    <span className={`w-1.5 h-1.5 rounded-full ${roleStyle.dot}`} />
                    <span>{roleStyle.label}</span>
                  </div>
                )}

                {/* User chip */}
                <div className="flex items-center gap-2 px-3 py-1.5 rounded-xl bg-slate-900 border border-slate-800 text-xs">
                  <div className="w-6 h-6 rounded-lg bg-indigo-500/20 text-indigo-400 flex items-center justify-center font-bold">
                    {user.fullName ? user.fullName[0].toUpperCase() : 'U'}
                  </div>
                  <div className="hidden sm:block text-left">
                    <p className="font-semibold text-slate-200 leading-tight truncate max-w-[120px]">
                      {user.fullName}
                    </p>
                    <p className="text-[10px] text-slate-400 leading-none truncate max-w-[120px]">
                      {user.email}
                    </p>
                  </div>
                </div>

                {/* Logout Button */}
                <button
                  type="button"
                  onClick={handleLogout}
                  className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-slate-900 hover:bg-red-950/30 border border-slate-800 hover:border-red-500/30 text-slate-400 hover:text-red-400 text-xs font-semibold transition-all cursor-pointer"
                  title="Sign Out"
                >
                  <LogOut className="w-3.5 h-3.5" />
                  <span className="hidden sm:inline">Logout</span>
                </button>
              </div>
            ) : (
              <div className="flex items-center gap-2">
                <Link
                  to="/login"
                  className="px-3.5 py-1.5 rounded-lg text-xs font-semibold text-slate-300 hover:text-white hover:bg-slate-900 transition-colors"
                >
                  Sign In
                </Link>
                <Link
                  to="/register"
                  className="px-3.5 py-1.5 rounded-lg text-xs font-semibold text-white bg-gradient-to-r from-indigo-600 to-indigo-500 hover:from-indigo-500 hover:to-indigo-400 shadow-sm shadow-indigo-500/30 transition-all hover:scale-[1.02]"
                >
                  Register
                </Link>
              </div>
            )}

            {/* Mobile Menu Toggle */}
            <button
              type="button"
              onClick={() => setMobileMenuOpen((prev) => !prev)}
              aria-label="Toggle navigation menu"
              aria-expanded={mobileMenuOpen}
              className="md:hidden p-2 rounded-lg bg-slate-900 border border-slate-800 text-slate-300 hover:text-white cursor-pointer"
            >
              {mobileMenuOpen ? <X className="w-5 h-5" aria-hidden="true" /> : <Menu className="w-5 h-5" aria-hidden="true" />}
            </button>
          </div>
        </div>

        {/* Mobile Drawer Navigation */}
        {mobileMenuOpen && (
          <div className="md:hidden py-3 border-t border-slate-800 space-y-1 text-sm font-medium">
            <NavLink
              to="/"
              end
              onClick={() => setMobileMenuOpen(false)}
              className={({ isActive }) =>
                `block px-3 py-2 rounded-lg ${isActive ? 'bg-slate-800 text-white' : 'text-slate-300 hover:bg-slate-900'}`
              }
            >
              Overview
            </NavLink>
            {isAuthenticated && (
              <>
                <NavLink
                  to="/projects"
                  onClick={() => setMobileMenuOpen(false)}
                  className={({ isActive }) =>
                    `flex items-center gap-2 px-3 py-2 rounded-lg ${isActive ? 'bg-slate-800 text-white' : 'text-slate-300 hover:bg-slate-900'}`
                  }
                >
                  <FolderKanban className="w-4 h-4" aria-hidden="true" /> Projects
                </NavLink>
                <NavLink
                  to="/dashboard"
                  onClick={() => setMobileMenuOpen(false)}
                  className={({ isActive }) =>
                    `flex items-center gap-2 px-3 py-2 rounded-lg ${isActive ? 'bg-slate-800 text-white' : 'text-slate-300 hover:bg-slate-900'}`
                  }
                >
                  <LayoutDashboard className="w-4 h-4" aria-hidden="true" /> Dashboard
                </NavLink>
              </>
            )}
            {isAuthenticated && role === 'PROJECT_MANAGER' && (
              <>
                <NavLink
                  to="/ai-builder"
                  onClick={() => setMobileMenuOpen(false)}
                  className={({ isActive }) =>
                    `flex items-center gap-2 px-3 py-2 rounded-lg ${isActive ? 'bg-indigo-950/50 text-indigo-300' : 'text-indigo-300 hover:bg-slate-900'}`
                  }
                >
                  <Sparkles className="w-4 h-4" aria-hidden="true" /> AI Builder
                </NavLink>
                <NavLink
                  to="/pm-console"
                  onClick={() => setMobileMenuOpen(false)}
                  className={({ isActive }) =>
                    `flex items-center gap-2 px-3 py-2 rounded-lg ${isActive ? 'bg-purple-950/50 text-purple-300' : 'text-purple-300 hover:bg-slate-900'}`
                  }
                >
                  <Terminal className="w-4 h-4" aria-hidden="true" /> PM Console
                </NavLink>
              </>
            )}
          </div>
        )}
      </div>
    </nav>
  )
}
