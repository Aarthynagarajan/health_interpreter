import React from 'react';
import { ShieldCheck } from 'lucide-react';

export const Footer: React.FC = () => {
  return (
    <footer className="w-full bg-slate-100 border-t border-slate-200 py-8 dark:bg-slate-950 dark:border-slate-900 mt-auto">
      <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 text-center space-y-4">
        {/* Medical Disclaimer Banner */}
        <div className="mx-auto max-w-3xl rounded-xl border border-amber-250 bg-amber-50/50 p-4 text-left dark:border-amber-900/30 dark:bg-amber-950/15">
          <div className="flex items-start space-x-2">
            <ShieldCheck className="h-5 w-5 text-amber-600 dark:text-amber-500 flex-shrink-0 mt-0.5" />
            <div className="text-xs text-amber-800 dark:text-amber-300">
              <span className="font-bold">Medical Information Disclaimer:</span> This application provides AI-generated explanations of laboratory report data for educational purposes only. It is <span className="underline font-semibold">NOT a medical diagnosis</span>, clinical assessment, or treatment recommendation. Always consult with a licensed physician or healthcare provider regarding physical symptoms, abnormal results, or before starting any clinical course or lifestyle changes. Never disregard professional medical advice.
            </div>
          </div>
        </div>

        {/* Branding & Copyright */}
        <div className="flex flex-col sm:flex-row justify-between items-center text-xs text-slate-500 dark:text-slate-400 pt-4 border-t border-slate-200/50 dark:border-slate-800/50">
          <div>
            &copy; {new Date().getFullYear()} HealthVerify Inc. All rights reserved.
          </div>
          <div className="flex space-x-4 mt-2 sm:mt-0">
            <a href="#" className="hover:text-primary-600">Privacy Policy</a>
            <a href="#" className="hover:text-primary-600">Terms of Service</a>
            <a href="#" className="hover:text-primary-600">Contact Support</a>
          </div>
        </div>
      </div>
    </footer>
  );
};
