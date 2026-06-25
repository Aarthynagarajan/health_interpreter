import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { Menu, X, Sun, Moon, Activity, LogOut, User as UserIcon, ShieldAlert } from 'lucide-react';

export const Navbar: React.FC = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [isOpen, setIsOpen] = useState(false);
  const [darkMode, setDarkMode] = useState(() => {
    return localStorage.getItem('theme') === 'dark' || 
      (!localStorage.getItem('theme') && window.matchMedia('(prefers-color-scheme: dark)').matches);
  });

  useEffect(() => {
    if (darkMode) {
      document.documentElement.classList.add('dark');
      localStorage.setItem('theme', 'dark');
    } else {
      document.documentElement.classList.remove('dark');
      localStorage.setItem('theme', 'light');
    }
  }, [darkMode]);

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  return (
    <nav className="glass sticky top-0 z-50 w-full border-b border-slate-200/50 bg-white/70 dark:border-slate-800/50 dark:bg-slate-950/70">
      <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
        <div className="flex h-16 justify-between items-center">
          {/* Logo */}
          <Link to="/" className="flex items-center space-x-2 text-primary-600 dark:text-primary-400">
            <Activity className="h-6 w-6 stroke-[2.5]" />
            <span className="font-extrabold text-xl tracking-tight bg-gradient-to-r from-primary-600 to-accent-500 bg-clip-text text-transparent">
              HealthVerify
            </span>
          </Link>

          {/* Desktop Navigation */}
          <div className="hidden md:flex items-center space-x-6">
            {user && (
              <>
                <Link to="/dashboard" className="text-sm font-semibold text-slate-600 hover:text-primary-650 dark:text-slate-350 dark:hover:text-primary-400">
                  Dashboard
                </Link>
                <Link to="/upload" className="text-sm font-semibold text-slate-600 hover:text-primary-650 dark:text-slate-350 dark:hover:text-primary-400">
                  Analyze Report
                </Link>
                <Link to="/history" className="text-sm font-semibold text-slate-600 hover:text-primary-650 dark:text-slate-350 dark:hover:text-primary-400">
                  History
                </Link>
                {user.role === 'ROLE_ADMIN' && (
                  <Link to="/admin" className="flex items-center space-x-1 text-sm font-semibold text-red-500 hover:text-red-600 dark:text-red-400">
                    <ShieldAlert className="h-4 w-4" />
                    <span>Admin</span>
                  </Link>
                )}
              </>
            )}
            
            {/* Theme Toggle */}
            <button
              onClick={() => setDarkMode(!darkMode)}
              className="rounded-full p-2 text-slate-500 hover:bg-slate-100 dark:text-slate-400 dark:hover:bg-slate-900"
              aria-label="Toggle theme"
            >
              {darkMode ? <Sun className="h-5 w-5" /> : <Moon className="h-5 w-5" />}
            </button>

            {user ? (
              <div className="flex items-center space-x-4 border-l border-slate-200 pl-4 dark:border-slate-800">
                <Link to="/profile" className="flex items-center space-x-2 text-sm text-slate-700 dark:text-slate-300">
                  <div className="flex h-8 w-8 items-center justify-center rounded-full bg-primary-100 dark:bg-primary-900 text-primary-700 dark:text-primary-300">
                    <UserIcon className="h-4 w-4" />
                  </div>
                  <span className="font-medium hidden lg:inline">{user.username}</span>
                </Link>
                <button
                  onClick={handleLogout}
                  className="rounded-md bg-slate-100 px-3 py-1.5 text-xs font-semibold text-slate-700 hover:bg-red-50 hover:text-red-600 dark:bg-slate-900 dark:text-slate-300 dark:hover:bg-red-950/30"
                >
                  <LogOut className="h-3.5 w-3.5 inline mr-1" />
                  Logout
                </button>
              </div>
            ) : (
              <div className="flex items-center space-x-4 pl-4 border-l border-slate-200 dark:border-slate-800">
                <Link to="/login" className="text-sm font-semibold text-slate-700 hover:text-primary-600 dark:text-slate-300 dark:hover:text-primary-400">
                  Log in
                </Link>
                <Link
                  to="/register"
                  className="rounded-lg bg-gradient-to-r from-primary-600 to-accent-600 px-4 py-2 text-sm font-semibold text-white shadow-md shadow-primary-500/20 hover:opacity-95"
                >
                  Sign up
                </Link>
              </div>
            )}
          </div>

          {/* Mobile Menu Button */}
          <div className="flex items-center space-x-4 md:hidden">
            <button
              onClick={() => setDarkMode(!darkMode)}
              className="rounded-full p-2 text-slate-500 hover:bg-slate-100 dark:text-slate-400 dark:hover:bg-slate-900"
            >
              {darkMode ? <Sun className="h-5 w-5" /> : <Moon className="h-5 w-5" />}
            </button>
            <button
              onClick={() => setIsOpen(!isOpen)}
              className="text-slate-500 hover:text-slate-650 dark:text-slate-400"
            >
              {isOpen ? <X className="h-6 w-6" /> : <Menu className="h-6 w-6" />}
            </button>
          </div>
        </div>
      </div>

      {/* Mobile Menu Panel */}
      {isOpen && (
        <div className="md:hidden glass border-t border-slate-200/50 bg-white dark:border-slate-800/50 dark:bg-slate-950 px-4 py-3 space-y-3">
          {user ? (
            <>
              <Link
                to="/dashboard"
                onClick={() => setIsOpen(false)}
                className="block text-base font-semibold text-slate-700 dark:text-slate-300 py-1"
              >
                Dashboard
              </Link>
              <Link
                to="/upload"
                onClick={() => setIsOpen(false)}
                className="block text-base font-semibold text-slate-700 dark:text-slate-300 py-1"
              >
                Analyze Report
              </Link>
              <Link
                to="/history"
                onClick={() => setIsOpen(false)}
                className="block text-base font-semibold text-slate-700 dark:text-slate-300 py-1"
              >
                History
              </Link>
              <Link
                to="/profile"
                onClick={() => setIsOpen(false)}
                className="block text-base font-semibold text-slate-700 dark:text-slate-300 py-1"
              >
                Profile Settings
              </Link>
              {user.role === 'ROLE_ADMIN' && (
                <Link
                  to="/admin"
                  onClick={() => setIsOpen(false)}
                  className="block text-base font-semibold text-red-500 py-1"
                >
                  Admin Panel
                </Link>
              )}
              <div className="pt-2 border-t border-slate-200 dark:border-slate-800 flex justify-between items-center">
                <span className="text-sm font-semibold text-slate-500 dark:text-slate-400">{user.username}</span>
                <button
                  onClick={() => {
                    setIsOpen(false);
                    handleLogout();
                  }}
                  className="flex items-center space-x-1 text-sm font-semibold text-red-500"
                >
                  <LogOut className="h-4 w-4" />
                  <span>Logout</span>
                </button>
              </div>
            </>
          ) : (
            <div className="grid grid-cols-2 gap-4 py-2 border-t border-slate-200 dark:border-slate-800">
              <Link
                to="/login"
                onClick={() => setIsOpen(false)}
                className="flex items-center justify-center rounded-lg border border-slate-200 dark:border-slate-800 py-2.5 text-center text-sm font-semibold text-slate-700 dark:text-slate-300"
              >
                Log in
              </Link>
              <Link
                to="/register"
                onClick={() => setIsOpen(false)}
                className="flex items-center justify-center rounded-lg bg-gradient-to-r from-primary-600 to-accent-600 py-2.5 text-center text-sm font-semibold text-white shadow-md shadow-primary-500/10"
              >
                Sign up
              </Link>
            </div>
          )}
        </div>
      )}
    </nav>
  );
};
