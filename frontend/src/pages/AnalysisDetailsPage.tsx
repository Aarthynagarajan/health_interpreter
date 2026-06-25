import React, { useState, useEffect, useRef } from 'react';
import { useParams, Link } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import api from '../services/api';
import { 
  Activity, ShieldCheck, HelpCircle, ArrowLeft, 
  Sparkles, BookOpen, Download, Send, Info, RefreshCw
} from 'lucide-react';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  Title,
  Tooltip,
  Legend,
  Filler
} from 'chart.js';
import { Line } from 'react-chartjs-2';

ChartJS.register(
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  Title,
  Tooltip,
  Legend,
  Filler
);

interface ReportDetails {
  id: number;
  fileName: string;
  fileSize: number;
  fileType: string;
  status: string;
  healthScore: number;
  createdAt: string;
  documentType: string;
  qualityScore: number;
  classificationConfidence: number;
  detectedCategories: string[];
}

interface TestResult {
  id?: number;
  testName: string;
  value: number;
  unit: string;
  status: string;
  severity: string;
  referenceRange: string;
  confidence: number;
  explanation: string;
  source: string;
  differenceFromRange?: number;
  percentageDeviation?: number;
  severityReason?: string;
}

interface HealthPattern {
  id: number;
  reportId: number;
  patternName: string;
  description: string;
  confidence: number;
  severity: string;
}

interface DoctorQuestion {
  id: number;
  questionText: string;
  explanation: string;
}

interface ChatMessage {
  role: 'USER' | 'ASSISTANT';
  message: string;
  createdAt?: string;
}

interface GlossaryEntry {
  testName: string;
  measures: String;
  whyItMatters: string;
  typicalRange: string;
  explanation: string;
}

interface TrendPoint {
  date: string;
  value: number;
  unit: string;
}

interface BiomarkerTrend {
  testName: string;
  dataPoints: TrendPoint[];
  trend: string;
  explanation: string;
}

