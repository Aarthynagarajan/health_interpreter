import React from 'react';
import { Link } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import api from '../services/api';
import { 
  FileText, Activity, AlertTriangle, ArrowUpRight, Plus, 
  Trash2, Calendar, FileCheck, ArrowRight, ShieldAlert
} from 'lucide-react';

interface DashboardSummary {
  totalReports: number;
  abnormalResultsCount: number;
  patternsCount: number;
  questionsCount: number;
  averageHealthScore: number;
}

interface ReportItem {
  id: number;
  fileName: string;
  fileSize: number;
  fileType: string;
  status: string;
  healthScore: number;
  createdAt: string;
}

export const DashboardPage: React.FC = () => {
  const queryClient = useQueryClient();

  // Fetch Dashboard Stats
  const { data: stats, isLoading: isStatsLoading } = useQuery<DashboardSummary>({
    queryKey: ['dashboardStats'],
    queryFn: async () => {
      const res = await api.get('/reports/dashboard');
      return res.data;
    }
  });

  // Fetch Reports list
  const { data: reports, isLoading: isReportsLoading } = useQuery<ReportItem[]>({
    queryKey: ['reports'],
    queryFn: async () => {
      const res = await api.get('/reports');
      return res.data;
    }
  });

  // Delete report mutation
  const deleteMutation = useMutation({
    mutationFn: async (id: number) => {
      await api.delete(`/reports/${id}`);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['reports'] });
      queryClient.invalidateQueries({ queryKey: ['dashboardStats'] });
    }
  });

  const getScoreColor = (score: number) => {
    if (score >= 90) return 'text-emerald-500 border-emerald-500';
    if (score >= 75) return 'text-amber-500 border-amber-500';
    return 'text-red-500 border-red-500';
  };

  const getSeverityBadge = (status: string) => {
    switch (status) {
      case 'ANALYZED':
        return <span className="rounded-full bg-emerald-50 px-2.5 py-0.5 text-xs font-semibold text-emerald-700 dark:bg-emerald-950/20 dark:text-emerald-400">Analyzed</span>;
      case 'PARSED':
        return <span className="rounded-full bg-blue-50 px-2.5 py-0.5 text-xs font-semibold text-blue-700 dark:bg-blue-950/20 dark:text-blue-400">Parsed</span>;
      case 'FAILED':
        return <span className="rounded-full bg-red-50 px-2.5 py-0.5 text-xs font-semibold text-red-700 dark:bg-red-950/20 dark:text-red-400">Failed</span>;
      default:
        return <span className="rounded-full bg-amber-50 px-2.5 py-0.5 text-xs font-semibold text-amber-700 dark:bg-amber-950/20 dark:text-amber-400">Processing</span>;
    }
  };

  if (isStatsLoading || isReportsLoading) {
    return (
      <div className="mx-auto max-w-7xl px-4 py-12 sm:px-6 lg:px-8 space-y-6">
        <div className="h-8 w-48 rounded bg-slate-200 dark:bg-slate-800 animate-pulse"></div>
        <div className="grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-4">
          {[...Array(4)].map((_, i) => (
            <div key={i} className="h-32 rounded-xl bg-slate-200 dark:bg-slate-800 animate-pulse"></div>
          ))}
        </div>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8 space-y-8">
      
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
        <div>
          <h1 className="text-3xl font-extrabold text-slate-900 dark:text-slate-100">Health Dashboard</h1>
          <p className="text-sm text-slate-500 dark:text-slate-400">
            Track and review your laboratory findings over time.
          </p>
        </div>
        <Link
          to="/upload"
          className="flex items-center space-x-1.5 rounded-xl bg-primary-600 px-4 py-2.5 text-sm font-bold text-white shadow-md hover:bg-primary-700 transition"
        >
          <Plus className="h-4.5 w-4.5" />
          <span>Upload Lab Report</span>
        </Link>
      </div>

      {/* Stats Widgets */}
      <div className="grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-4">
        
        {/* Total Reports */}
        <div className="glass rounded-2xl p-6 shadow-sm flex justify-between items-center">
          <div className="space-y-1">
            <span className="text-xs font-bold text-slate-500 dark:text-slate-400 uppercase tracking-wider">Total Reports</span>
            <div className="text-3xl font-extrabold text-slate-800 dark:text-slate-150">{stats?.totalReports || 0}</div>
          </div>
          <div className="h-12 w-12 rounded-xl bg-primary-50 flex items-center justify-center text-primary-600 dark:bg-primary-950/20 dark:text-primary-400">
            <FileText className="h-6 w-6" />
          </div>
        </div>

        {/* Health Score */}
        <div className="glass rounded-2xl p-6 shadow-sm flex justify-between items-center">
          <div className="space-y-1">
            <span className="text-xs font-bold text-slate-500 dark:text-slate-400 uppercase tracking-wider">Average Health Score</span>
            <div className="text-3xl font-extrabold text-slate-800 dark:text-slate-150">{stats?.averageHealthScore || 100} / 100</div>
          </div>
          <div className="h-12 w-12 rounded-xl bg-emerald-50 flex items-center justify-center text-emerald-600 dark:bg-emerald-950/20 dark:text-emerald-400">
            <FileCheck className="h-6 w-6" />
          </div>
        </div>

        {/* Abnormal Results */}
        <div className="glass rounded-2xl p-6 shadow-sm flex justify-between items-center">
          <div className="space-y-1">
            <span className="text-xs font-bold text-slate-500 dark:text-slate-400 uppercase tracking-wider">Abnormal Results</span>
            <div className="text-3xl font-extrabold text-slate-850 dark:text-slate-150">{stats?.abnormalResultsCount || 0}</div>
          </div>
          <div className="h-12 w-12 rounded-xl bg-amber-50 flex items-center justify-center text-amber-600 dark:bg-amber-950/20 dark:text-amber-400">
            <AlertTriangle className="h-6 w-6" />
          </div>
        </div>

        {/* Detected Patterns */}
        <div className="glass rounded-2xl p-6 shadow-sm flex justify-between items-center">
          <div className="space-y-1">
            <span className="text-xs font-bold text-slate-500 dark:text-slate-400 uppercase tracking-wider">Health Patterns</span>
            <div className="text-3xl font-extrabold text-slate-850 dark:text-slate-150">{stats?.patternsCount || 0}</div>
          </div>
          <div className="h-12 w-12 rounded-xl bg-accent-50 flex items-center justify-center text-accent-600 dark:bg-accent-950/20 dark:text-accent-400">
            <Activity className="h-6 w-6" />
          </div>
        </div>

      </div>

      {/* Main Grid: Recent Reports and Medical Notice */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        
        {/* Reports List Card */}
        <div className="lg:col-span-2 glass rounded-2xl p-6 shadow-sm space-y-4">
          <h2 className="text-xl font-bold text-slate-800 dark:text-slate-150 flex items-center gap-2">
            <FileText className="h-5 w-5 text-slate-455" />
            Recent Analyses
          </h2>

          {!reports || reports.length === 0 ? (
            <div className="border border-dashed border-slate-200 dark:border-slate-800 rounded-xl p-12 text-center space-y-4">
              <FileText className="h-12 w-12 text-slate-350 mx-auto" />
              <div>
                <p className="font-bold text-slate-700 dark:text-slate-300">No reports analyzed yet</p>
                <p className="text-xs text-slate-400">Upload your first blood test to view interpretations.</p>
              </div>
              <Link
                to="/upload"
                className="inline-flex items-center space-x-1 rounded-lg bg-primary-100 hover:bg-primary-200 text-primary-750 px-4 py-2 text-xs font-bold transition"
              >
                <span>Upload Report</span>
                <ArrowRight className="h-3.5 w-3.5" />
              </Link>
            </div>
          ) : (
            <div className="divide-y divide-slate-100 dark:divide-slate-800">
              {reports.map((report) => (
                <div key={report.id} className="flex justify-between items-center py-4 first:pt-0 last:pb-0 hover:bg-slate-50/50 dark:hover:bg-slate-900/10 px-2 rounded-xl transition">
                  <div className="flex items-center space-x-3">
                    <div className={`flex h-10 w-10 items-center justify-center rounded-full border-2 ${getScoreColor(report.healthScore)} bg-white dark:bg-slate-950 font-bold text-xs`}>
                      {report.healthScore}
                    </div>
                    <div>
                      <p className="font-bold text-sm text-slate-800 dark:text-slate-200 max-w-[200px] sm:max-w-md truncate">
                        {report.fileName}
                      </p>
                      <div className="flex items-center space-x-2 text-xs text-slate-400 mt-0.5">
                        <span className="flex items-center gap-1">
                          <Calendar className="h-3.5 w-3.5" />
                          {new Date(report.createdAt).toLocaleDateString()}
                        </span>
                        <span>•</span>
                        <span>{(report.fileSize / 1024 / 1024).toFixed(2)} MB</span>
                        <span>•</span>
                        {getSeverityBadge(report.status)}
                      </div>
                    </div>
                  </div>

                  <div className="flex items-center space-x-2">
                    {report.status === 'ANALYZED' && (
                      <Link
                        to={`/reports/${report.id}`}
                        className="p-2 rounded-lg hover:bg-slate-100 dark:hover:bg-slate-900 text-slate-500 hover:text-primary-600 dark:text-slate-400 transition"
                        title="View Interpretation"
                      >
                        <ArrowUpRight className="h-5 w-5" />
                      </Link>
                    )}
                    <button
                      onClick={() => {
                        if (confirm('Delete this report?')) deleteMutation.mutate(report.id);
                      }}
                      disabled={deleteMutation.isPending}
                      className="p-2 rounded-lg hover:bg-red-50 dark:hover:bg-red-950/20 text-slate-500 hover:text-red-600 dark:text-slate-400 transition"
                      title="Delete Report"
                    >
                      <Trash2 className="h-5 w-5" />
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Informative Side Card */}
        <div className="glass rounded-2xl p-6 shadow-sm bg-gradient-to-br from-primary-50/50 to-accent-50/20 border border-primary-100/50 dark:from-primary-950/10 dark:to-accent-950/5 dark:border-slate-800 space-y-4">
          <h3 className="text-lg font-bold text-slate-800 dark:text-slate-150 flex items-center gap-2">
            <ShieldAlert className="h-5 w-5 text-primary-600 dark:text-primary-400" />
            AI Interpretations
          </h3>
          <p className="text-xs text-slate-550 dark:text-slate-400 leading-relaxed">
            Our platform evaluates common diagnostic values like Ferritin, Hemoglobin, Glucose, and TSH, highlighting abnormal deviations. 
          </p>
          <div className="space-y-3">
            <div className="flex items-start gap-2">
              <span className="flex h-5 w-5 items-center justify-center rounded-full bg-primary-100 text-primary-750 dark:bg-primary-900 text-xs font-bold flex-shrink-0 mt-0.5">1</span>
              <p className="text-xs text-slate-550 dark:text-slate-400">PDFs are parsed securely in the cloud and scanned for specific clinical ranges.</p>
            </div>
            <div className="flex items-start gap-2">
              <span className="flex h-5 w-5 items-center justify-center rounded-full bg-primary-100 text-primary-750 dark:bg-primary-900 text-xs font-bold flex-shrink-0 mt-0.5">2</span>
              <p className="text-xs text-slate-550 dark:text-slate-400">Multi-point anomalies are classified into patterns (e.g. Iron Deficiencies, Glycemic stress).</p>
            </div>
            <div className="flex items-start gap-2">
              <span className="flex h-5 w-5 items-center justify-center rounded-full bg-primary-100 text-primary-750 dark:bg-primary-900 text-xs font-bold flex-shrink-0 mt-0.5">3</span>
              <p className="text-xs text-slate-550 dark:text-slate-400">Actionable discussable prompts are summarized for your doctor appointments.</p>
            </div>
          </div>
        </div>

      </div>

    </div>
  );
};
export default DashboardPage;
