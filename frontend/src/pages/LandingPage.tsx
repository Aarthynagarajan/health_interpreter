import React from 'react';
import { Link } from 'react-router-dom';
import { ArrowRight, Upload, Brain, ShieldAlert, Sparkles, FileText, CheckCircle2 } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export const LandingPage: React.FC = () => {
  const { user } = useAuth();

  return (
    <div className="relative min-h-[calc(100vh-4rem)] flex flex-col justify-between overflow-x-hidden bg-slate-50 dark:bg-slate-950">
      
      {/* Background gradients */}
      <div className="absolute top-0 left-1/2 -z-10 h-[500px] w-[1000px] -translate-x-1/2 rounded-full bg-gradient-to-tr from-primary-400/20 to-accent-400/10 blur-[120px] dark:from-primary-600/10 dark:to-accent-600/5"></div>

      {/* Hero section */}
      <main className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 pt-20 pb-16 flex-grow flex flex-col items-center justify-center text-center">
        
        {/* Sparkle Badge */}
        <div className="inline-flex items-center space-x-1 rounded-full bg-primary-100/80 px-3 py-1 text-xs font-semibold text-primary-850 dark:bg-primary-950/40 dark:text-primary-300 mb-6 border border-primary-200/50 dark:border-primary-800/30">
          <Sparkles className="h-3.5 w-3.5" />
          <span>AI-Powered Medical Interpretation</span>
        </div>

        {/* Hero Title */}
        <h1 className="text-4xl font-extrabold tracking-tight text-slate-900 sm:text-6xl dark:text-slate-100 max-w-4xl leading-tight">
          Understand Your Blood Work in{' '}
          <span className="bg-gradient-to-r from-primary-600 to-accent-500 bg-clip-text text-transparent">
            Simple Language
          </span>
        </h1>

        {/* Hero Description */}
        <p className="mt-6 max-w-2xl text-lg text-slate-550 dark:text-slate-400">
          Upload laboratory reports as PDFs. Get immediate, structured breakdowns, detected health patterns, and customized questions to discuss with your doctor.
        </p>

        {/* Action Buttons */}
        <div className="mt-10 flex flex-col sm:flex-row items-center justify-center gap-4">
          <Link
            to={user ? "/upload" : "/register"}
            className="group flex items-center space-x-2 rounded-xl bg-gradient-to-r from-primary-600 to-accent-600 px-6 py-3.5 text-base font-bold text-white shadow-lg shadow-primary-500/25 hover:scale-[1.02] transition-transform duration-150"
          >
            <span>Analyze Your Report</span>
            <ArrowRight className="h-4 w-4 transition-transform group-hover:translate-x-1" />
          </Link>
          <Link
            to="/login"
            className="flex items-center justify-center rounded-xl border border-slate-200 bg-white/70 px-6 py-3.5 text-base font-bold text-slate-700 hover:bg-slate-100 dark:border-slate-800 dark:bg-slate-900/50 dark:text-slate-350 dark:hover:bg-slate-900"
          >
            Explore History
          </Link>
        </div>

        {/* Features grid */}
        <div className="mt-24 grid grid-cols-1 gap-8 sm:grid-cols-2 lg:grid-cols-3 w-full text-left">
          
          {/* Card 1 */}
          <div className="glass rounded-2xl p-6 shadow-sm">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-primary-100 text-primary-700 dark:bg-primary-900/50 dark:text-primary-350 mb-4">
              <Upload className="h-5 w-5" />
            </div>
            <h3 className="text-lg font-bold text-slate-800 dark:text-slate-150">1. Instant PDF Upload</h3>
            <p className="mt-2 text-sm text-slate-500 dark:text-slate-400">
              Drag and drop your laboratory report. Our engine extracts the text and maps specific blood marker values securely.
            </p>
          </div>

          {/* Card 2 */}
          <div className="glass rounded-2xl p-6 shadow-sm">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-accent-100 text-accent-700 dark:bg-accent-900/50 dark:text-accent-350 mb-4">
              <Brain className="h-5 w-5" />
            </div>
            <h3 className="text-lg font-bold text-slate-800 dark:text-slate-150">2. Pattern & Risk Analysis</h3>
            <p className="mt-2 text-sm text-slate-500 dark:text-slate-400">
              Identifies interrelated biomarker trends, indicating potential physiological stresses like iron deficiency or glucose imbalances.
            </p>
          </div>

          {/* Card 3 */}
          <div className="glass rounded-2xl p-6 shadow-sm">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-emerald-100 text-emerald-700 dark:bg-emerald-900/50 dark:text-emerald-350 mb-4">
              <ShieldAlert className="h-5 w-5" />
            </div>
            <h3 className="text-lg font-bold text-slate-800 dark:text-slate-150">3. Collaborative Discussion</h3>
            <p className="mt-2 text-sm text-slate-500 dark:text-slate-400">
              Generates plain-English guides and specific discussion questions to empower your next physician consultation.
            </p>
          </div>

        </div>

        {/* Visualizer list */}
        <div className="mt-24 border border-slate-200/50 rounded-2xl p-8 bg-white/40 dark:border-slate-800/50 dark:bg-slate-900/20 max-w-4xl w-full text-left">
          <h3 className="text-xl font-extrabold text-slate-800 dark:text-slate-150 mb-4 flex items-center gap-2">
            <CheckCircle2 className="h-5 w-5 text-emerald-500" />
            Supported Laboratory Values
          </h3>
          <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 text-xs font-semibold text-slate-650 dark:text-slate-350">
            <div className="flex items-center gap-1.5"><FileText className="h-3.5 w-3.5 text-slate-400" /> Hemoglobin & RBC</div>
            <div className="flex items-center gap-1.5"><FileText className="h-3.5 w-3.5 text-slate-400" /> Glucose & HbA1c</div>
            <div className="flex items-center gap-1.5"><FileText className="h-3.5 w-3.5 text-slate-400" /> Cholesterol & LDL</div>
            <div className="flex items-center gap-1.5"><FileText className="h-3.5 w-3.5 text-slate-400" /> TSH (Thyroid)</div>
            <div className="flex items-center gap-1.5"><FileText className="h-3.5 w-3.5 text-slate-400" /> Vitamin D & B12</div>
            <div className="flex items-center gap-1.5"><FileText className="h-3.5 w-3.5 text-slate-400" /> Ferritin (Iron stores)</div>
            <div className="flex items-center gap-1.5"><FileText className="h-3.5 w-3.5 text-slate-400" /> Creatinine & eGFR</div>
            <div className="flex items-center gap-1.5"><FileText className="h-3.5 w-3.5 text-slate-400" /> WBC & Platelets</div>
          </div>
        </div>

      </main>

    </div>
  );
};
export default LandingPage;