export const AnalysisDetailsPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const queryClient = useQueryClient();
  
  const [tab, setTab] = useState<'overview' | 'markers' | 'patterns' | 'doctor' | 'chat' | 'trends'>('overview');
  
  // Glossary Modal state
  const [glossaryEntry, setGlossaryEntry] = useState<GlossaryEntry | null>(null);

  // Chat state
  const [chatInput, setChatInput] = useState('');
  const chatBottomRef = useRef<HTMLDivElement>(null);

  // Fetch Report details
  const { data: report, isLoading: isReportLoading } = useQuery<ReportDetails>({
    queryKey: ['report', id],
    queryFn: async () => {
      const res = await api.get(`/reports/${id}`);
      return res.data;
    }
  });

  // Fetch Test Results
  const { data: results, isLoading: isResultsLoading } = useQuery<TestResult[]>({
    queryKey: ['results', id],
    queryFn: async () => {
      const res = await api.get(`/results/${id}`);
      return res.data;
    }
  });

  // Fetch AI Explanation
  const { data: explanation, isLoading: isExpLoading } = useQuery<string>({
    queryKey: ['explanation', id],
    queryFn: async () => {
      const res = await api.get(`/reports/${id}/explanation`);
      return res.data;
    }
  });

  // Fetch Doctor Questions
  const { data: questions } = useQuery<DoctorQuestion[]>({
    queryKey: ['questions', id],
    queryFn: async () => {
      const res = await api.get(`/questions/${id}`);
      return res.data;
    }
  });

  // Fetch Health Patterns
  const { data: patterns } = useQuery<HealthPattern[]>({
    queryKey: ['patterns', id],
    queryFn: async () => {
      const res = await api.get(`/patterns/${id}`);
      return res.data;
    }
  });

  // Fetch Chat History
  const { data: chatHistory, isLoading: isChatHistoryLoading } = useQuery<ChatMessage[]>({
    queryKey: ['chatHistory', id],
    queryFn: async () => {
      const res = await api.get(`/chat/history/${id}`);
      return res.data;
    },
    enabled: tab === 'chat'
  });

  // Fetch Trends
  const { data: trends, isLoading: isTrendsLoading } = useQuery<BiomarkerTrend[]>({
    queryKey: ['trends'],
    queryFn: async () => {
      const res = await api.get('/trends');
      return res.data;
    },
    enabled: tab === 'trends'
  });

  // Chat message mutation
  const sendMessageMutation = useMutation({
    mutationFn: async (question: string) => {
      const res = await api.post(`/chat/${id}`, { question });
      return res.data;
    },
    onMutate: async (newQuestion) => {
      await queryClient.cancelQueries({ queryKey: ['chatHistory', id] });
      const previousHistory = queryClient.getQueryData<ChatMessage[]>(['chatHistory', id]) || [];
      queryClient.setQueryData<ChatMessage[]>(['chatHistory', id], [
        ...previousHistory,
        { role: 'USER', message: newQuestion }
      ]);
      return { previousHistory };
    },
    onError: (_err, _newQuestion, context) => {
      if (context?.previousHistory) {
        queryClient.setQueryData(['chatHistory', id], context.previousHistory);
      }
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['chatHistory', id] });
    }
  });

  // Auto-scroll chat history
  useEffect(() => {
    if (tab === 'chat') {
      chatBottomRef.current?.scrollIntoView({ behavior: 'smooth' });
    }
  }, [chatHistory, sendMessageMutation.isPending, tab]);

  const handleDownload = async () => {
    try {
      const res = await api.get(`/reports/${id}/download`, { responseType: 'blob' });
      const blob = new Blob([res.data], { type: 'application/pdf' });
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', `Health_Report_Interpretation_${id}.pdf`);
      document.body.appendChild(link);
      link.click();
      link.remove();
    } catch (err) {
      alert("Failed to download PDF report summary.");
    }
  };

  const openGlossary = async (testName: string) => {
    try {
      const res = await api.get(`/glossary/${encodeURIComponent(testName)}`);
      setGlossaryEntry(res.data);
    } catch (err) {
      console.error("Failed to fetch glossary", err);
    }
  };

  const handleSendChat = (e: React.FormEvent) => {
    e.preventDefault();
    if (!chatInput.trim() || sendMessageMutation.isPending) return;
    sendMessageMutation.mutate(chatInput);
    setChatInput('');
  };

  const getSeverityColor = (severity: string) => {
    switch (severity?.toUpperCase()) {
      case 'NORMAL':
        return {
          bg: 'bg-emerald-50 dark:bg-emerald-950/20',
          text: 'text-emerald-700 dark:text-emerald-400',
          border: 'border-emerald-250 dark:border-emerald-900/30',
          indicator: 'bg-emerald-500'
        };
      case 'MILDLY_LOW':
      case 'MILDLY_HIGH':
        return {
          bg: 'bg-amber-50 dark:bg-amber-950/20',
          text: 'text-amber-700 dark:text-amber-400',
          border: 'border-amber-250 dark:border-amber-900/30',
          indicator: 'bg-amber-500'
        };
      case 'MODERATELY_LOW':
      case 'MODERATELY_HIGH':
        return {
          bg: 'bg-orange-50 dark:bg-orange-950/20',
          text: 'text-orange-700 dark:text-orange-400',
          border: 'border-orange-250 dark:border-orange-900/30',
          indicator: 'bg-orange-500'
        };
      case 'SEVERELY_LOW':
      case 'SEVERELY_HIGH':
        return {
          bg: 'bg-red-50 dark:bg-red-950/20',
          text: 'text-red-700 dark:text-red-400',
          border: 'border-red-255 dark:border-red-900/30',
          indicator: 'bg-red-500'
        };
      default:
        return {
          bg: 'bg-slate-50 dark:bg-slate-900',
          text: 'text-slate-700 dark:text-slate-400',
          border: 'border-slate-200 dark:border-slate-800',
          indicator: 'bg-slate-500'
        };
    }
  };



  const getQualityLabel = (score: number) => {
    if (score >= 90) return { text: "Excellent", color: "text-emerald-600 dark:text-emerald-450 bg-emerald-50 dark:bg-emerald-950/25 border-emerald-200" };
    if (score >= 75) return { text: "Good", color: "text-blue-600 dark:text-blue-450 bg-blue-50 dark:bg-blue-950/25 border-blue-200" };
    if (score >= 60) return { text: "Fair", color: "text-amber-600 dark:text-amber-450 bg-amber-50 dark:bg-amber-950/25 border-amber-200" };
    return { text: "Poor", color: "text-red-650 dark:text-red-450 bg-red-50 dark:bg-red-950/25 border-red-200" };
  };

  const getHealthScoreLabel = (score: number) => {
    if (score >= 90) return { text: "Excellent", color: "text-emerald-700 bg-emerald-50 border-emerald-200 dark:text-emerald-400 dark:bg-emerald-950/20 dark:border-emerald-900/30" };
    if (score >= 75) return { text: "Good", color: "text-blue-700 bg-blue-50 border-blue-200 dark:text-blue-400 dark:bg-blue-950/20 dark:border-blue-900/30" };
    if (score >= 50) return { text: "Needs Attention", color: "text-amber-700 bg-amber-50 border-amber-200 dark:text-amber-400 dark:bg-amber-950/20 dark:border-amber-900/30" };
    if (score >= 25) return { text: "Poor", color: "text-orange-700 bg-orange-50 border-orange-200 dark:text-orange-400 dark:bg-orange-950/20 dark:border-orange-900/30" };
    return { text: "Critical", color: "text-red-700 bg-red-50 border-red-200 dark:text-red-400 dark:bg-red-950/20 dark:border-red-900/30" };
  };

  const cleanSeverityName = (sev: string) => {
    return sev?.replace('_', ' ').toLowerCase();
  };

  if (isReportLoading || isResultsLoading || isExpLoading) {
    return (
      <div className="mx-auto max-w-7xl px-4 py-12 sm:px-6 lg:px-8 space-y-6">
        <div className="h-6 w-32 bg-slate-200 dark:bg-slate-800 animate-pulse rounded"></div>
        <div className="h-10 w-96 bg-slate-200 dark:bg-slate-800 animate-pulse rounded"></div>
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          <div className="h-96 lg:col-span-2 bg-slate-200 dark:bg-slate-800 animate-pulse rounded-2xl"></div>
          <div className="h-96 bg-slate-200 dark:bg-slate-800 animate-pulse rounded-2xl"></div>
        </div>
      </div>
    );
  }

  const abnormalCount = results?.filter(r => r.severity !== 'NORMAL').length || 0;
  const ocrConfidence = results && results.length > 0
    ? Math.round(results.reduce((sum, r) => sum + r.confidence, 0) / results.length)
    : 100;

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8 space-y-8">
      
      {/* Back link & Title */}
      <div className="space-y-4">
        <div className="flex justify-between items-center">
          <Link to="/dashboard" className="inline-flex items-center space-x-1 text-sm font-semibold text-slate-500 hover:text-primary-600 dark:text-slate-400">
            <ArrowLeft className="h-4 w-4" />
            <span>Back to Dashboard</span>
          </Link>
          <button
            onClick={handleDownload}
            className="flex items-center space-x-1.5 rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 dark:bg-slate-850 dark:hover:bg-slate-800 dark:text-slate-300 px-4 py-2 text-xs font-bold shadow-sm transition"
          >
            <Download className="h-4 w-4" />
            <span>Download Analysis Report</span>
          </button>
        </div>
        
        <div className="flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
          <div>
            <h1 className="text-3xl font-extrabold text-slate-900 dark:text-slate-100">{report?.fileName}</h1>
            <div className="flex flex-wrap gap-2 items-center text-xs text-slate-400 mt-1.5">
              <span>Analyzed on {report ? new Date(report.createdAt).toLocaleString() : ''}</span>
              <span>•</span>
              <span className="font-semibold text-slate-500 dark:text-slate-400">Detected Document Type:</span>
              <span className="bg-primary-50 text-primary-750 px-2 py-0.5 rounded-full font-bold dark:bg-primary-950/20 dark:text-primary-400 border border-primary-200/25">
                {report?.documentType}
              </span>
              {report?.detectedCategories && report.detectedCategories.length > 0 && (
                <>
                  <span>•</span>
                  <span>Categories: {report.detectedCategories.join(', ')}</span>
                </>
              )}
            </div>
          </div>
          
          {/* Health Score radial display */}
          <div className="flex items-center space-x-3 bg-white dark:bg-slate-900 p-3 rounded-2xl shadow-sm border border-slate-100 dark:border-slate-800">
            <div className="text-right space-y-1">
              <span className="text-[10px] font-bold text-slate-400 uppercase block leading-none">Health Score</span>
              <span className="text-xs text-slate-550 dark:text-slate-400 font-semibold block leading-none">{abnormalCount} anomalies</span>
              {report && (
                <span className={`inline-block text-[9px] font-extrabold uppercase px-1.5 py-0.5 rounded border ${getHealthScoreLabel(report.healthScore).color}`}>
                  {getHealthScoreLabel(report.healthScore).text}
                </span>
              )}
            </div>
            <div className="relative flex items-center justify-center">
              <svg className="h-14 w-14 transform -rotate-90">
                <circle cx="28" cy="28" r="24" className="stroke-slate-200 dark:stroke-slate-800" strokeWidth="4" fill="transparent" />
                <circle cx="28" cy="28" r="24" 
                  className={`stroke-current ${
                    report && report.healthScore >= 90 ? 'text-emerald-500' :
                    report && report.healthScore >= 75 ? 'text-blue-500' :
                    report && report.healthScore >= 50 ? 'text-amber-500' :
                    report && report.healthScore >= 25 ? 'text-orange-500' : 'text-red-500'
                  }`} 
                  strokeWidth="4" 
                  fill="transparent" 
                  strokeDasharray={2 * Math.PI * 24} 
                  strokeDashoffset={2 * Math.PI * 24 * (1 - (report?.healthScore || 100) / 100)} 
                />
              </svg>
              <span className="absolute text-sm font-extrabold text-slate-850 dark:text-slate-100">{report?.healthScore}</span>
            </div>
          </div>
        </div>
      </div>

      {/* Tabs */}
      <div className="border-b border-slate-200 dark:border-slate-850 flex space-x-4 overflow-x-auto pb-px">
        {(['overview', 'markers', 'patterns', 'doctor', 'chat', 'trends'] as const).map((t) => (
          <button
            key={t}
            onClick={() => setTab(t)}
            className={`py-2 px-1 text-sm font-semibold border-b-2 whitespace-nowrap transition ${
              tab === t 
                ? 'border-primary-600 text-primary-650 dark:text-primary-400 dark:border-primary-400' 
                : 'border-transparent text-slate-500 hover:text-slate-700 dark:text-slate-400'
            }`}
          >
            {t === 'overview' && 'Analysis Summary'}
            {t === 'markers' && `Biomarkers (${results?.length || 0})`}
            {t === 'patterns' && `Detected Patterns (${patterns?.length || 0})`}
            {t === 'doctor' && `Doctor Questions (${questions?.length || 0})`}
            {t === 'chat' && 'Health Report Assistant'}
            {t === 'trends' && 'Health Trends'}
          </button>
        ))}
      </div>

      {/* Tab Contents */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        
        <div className="lg:col-span-2 space-y-6">
          
          {/* Tab 1: Overview Explanation */}
          {tab === 'overview' && (
            <div className="glass rounded-2xl p-6 shadow-sm space-y-4">
              <h3 className="text-xl font-bold text-slate-800 dark:text-slate-150 flex items-center gap-2">
                <BookOpen className="h-5.5 w-5.5 text-primary-500" />
                Plain-English Interpretation
              </h3>
              <div className="text-sm text-slate-650 dark:text-slate-350 leading-relaxed space-y-3 whitespace-pre-line">
                {explanation?.split('--- AI DISCLAIMER ---')[0]}
              </div>
            </div>
          )}

          {/* Tab 2: Biomarkers visualizer track */}
          {tab === 'markers' && (
            <div className="glass rounded-2xl p-6 shadow-sm space-y-6">
              <h3 className="text-xl font-bold text-slate-800 dark:text-slate-150 flex items-center gap-2">
                <Activity className="h-5.5 w-5.5 text-primary-500" />
                Biomarker Detail View
              </h3>

              <div className="space-y-6">
                {results?.map((res, index) => {
                  const style = getSeverityColor(res.severity);
                  
                  // Parse min/max values dynamically for sliding indicator track
                  let minVal: number | null = null;
                  let maxVal: number | null = null;
                  if (res.referenceRange && res.referenceRange.includes('-')) {
                    const parts = res.referenceRange.split('-');
                    minVal = parseFloat(parts[0]);
                    maxVal = parseFloat(parts[1]);
                  } else if (res.referenceRange && res.referenceRange.startsWith('<')) {
                    maxVal = parseFloat(res.referenceRange.replace('<', '').trim());
                  } else if (res.referenceRange && res.referenceRange.startsWith('>')) {
                    minVal = parseFloat(res.referenceRange.replace('>', '').trim());
                  }
                  
                  let percent = 50; // Default center
                  if (minVal != null && maxVal != null) {
                    const range = maxVal - minVal;
                    if (range > 0) {
                      percent = ((res.value - minVal) / range) * 100;
                      percent = Math.max(5, Math.min(95, percent));
                    }
                  } else if (maxVal != null) {
                    percent = (res.value / maxVal) * 50;
                    percent = Math.max(5, Math.min(95, percent));
                  } else if (minVal != null) {
                    percent = (res.value / minVal) * 50;
                    percent = Math.max(5, Math.min(95, percent));
                  }



                  return (
                    <div key={res.testName + index} className="border border-slate-150 dark:border-slate-850 rounded-xl p-5 space-y-4 bg-slate-50/30">
                      {/* Test Name Header */}
                      <div className="flex justify-between items-start border-b border-slate-200 dark:border-slate-800 pb-2">
                        <div className="flex items-center gap-2">
                          <span className="font-extrabold text-base text-slate-900 dark:text-slate-100">{res.testName}</span>
                          <button
                            onClick={() => openGlossary(res.testName)}
                            className="inline-flex items-center gap-0.5 text-[10px] text-slate-400 hover:text-primary-500 font-semibold transition"
                          >
                            <Info className="h-3 w-3" />
                            <span>What is this?</span>
                          </button>
                        </div>
                        <span className="text-[9px] font-bold text-slate-400 uppercase tracking-wider">Biomarker Card</span>
                      </div>

                      {/* Detailed attributes grid */}
                      <div className="grid grid-cols-2 sm:grid-cols-3 gap-4 text-xs">
                        <div>
                          <span className="text-slate-400 block font-medium">Result:</span>
                          <span className="font-bold text-slate-800 dark:text-slate-200 text-sm">
                            {res.value} {res.unit}
                          </span>
                        </div>

                        <div>
                          <span className="text-slate-400 block font-medium">Reference:</span>
                          <span className="font-semibold text-slate-700 dark:text-slate-350">
                            {res.referenceRange} {res.unit}
                          </span>
                        </div>

                        <div>
                          <span className="text-slate-400 block font-medium">Status:</span>
                          <span className={`font-bold ${res.status === 'NORMAL' ? 'text-emerald-600 dark:text-emerald-450' : 'text-amber-600 dark:text-amber-450'}`}>
                            {res.status}
                          </span>
                        </div>

                        <div>
                          <span className="text-slate-400 block font-medium">Severity:</span>
                          <span className={`inline-block rounded-full px-2 py-0.5 text-[10px] font-bold uppercase border ${style.bg} ${style.text} ${style.border}`}>
                            {cleanSeverityName(res.severity)}
                          </span>
                        </div>

                        <div>
                          <span className="text-slate-400 block font-medium">Confidence:</span>
                          <span className="font-bold text-slate-800 dark:text-slate-200">
                            {Math.round(res.confidence)}%
                          </span>
                        </div>

                        <div>
                          <span className="text-slate-400 block font-medium">Source:</span>
                          <span className={`inline-block rounded-full px-2 py-0.5 text-[10px] font-bold border ${
                            res.source === 'DATABASE' 
                              ? 'bg-emerald-50 border-emerald-200 text-emerald-700 dark:bg-emerald-950/20 dark:text-emerald-450 dark:border-emerald-900/30' 
                              : 'bg-blue-50 border-blue-200 text-blue-700 dark:bg-blue-950/20 dark:text-blue-450 dark:border-blue-900/30'
                          }`}>
                            {res.source}
                          </span>
                        </div>
                      </div>

                      {/* Explanation */}
                      {res.explanation && (
                        <div className="bg-white dark:bg-slate-900/50 p-3 rounded-lg border border-slate-150 dark:border-slate-800 text-xs">
                          <span className="font-bold text-slate-500 uppercase tracking-wider block text-[9px] mb-1">Explanation:</span>
                          <p className="text-slate-700 dark:text-slate-300 leading-relaxed">{res.explanation}</p>
                        </div>
                      )}

                      {/* Track indicator for ranges */}
                      {minVal != null && maxVal != null && (
                        <div className="relative pt-2">
                          <div className="h-2 w-full bg-slate-200 dark:bg-slate-850 rounded-full relative">
                            <div className="absolute left-[25%] right-[25%] h-full bg-emerald-500/20 dark:bg-emerald-500/10 border-l border-r border-emerald-500/30"></div>
                            <div 
                              style={{ left: `${25 + (percent * 0.5)}%` }} 
                              className={`absolute h-4 w-4 rounded-full -top-1 shadow-md -translate-x-1/2 transform transition-all ${style.indicator}`}
                            />
                          </div>
                          <div className="flex justify-between text-[9px] text-slate-400 mt-1.5">
                            <span>Deficient</span>
                            <span className="text-emerald-500 dark:text-emerald-400 font-bold">Optimal Range</span>
                            <span>Elevated</span>
                          </div>
                        </div>
                      )}
                    </div>
                  );
                })}
              </div>
            </div>
          )}

          {/* Tab 3: Patterns List */}
          {tab === 'patterns' && (
            <div className="glass rounded-2xl p-6 shadow-sm space-y-4">
              <h3 className="text-xl font-bold text-slate-800 dark:text-slate-150 flex items-center gap-2">
                <Sparkles className="h-5.5 w-5.5 text-accent-500" />
                Detected Health Patterns
              </h3>
              
              {!patterns || patterns.length === 0 ? (
                <div className="text-center py-8 text-sm text-slate-400">No abnormal health patterns identified.</div>
              ) : (
                <div className="space-y-4">
                  {patterns.map((pat) => (
                    <div key={pat.id} className="border border-slate-150 dark:border-slate-800 rounded-xl p-4 space-y-2">
                      <div className="flex justify-between items-center">
                        <span className="font-extrabold text-sm text-slate-800 dark:text-slate-200">{pat.patternName}</span>
                        <span className={`text-[10px] font-bold uppercase rounded-full px-2 py-0.5 ${
                          pat.severity === 'SEVERE' ? 'bg-red-50 text-red-700' : 'bg-amber-50 text-amber-700'
                        }`}>
                          {pat.severity}
                        </span>
                      </div>
                      <p className="text-xs text-slate-550 dark:text-slate-400 leading-relaxed">{pat.description}</p>
                      <div className="text-[10px] text-slate-400">AI Match Confidence: {pat.confidence}%</div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {/* Tab 4: Doctor Questions */}
          {tab === 'doctor' && (
            <div className="glass rounded-2xl p-6 shadow-sm space-y-4">
              <h3 className="text-xl font-bold text-slate-800 dark:text-slate-150 flex items-center gap-2">
                <HelpCircle className="h-5.5 w-5.5 text-primary-500" />
                Questions for Your Next Visit
              </h3>
              <p className="text-xs text-slate-500 dark:text-slate-450 leading-relaxed">
                Take these discussion points to your doctor. They explain exactly why specific parameters warrant inspection.
              </p>

              {!questions || questions.length === 0 ? (
                <div className="text-center py-8 text-sm text-slate-400">No specific questions recommended. All values optimal.</div>
              ) : (
                <div className="space-y-4 pt-2">
                  {questions.map((q) => (
                    <div key={q.id} className="border-l-4 border-primary-500 bg-slate-50/50 dark:bg-slate-900/30 p-4 rounded-r-xl space-y-1.5">
                      <p className="font-bold text-sm text-slate-850 dark:text-slate-200">“{q.questionText}”</p>
                      <p className="text-xs text-slate-500 dark:text-slate-400 leading-relaxed"><span className="font-semibold text-slate-650 dark:text-slate-350">Why ask:</span> {q.explanation}</p>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {/* Tab 5: Health Report Chat Assistant (Issue 13) */}
          {tab === 'chat' && (
            <div className="glass rounded-2xl p-6 shadow-sm flex flex-col h-[550px] border border-slate-100 dark:border-slate-800 bg-white">
              <div className="flex items-center justify-between border-b border-slate-100 dark:border-slate-800 pb-3">
                <div>
                  <h3 className="text-md font-bold text-slate-850 dark:text-slate-150 flex items-center gap-1.5">
                    <Sparkles className="h-4.5 w-4.5 text-primary-500" />
                    Report-Aware Assistant
                  </h3>
                  <p className="text-[10px] text-slate-400">Ask questions about this specific lab result</p>
                </div>
              </div>

              {/* Chat Message History */}
              <div className="flex-grow overflow-y-auto py-4 space-y-3 px-1 scrollbar-thin">
                {isChatHistoryLoading ? (
                  <div className="flex items-center justify-center h-full text-xs text-slate-455">
                    <RefreshCw className="h-4 w-4 animate-spin text-primary-500 mr-2" />
                    Loading chat logs...
                  </div>
                ) : !chatHistory || chatHistory.length === 0 ? (
                  <div className="flex flex-col items-center justify-center h-full text-center text-slate-400 space-y-2 p-6">
                    <BookOpen className="h-10 w-10 text-slate-250 animate-pulse" />
                    <p className="font-bold text-xs">No conversation started yet</p>
                    <p className="text-[10px] max-w-xs">Ask a question below or choose a suggested prompt to understand your values.</p>
                  </div>
                ) : (
                  <div className="space-y-4">
                    {chatHistory.map((msg, index) => (
                      <div
                        key={index}
                        className={`flex ${msg.role === 'USER' ? 'justify-end' : 'justify-start'}`}
                      >
                        <div
                          className={`max-w-[85%] rounded-2xl px-3.5 py-2.5 text-xs shadow-sm leading-relaxed ${
                            msg.role === 'USER'
                              ? 'bg-gradient-to-r from-primary-600 to-accent-600 text-white rounded-tr-none'
                              : 'bg-slate-50 dark:bg-slate-900 border border-slate-100 dark:border-slate-800 text-slate-750 dark:text-slate-250 rounded-tl-none'
                          }`}
                        >
                          <p className="whitespace-pre-line">{msg.message}</p>
                        </div>
                      </div>
                    ))}
                  </div>
                )}
                {sendMessageMutation.isPending && (
                  <div className="flex justify-start">
                    <div className="bg-slate-50 dark:bg-slate-900 border border-slate-100 dark:border-slate-800 rounded-2xl rounded-tl-none px-3.5 py-2.5 text-xs shadow-sm flex items-center space-x-1">
                      <span className="h-1.5 w-1.5 rounded-full bg-primary-500 animate-bounce" />
                      <span className="h-1.5 w-1.5 rounded-full bg-primary-500 animate-bounce delay-100" />
                      <span className="h-1.5 w-1.5 rounded-full bg-primary-500 animate-bounce delay-200" />
                    </div>
                  </div>
                )}
                <div ref={chatBottomRef} />
              </div>

              {/* Suggested Questions */}
              <div className="border-t border-slate-100 dark:border-slate-800 pt-3 pb-2">
                <span className="text-[9px] font-bold text-slate-400 block uppercase mb-1">Suggested Questions</span>
                <div className="flex flex-wrap gap-1.5">
                  {[
                    "What is the most abnormal result?",
                    "Explain my iron profile.",
                    "Which values should I discuss with my doctor?",
                    "Summarize my report in simple language."
                  ].map((q) => (
                    <button
                      key={q}
                      onClick={() => sendMessageMutation.mutate(q)}
                      disabled={sendMessageMutation.isPending}
                      className="rounded-full bg-slate-50 hover:bg-slate-100 text-slate-650 border border-slate-200/50 dark:bg-slate-900 dark:hover:bg-slate-800 dark:text-slate-350 dark:border-slate-800 px-3 py-1.5 text-[10px] font-medium transition cursor-pointer text-left"
                    >
                      {q}
                    </button>
                  ))}
                </div>
              </div>

              {/* Chat Input form */}
              <form onSubmit={handleSendChat} className="flex gap-2">
                <input
                  type="text"
                  value={chatInput}
                  onChange={(e) => setChatInput(e.target.value)}
                  placeholder="Ask follow-up questions about your health report..."
                  className="flex-grow rounded-xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-950 px-4 py-2.5 text-xs focus:ring-2 focus:ring-primary-500 outline-none"
                  disabled={sendMessageMutation.isPending}
                />
                <button
                  type="submit"
                  disabled={!chatInput.trim() || sendMessageMutation.isPending}
                  className="rounded-xl bg-primary-650 hover:bg-primary-700 text-white p-2.5 shadow-sm transition disabled:opacity-50 flex items-center justify-center cursor-pointer"
                >
                  <Send className="h-4.5 w-4.5" />
                </button>
              </form>
            </div>
          )}

          {/* Tab 6: Trends (Issue 15) */}
          {tab === 'trends' && (
            <div className="glass rounded-2xl p-6 shadow-sm space-y-6">
              <h3 className="text-xl font-bold text-slate-800 dark:text-slate-150 flex items-center gap-2">
                <Activity className="h-5.5 w-5.5 text-primary-500" />
                Health Trends
              </h3>

              {isTrendsLoading ? (
                <div className="text-center py-8 text-xs text-slate-400">Loading trend records...</div>
              ) : !trends || trends.length === 0 ? (
                <div className="text-center py-8 text-sm text-slate-400">No trend data points found. Upload more than one report to view trend lines.</div>
              ) : (
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                  {trends.filter(t => ["Ferritin", "Vitamin D", "TSH", "HbA1c", "Glucose", "Cholesterol"].includes(t.testName)).map((trend) => {
                    const dataPoints = trend.dataPoints || [];
                    const isEnoughData = dataPoints.length >= 2;

                    const chartData = {
                      labels: dataPoints.map(dp => dp.date),
                      datasets: [
                        {
                          label: `${trend.testName} (${dataPoints[0]?.unit || ''})`,
                          data: dataPoints.map(dp => dp.value),
                          borderColor: 'rgb(79, 70, 229)',
                          backgroundColor: 'rgba(79, 70, 229, 0.1)',
                          tension: 0.2,
                          fill: true,
                          pointRadius: 4,
                          pointBackgroundColor: 'rgb(79, 70, 229)'
                        }
                      ]
                    };

                    const chartOptions = {
                      responsive: true,
                      plugins: {
                        legend: { display: false }
                      },
                      scales: {
                        y: {
                          ticks: { font: { size: 9 } }
                        },
                        x: {
                          ticks: { font: { size: 9 } }
                        }
                      }
                    };

                    return (
                      <div key={trend.testName} className="border border-slate-150 dark:border-slate-850 rounded-xl p-4 space-y-3 bg-slate-50/20">
                        <div className="flex justify-between items-start">
                          <div>
                            <span className="font-extrabold text-sm text-slate-800 dark:text-slate-200">{trend.testName}</span>
                            <p className="text-[10px] text-slate-400 mt-0.5">{trend.explanation}</p>
                          </div>
                          <span className={`rounded-full px-2.5 py-0.5 text-[9px] font-bold uppercase ${
                            trend.trend === 'Improving' ? 'bg-emerald-50 text-emerald-700' :
                            trend.trend === 'Declining' ? 'bg-red-50 text-red-700' : 'bg-slate-100 text-slate-600'
                          }`}>
                            {trend.trend}
                          </span>
                        </div>

                        {isEnoughData ? (
                          <div className="h-40">
                            <Line data={chartData} options={chartOptions} />
                          </div>
                        ) : (
                          <div className="h-40 flex items-center justify-center border border-dashed border-slate-200 dark:border-slate-800 rounded-xl text-[10px] text-slate-400">
                            Only one data point ({dataPoints[0]?.value} {dataPoints[0]?.unit}) available.
                          </div>
                        )}
                      </div>
                    );
                  })}
                </div>
              )}
            </div>
          )}

        </div>

        {/* Right Sidebar: Quality Score card, Quick info & disclaimer */}
        <div className="space-y-6">
          
          {/* Document Quality Score Card (Issue 18) */}
          <div className="glass rounded-2xl p-6 shadow-sm space-y-4">
            <h4 className="text-xs font-bold text-slate-700 dark:text-slate-300 uppercase tracking-wider">Document Quality</h4>
            
            <div className="flex items-center gap-4 bg-slate-50/50 dark:bg-slate-900/30 p-4 rounded-xl border border-slate-100 dark:border-slate-850">
              <div className="relative flex items-center justify-center flex-shrink-0">
                <div className="text-3xl font-black text-slate-850 dark:text-slate-100">{report?.qualityScore}</div>
              </div>
              <div className="space-y-1">
                <div className="text-xs text-slate-400 block uppercase leading-none">Score label</div>
                <div className={`text-xs font-bold px-2 py-0.5 rounded border ${report ? getQualityLabel(report.qualityScore).color : ''}`}>
                  {report ? getQualityLabel(report.qualityScore).text : ''}
                </div>
              </div>
            </div>

            <div className="space-y-2 text-xs text-slate-600 dark:text-slate-400">
              <div className="flex justify-between">
                <span>OCR Confidence:</span>
                <span className="font-semibold text-slate-800 dark:text-slate-200">{ocrConfidence}%</span>
              </div>
              <div className="flex justify-between">
                <span>Extraction Success:</span>
                <span className="font-semibold text-emerald-600 dark:text-emerald-400 font-bold">
                  {report?.status === 'PARSED' || report?.status === 'ANALYZED' || (results && results.length > 0) ? 'Success' : 'Failed'}
                </span>
              </div>
              <div className="flex justify-between">
                <span>Biomarkers Detected:</span>
                <span className="font-semibold text-slate-800 dark:text-slate-200">{results?.length || 0}</span>
              </div>
              <div className="flex justify-between">
                <span>Document Classification Confidence:</span>
                <span className="font-semibold text-slate-800 dark:text-slate-200">{report?.classificationConfidence}%</span>
              </div>
            </div>
          </div>

          {/* Metadata Card */}
          <div className="glass rounded-2xl p-6 shadow-sm space-y-4">
            <h4 className="text-sm font-bold text-slate-700 dark:text-slate-300 uppercase tracking-wider">Report Metadata</h4>
            <div className="space-y-2 text-xs text-slate-600 dark:text-slate-400">
              <div className="flex justify-between">
                <span>File Format:</span>
                <span className="font-semibold text-slate-800 dark:text-slate-200">{report?.fileType}</span>
              </div>
              <div className="flex justify-between">
                <span>File Size:</span>
                <span className="font-semibold text-slate-800 dark:text-slate-200">{(report ? report.fileSize / 1024 / 1024 : 0).toFixed(2)} MB</span>
              </div>
              <div className="flex justify-between">
                <span>Verification State:</span>
                <span className="font-semibold text-emerald-600 dark:text-emerald-400 font-bold">Heuristic Scan Success</span>
              </div>
            </div>
          </div>

          {/* AI Clinical Disclaimer */}
          <div className="glass rounded-2xl p-6 shadow-sm border border-amber-200/50 bg-amber-50/20 dark:border-amber-900/30 dark:bg-amber-950/10 space-y-3">
            <div className="flex items-center space-x-2 text-amber-800 dark:text-amber-400">
              <ShieldCheck className="h-5 w-5 flex-shrink-0" />
              <span className="font-bold text-sm">Medical Disclaimer</span>
            </div>
            <p className="text-xs text-amber-800/90 dark:text-amber-300/80 leading-relaxed">
              This digital summary is compiled automatically using a Large Language Model. It does not replace the clinical evaluation of a board-certified physician. Do not alter current medical prescriptions or doses without direct professional consultation.
            </p>
          </div>

        </div>

      </div>

      {/* Glossary Explanation Modal (Issue 16) */}
      {glossaryEntry && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/55 backdrop-blur-sm p-4">
          <div className="glass bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 max-w-md w-full rounded-2xl p-6 space-y-4 shadow-xl">
            <div className="flex justify-between items-start">
              <h4 className="text-md font-bold text-slate-850 dark:text-slate-100 flex items-center gap-1.5">
                <BookOpen className="h-5 w-5 text-primary-500" />
                {glossaryEntry.testName}
              </h4>
              <button
                onClick={() => setGlossaryEntry(null)}
                className="text-slate-400 hover:text-slate-650 cursor-pointer font-bold text-xs"
              >
                ✕
              </button>
            </div>

            <div className="space-y-3 text-xs leading-relaxed">
              <div>
                <span className="font-bold text-slate-500 uppercase tracking-wider block text-[9px] mb-0.5">What it measures</span>
                <p className="text-slate-750 dark:text-slate-250">{glossaryEntry.measures}</p>
              </div>
              
              <div>
                <span className="font-bold text-slate-500 uppercase tracking-wider block text-[9px] mb-0.5">Why it matters</span>
                <p className="text-slate-750 dark:text-slate-250">{glossaryEntry.whyItMatters}</p>
              </div>

              <div>
                <span className="font-bold text-slate-500 uppercase tracking-wider block text-[9px] mb-0.5">Typical Range</span>
                <p className="font-semibold text-primary-700 dark:text-primary-400">{glossaryEntry.typicalRange}</p>
              </div>

              <div className="border-t border-slate-100 dark:border-slate-800 pt-3">
                <span className="font-bold text-slate-500 uppercase tracking-wider block text-[9px] mb-0.5">Explanation</span>
                <p className="text-slate-750 dark:text-slate-250">{glossaryEntry.explanation}</p>
              </div>
            </div>

            <div className="flex justify-end pt-2">
              <button
                onClick={() => setGlossaryEntry(null)}
                className="rounded-lg bg-slate-100 hover:bg-slate-200 text-slate-700 text-xs font-bold px-4 py-2 cursor-pointer transition"
              >
                Close
              </button>
            </div>
          </div>
        </div>
      )}

    </div>
  );
};
export default AnalysisDetailsPage;
