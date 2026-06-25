import React, { useState } from 'react';
import { ShieldAlert, Users, Database, FileSpreadsheet, Lock } from 'lucide-react';

interface RefRange {
  id: number;
  testName: string;
  minValue: number;
  maxValue: number;
  unit: string;
  gender: string;
  minAge: number;
  maxAge: number;
}

export const AdminPage: React.FC = () => {
  const [activeTab, setActiveTab] = useState<'ranges' | 'users'>('ranges');

  // Hardcoded users list to mock user management safely
  const users = [
    { id: 1, username: 'admin', email: 'admin@healthreport.com', role: 'ROLE_ADMIN', status: 'ACTIVE' },
    { id: 2, username: 'user', email: 'user@healthreport.com', role: 'ROLE_USER', status: 'ACTIVE' }
  ];

  // Static list of reference ranges matching the DB seed
  const refRanges: RefRange[] = [
    { id: 1, testName: 'Hemoglobin', minValue: 13.8, maxValue: 17.2, unit: 'g/dL', gender: 'MALE', minAge: 0, maxAge: 150 },
    { id: 2, testName: 'Hemoglobin', minValue: 12.1, maxValue: 15.1, unit: 'g/dL', gender: 'FEMALE', minAge: 0, maxAge: 150 },
    { id: 3, testName: 'Ferritin', minValue: 20.0, maxValue: 300.0, unit: 'ng/mL', gender: 'MALE', minAge: 0, maxAge: 150 },
    { id: 4, testName: 'Ferritin', minValue: 15.0, maxValue: 150.0, unit: 'ng/mL', gender: 'FEMALE', minAge: 0, maxAge: 150 },
    { id: 5, testName: 'TSH', minValue: 0.4, maxValue: 4.0, unit: 'mIU/L', gender: 'ALL', minAge: 0, maxAge: 150 },
    { id: 6, testName: 'Vitamin D', minValue: 30.0, maxValue: 100.0, unit: 'ng/mL', gender: 'ALL', minAge: 0, maxAge: 150 },
    { id: 7, testName: 'Glucose', minValue: 70.0, maxValue: 100.0, unit: 'mg/dL', gender: 'ALL', minAge: 0, maxAge: 150 },
    { id: 8, testName: 'HbA1c', minValue: 4.0, maxValue: 5.6, unit: '%', gender: 'ALL', minAge: 0, maxAge: 150 }
  ];

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8 space-y-8">
      
      {/* Header */}
      <div className="flex items-center space-x-3">
        <div className="h-10 w-10 rounded-xl bg-red-100 dark:bg-red-950/20 text-red-650 flex items-center justify-center">
          <ShieldAlert className="h-6 w-6" />
        </div>
        <div>
          <h1 className="text-3xl font-extrabold text-slate-900 dark:text-slate-100">Admin Control Panel</h1>
          <p className="text-sm text-slate-550 dark:text-slate-400">System maintenance and reference data checks.</p>
        </div>
      </div>

      {/* Tabs */}
      <div className="flex border-b border-slate-200 dark:border-slate-855 space-x-6">
        <button
          onClick={() => setActiveTab('ranges')}
          className={`py-2 px-1 text-sm font-semibold border-b-2 transition flex items-center space-x-2 ${
            activeTab === 'ranges' 
              ? 'border-red-500 text-red-600 dark:text-red-400 dark:border-red-400' 
              : 'border-transparent text-slate-500 hover:text-slate-750 dark:text-slate-400'
          }`}
        >
          <Database className="h-4 w-4" />
          <span>Biomarker Ranges ({refRanges.length})</span>
        </button>
        <button
          onClick={() => setActiveTab('users')}
          className={`py-2 px-1 text-sm font-semibold border-b-2 transition flex items-center space-x-2 ${
            activeTab === 'users' 
              ? 'border-red-500 text-red-600 dark:text-red-400 dark:border-red-400' 
              : 'border-transparent text-slate-500 hover:text-slate-750 dark:text-slate-400'
          }`}
        >
          <Users className="h-4 w-4" />
          <span>User Profiles ({users.length})</span>
        </button>
      </div>

      {/* Tables */}
      <div className="glass rounded-2xl p-6 shadow-sm">
        
        {activeTab === 'ranges' && (
          <div className="space-y-4">
            <h3 className="text-lg font-bold text-slate-850 dark:text-slate-150 flex items-center gap-2">
              <FileSpreadsheet className="h-5 w-5 text-slate-400" />
              Medical Reference Ranges
            </h3>
            
            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs border-collapse">
                <thead>
                  <tr className="border-b border-slate-200 dark:border-slate-800 text-slate-450 uppercase font-bold">
                    <th className="pb-3">Test Name</th>
                    <th className="pb-3">Lower Bound</th>
                    <th className="pb-3">Upper Bound</th>
                    <th className="pb-3">Unit</th>
                    <th className="pb-3">Demographics</th>
                    <th className="pb-3 text-right">Age Group</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100 dark:divide-slate-850 text-slate-650 dark:text-slate-350">
                  {refRanges.map((range) => (
                    <tr key={range.id} className="hover:bg-slate-50/50 dark:hover:bg-slate-900/10">
                      <td className="py-3 font-bold text-slate-800 dark:text-slate-200">{range.testName}</td>
                      <td className="py-3">{range.minValue}</td>
                      <td className="py-3">{range.maxValue}</td>
                      <td className="py-3 font-semibold">{range.unit}</td>
                      <td className="py-3">
                        <span className={`px-2 py-0.5 rounded-full text-[10px] font-bold ${
                          range.gender === 'ALL' ? 'bg-slate-100 text-slate-600' : 'bg-primary-50 text-primary-750'
                        }`}>
                          {range.gender}
                        </span>
                      </td>
                      <td className="py-3 text-right">{range.minAge} - {range.maxAge} yrs</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {activeTab === 'users' && (
          <div className="space-y-4">
            <h3 className="text-lg font-bold text-slate-855 dark:text-slate-155 flex items-center gap-2">
              <Lock className="h-5 w-5 text-slate-400" />
              Registered Accounts
            </h3>
            
            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs border-collapse">
                <thead>
                  <tr className="border-b border-slate-200 dark:border-slate-855 text-slate-450 uppercase font-bold">
                    <th className="pb-3">Username</th>
                    <th className="pb-3">Email Address</th>
                    <th className="pb-3">Security Role</th>
                    <th className="pb-3 text-right">Account Status</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100 dark:divide-slate-850 text-slate-650 dark:text-slate-350">
                  {users.map((u) => (
                    <tr key={u.id} className="hover:bg-slate-50/50 dark:hover:bg-slate-900/10">
                      <td className="py-3 font-bold text-slate-800 dark:text-slate-200">{u.username}</td>
                      <td className="py-3">{u.email}</td>
                      <td className="py-3">
                        <span className={`text-[10px] font-bold uppercase ${
                          u.role === 'ROLE_ADMIN' ? 'text-red-500' : 'text-slate-450'
                        }`}>
                          {u.role}
                        </span>
                      </td>
                      <td className="py-3 text-right">
                        <span className="inline-flex items-center space-x-1 text-emerald-600 font-bold">
                          <span className="h-2 w-2 rounded-full bg-emerald-500"></span>
                          <span>{u.status}</span>
                        </span>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

      </div>

    </div>
  );
};
export default AdminPage;
