import React from 'react';
import { Link } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import api from '../services/api';
import { FileText, Calendar, Trash2, ArrowUpRight } from 'lucide-react';

interface ReportItem {
  id: number;
  fileName: string;
  fileSize: number;
  fileType: string;
  status: string;
  healthScore: number;
  createdAt: string;
}

export const HistoryPage: React.FC = () => {
  const queryClient = useQueryClient();

  // Fetch Reports list
  const { data: reports, isLoading } = useQuery<ReportItem[]>({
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
    }
  });

  if (isLoading) {
    return (
      <div className="mx-auto max-w-7xl px-4 py-12 sm:px-6 lg:px-8 space-y-4 animate-pulse">
        <div className="h-8 w-48 bg-slate-200 dark:bg-slate-800 rounded"></div>
        <div className="space-y-3">
          {[...Array(3)].map((_, i) => (
            <div key={i} className="h-20 bg-slate-200 dark:bg-slate-800 rounded-xl"></div>
          ))}
        </div>
      </div>
    );
  }

  const getScoreColor = (score: number) => {
    if (score >= 90) return 'bg-emerald-100 text-emerald-700 dark:bg-emerald-950/30 dark:text-emerald-400';
    if (score >= 75) return 'bg-amber-100 text-amber-700 dark:bg-amber-950/30 dark:text-amber-400';
    return 'bg-red-100 text-red-700 dark:bg-red-950/30 dark:text-red-400';
  };

  return (
    <div className="mx-auto max-w-5xl px-4 py-8 sm:px-6 lg:px-8 space-y-8">
      
      <div>
        <h1 className="text-3xl font-extrabold text-slate-900 dark:text-slate-100">Report History</h1>
        <p className="text-sm text-slate-500 dark:text-slate-400">View and manage all uploaded documents.</p>
      </div>

      <div className="glass rounded-2xl p-6 shadow-sm space-y-4">
        
        {!reports || reports.length === 0 ? (
          <div className="text-center py-16 space-y-4">
            <FileText className="h-16 w-16 text-slate-300 mx-auto" />
            <div>
              <p className="font-bold text-slate-700 dark:text-slate-350">No analysis history</p>
              <p className="text-xs text-slate-400">Your uploaded reports will be stored here.</p>
            </div>
            <Link
              to="/upload"
              className="inline-flex items-center space-x-1.5 rounded-lg bg-primary-600 px-4 py-2 text-xs font-bold text-white transition hover:bg-primary-750"
            >
              Upload Report
            </Link>
          </div>
        ) : (
          <div className="overflow-hidden border border-slate-150 dark:border-slate-850 rounded-xl divide-y divide-slate-150 dark:divide-slate-850">
            {reports.map((report) => (
              <div key={report.id} className="flex flex-col sm:flex-row justify-between items-start sm:items-center p-4 gap-4 bg-white/30 dark:bg-slate-900/10 hover:bg-slate-50/50 dark:hover:bg-slate-900/20 transition">
                
                <div className="flex items-start space-x-3">
                  <div className="h-10 w-10 rounded-lg bg-slate-100 dark:bg-slate-900 flex items-center justify-center text-slate-500 flex-shrink-0">
                    <FileText className="h-5 w-5" />
                  </div>
                  <div>
                    <h3 className="font-extrabold text-sm text-slate-855 dark:text-slate-200 break-all">{report.fileName}</h3>
                    <div className="flex flex-wrap items-center gap-x-3 gap-y-1 text-xs text-slate-400 mt-1">
                      <span className="flex items-center gap-1">
                        <Calendar className="h-3.5 w-3.5" />
                        {new Date(report.createdAt).toLocaleDateString()}
                      </span>
                      <span>•</span>
                      <span>{(report.fileSize / 1024 / 1024).toFixed(2)} MB</span>
                      <span>•</span>
                      <span className={`px-1.5 py-0.5 rounded text-[10px] font-bold ${getScoreColor(report.healthScore)}`}>
                        Score: {report.healthScore}
                      </span>
                    </div>
                  </div>
                </div>

                <div className="flex items-center space-x-2 self-end sm:self-center">
                  <Link
                    to={`/reports/${report.id}`}
                    className="flex items-center space-x-1.5 rounded-lg border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 px-3.5 py-2 text-xs font-bold text-slate-700 dark:text-slate-300 hover:bg-slate-50 dark:hover:bg-slate-800"
                  >
                    <span>View Detail</span>
                    <ArrowUpRight className="h-4 w-4" />
                  </Link>
                  <button
                    onClick={() => {
                      if (confirm('Delete this report history record?')) deleteMutation.mutate(report.id);
                    }}
                    className="p-2 rounded-lg hover:bg-red-50 dark:hover:bg-red-950/20 text-slate-400 hover:text-red-650 transition"
                  >
                    <Trash2 className="h-5 w-5" />
                  </button>
                </div>

              </div>
            ))}
          </div>
        )}

      </div>

    </div>
  );
};
export default HistoryPage;
