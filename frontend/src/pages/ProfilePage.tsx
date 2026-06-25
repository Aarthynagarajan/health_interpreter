import React, { useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { User, Mail, ShieldAlert, CheckCircle } from 'lucide-react';

export const ProfilePage: React.FC = () => {
  const { user } = useAuth();
  const [success, setSuccess] = useState(false);
  const [darkMode, setDarkMode] = useState(() => {
    return localStorage.getItem('theme') === 'dark';
  });

  const handleThemeChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const isDark = e.target.checked;
    setDarkMode(isDark);
    if (isDark) {
      document.documentElement.classList.add('dark');
      localStorage.setItem('theme', 'dark');
    } else {
      document.documentElement.classList.remove('dark');
      localStorage.setItem('theme', 'light');
    }
    setSuccess(true);
    setTimeout(() => setSuccess(false), 2000);
  };

  return (
    <div className="mx-auto max-w-3xl px-4 py-8 sm:px-6 lg:px-8 space-y-8">
      
      <div>
        <h1 className="text-3xl font-extrabold text-slate-900 dark:text-slate-100">Account Settings</h1>
        <p className="text-sm text-slate-500 dark:text-slate-400">Manage your user profile preferences.</p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        
        {/* Navigation Sidebar (Visual mock) */}
        <div className="space-y-1">
          <button className="w-full text-left rounded-lg bg-primary-50 dark:bg-primary-950/20 text-primary-700 dark:text-primary-400 px-4 py-2 text-sm font-semibold">
            Profile Info
          </button>
          <button className="w-full text-left text-slate-550 dark:text-slate-400 px-4 py-2 text-sm font-semibold hover:bg-slate-100 dark:hover:bg-slate-900 rounded-lg">
            Security & Login
          </button>
        </div>

        {/* Details Form Card */}
        <div className="md:col-span-2 glass rounded-2xl p-6 shadow-sm space-y-6">
          <h2 className="text-xl font-bold text-slate-800 dark:text-slate-150 border-b border-slate-100 dark:border-slate-850 pb-3">
            Profile details
          </h2>

          <div className="space-y-4">
            
            {/* Username */}
            <div>
              <label className="block text-xs font-bold uppercase tracking-wider text-slate-400 mb-1.5">Username</label>
              <div className="flex items-center space-x-2 rounded-lg border border-slate-200 dark:border-slate-800 bg-slate-50 dark:bg-slate-950 px-3.5 py-2.5 text-sm text-slate-700 dark:text-slate-300">
                <User className="h-4 w-4 text-slate-400" />
                <span>{user?.username}</span>
              </div>
            </div>

            {/* Email */}
            <div>
              <label className="block text-xs font-bold uppercase tracking-wider text-slate-400 mb-1.5">Email Address</label>
              <div className="flex items-center space-x-2 rounded-lg border border-slate-200 dark:border-slate-800 bg-slate-50 dark:bg-slate-950 px-3.5 py-2.5 text-sm text-slate-700 dark:text-slate-300">
                <Mail className="h-4 w-4 text-slate-400" />
                <span>{user?.email}</span>
              </div>
            </div>

            {/* Role */}
            <div>
              <label className="block text-xs font-bold uppercase tracking-wider text-slate-400 mb-1.5">Security Level</label>
              <div className="flex items-center space-x-2 rounded-lg border border-slate-200 dark:border-slate-800 bg-slate-50 dark:bg-slate-950 px-3.5 py-2.5 text-sm text-slate-750 dark:text-slate-300">
                <ShieldAlert className="h-4 w-4 text-slate-400" />
                <span className="font-semibold text-xs tracking-wider uppercase text-primary-600 dark:text-primary-400">
                  {user?.role === 'ROLE_ADMIN' ? 'Administrator' : 'Standard User'}
                </span>
              </div>
            </div>

            {/* Dark Mode Toggle */}
            <div className="pt-4 border-t border-slate-100 dark:border-slate-850 flex justify-between items-center">
              <div>
                <h4 className="text-sm font-bold text-slate-800 dark:text-slate-205">Dark Mode</h4>
                <p className="text-xs text-slate-455">Toggle dark and light visual layout themes.</p>
              </div>
              <label className="relative inline-flex items-center cursor-pointer">
                <input 
                  type="checkbox" 
                  checked={darkMode} 
                  onChange={handleThemeChange} 
                  className="sr-only peer" 
                />
                <div className="w-11 h-6 bg-slate-200 peer-focus:outline-none rounded-full peer dark:bg-slate-800 peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-slate-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all dark:border-slate-650 peer-checked:bg-primary-600"></div>
              </label>
            </div>

          </div>

          {/* Success Banner */}
          {success && (
            <div className="flex items-center space-x-1.5 text-xs text-emerald-600 dark:text-emerald-450 bg-emerald-50/50 dark:bg-emerald-950/20 border border-emerald-200/50 p-2.5 rounded-lg">
              <CheckCircle className="h-4 w-4" />
              <span>Theme setting updated successfully.</span>
            </div>
          )}

        </div>

      </div>

    </div>
  );
};
export default ProfilePage;
