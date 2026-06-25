import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';
import { Upload, FileText, AlertCircle, Sparkles } from 'lucide-react';

export const UploadPage: React.FC = () => {
  const navigate = useNavigate();
  const [file, setFile] = useState<File | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [isProcessing, setIsProcessing] = useState(false);
  const [dragActive, setDragActive] = useState(false);
  const [processStep, setProcessStep] = useState(0);

  const steps = [
    "Ingesting laboratory PDF report...",
    "Extracting plain clinical text with PDFBox...",
    "Executing rule-based biomarker scanner...",
    "Mapping results against medical reference ranges...",
    "Detecting metabolic & systemic health patterns...",
    "Generating physician discussion questions...",
    "Finalizing dashboard view..."
  ];

  // Increment loading steps during upload
  useEffect(() => {
    let interval: any;
    if (isProcessing) {
      interval = setInterval(() => {
        setProcessStep((prev) => {
          if (prev < steps.length - 1) return prev + 1;
          return prev;
        });
      }, 2500);
    } else {
      setProcessStep(0);
    }
    return () => clearInterval(interval);
  }, [isProcessing]);

  const validateFile = (file: File) => {
    setError(null);
    if (file.type !== 'application/pdf') {
      setError('Only PDF reports are supported.');
      return false;
    }
    if (file.size > 10 * 1024 * 1024) { // 10MB limit
      setError('File is too large. Max size allowed is 10MB.');
      return false;
    }
    return true;
  };

  const handleDrag = (e: React.DragEvent) => {
    e.preventDefault();
    e.stopPropagation();
    if (e.type === "dragenter" || e.type === "dragover") {
      setDragActive(true);
    } else if (e.type === "dragleave") {
      setDragActive(false);
    }
  };

  const handleDrop = (e: React.DragEvent) => {
    e.preventDefault();
    e.stopPropagation();
    setDragActive(false);

    if (e.dataTransfer.files && e.dataTransfer.files[0]) {
      const droppedFile = e.dataTransfer.files[0];
      if (validateFile(droppedFile)) {
        setFile(droppedFile);
      }
    }
  };

  const handleFileInput = (e: React.ChangeEvent<HTMLInputElement>) => {
    if (e.target.files && e.target.files[0]) {
      const selectedFile = e.target.files[0];
      if (validateFile(selectedFile)) {
        setFile(selectedFile);
      }
    }
  };

  const handleUploadSubmit = async () => {
    if (!file) return;
    setIsProcessing(true);
    setError(null);

    const formData = new FormData();
    formData.append('file', file);

    try {
      const res = await api.post('/reports/upload', formData, {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      });
      // Redirect to report details page on success
      navigate(`/reports/${res.data.id}`);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to process blood report. The file may be unreadable or scanned.');
      setIsProcessing(false);
    }
  };

  return (
    <div className="mx-auto max-w-3xl px-4 py-12 sm:px-6 lg:px-8 space-y-8">
      
      {/* Header */}
      <div className="text-center space-y-2">
        <h1 className="text-3xl font-extrabold tracking-tight text-slate-900 dark:text-slate-100">
          Upload Laboratory Report
        </h1>
        <p className="text-slate-500 dark:text-slate-400 text-sm max-w-md mx-auto">
          Securely submit your blood test PDF to analyze anomalies and compile discussion guides.
        </p>
      </div>

      {/* Main Container */}
      <div className="glass rounded-2xl p-8 shadow-md border border-slate-100 dark:border-slate-800 bg-white/50">
        
        {isProcessing ? (
          /* Processing screen */
          <div className="py-12 flex flex-col items-center justify-center text-center space-y-6">
            <div className="relative">
              <div className="h-16 w-16 animate-spin rounded-full border-4 border-primary-500 border-t-transparent"></div>
              <Sparkles className="h-6 w-6 text-accent-500 absolute top-5 left-5 animate-pulse" />
            </div>

            <div className="space-y-2">
              <h3 className="text-lg font-bold text-slate-800 dark:text-slate-200">Analyzing report...</h3>
              <p className="text-sm text-slate-500 dark:text-slate-400 max-w-sm mx-auto">
                {steps[processStep]}
              </p>
            </div>

            {/* Stepper indicators */}
            <div className="flex justify-center space-x-1.5 w-full pt-4 max-w-xs">
              {steps.map((_, i) => (
                <div
                  key={i}
                  className={`h-1.5 rounded-full flex-grow transition-all duration-300 ${
                    i <= processStep ? 'bg-primary-500 w-4' : 'bg-slate-200 dark:bg-slate-850'
                  }`}
                />
              ))}
            </div>
          </div>
        ) : (
          /* Upload dropzone screen */
          <div className="space-y-6">
            
            <div
              onDragEnter={handleDrag}
              onDragOver={handleDrag}
              onDragLeave={handleDrag}
              onDrop={handleDrop}
              className={`border-2 border-dashed rounded-2xl p-12 text-center transition flex flex-col items-center justify-center cursor-pointer ${
                dragActive 
                  ? 'border-primary-500 bg-primary-50/10' 
                  : 'border-slate-250 hover:border-primary-400 hover:bg-slate-50/50 dark:border-slate-800 dark:hover:bg-slate-900/10'
              }`}
            >
              <input
                id="file-upload"
                type="file"
                className="hidden"
                accept=".pdf"
                onChange={handleFileInput}
              />
              
              <div className="h-14 w-14 rounded-full bg-slate-100 dark:bg-slate-900 flex items-center justify-center text-slate-500 mb-4 shadow-inner">
                <Upload className="h-6 w-6" />
              </div>

              {file ? (
                <div className="space-y-2">
                  <div className="flex items-center space-x-1.5 text-sm font-semibold text-slate-800 dark:text-slate-250">
                    <FileText className="h-4.5 w-4.5 text-primary-500" />
                    <span>{file.name}</span>
                  </div>
                  <p className="text-xs text-slate-400">{(file.size / 1024 / 1024).toFixed(2)} MB</p>
                </div>
              ) : (
                <div className="space-y-1">
                  <p className="text-sm font-bold text-slate-700 dark:text-slate-300">
                    Drag and drop your PDF report here
                  </p>
                  <p className="text-xs text-slate-400">
                    or <label htmlFor="file-upload" className="font-semibold text-primary-600 hover:underline cursor-pointer">browse your device</label>
                  </p>
                </div>
              )}
            </div>

            {/* Error Message */}
            {error && (() => {
              const match = error.match(/Detected Type:\s*([^\n]+)/);
              const detectedType = match ? match[1] : null;
              return (
                <div className="flex flex-col space-y-3 rounded-lg border border-red-200 bg-red-50/50 p-4 text-sm text-red-750 dark:border-red-950/20 dark:bg-red-950/15 dark:text-red-400">
                  <div className="flex items-start space-x-2">
                    <AlertCircle className="h-5 w-5 flex-shrink-0 mt-0.5" />
                    <div className="space-y-1">
                      <p className="font-semibold">Processing error</p>
                      <p className="text-xs text-red-700 dark:text-red-300 whitespace-pre-line">{error}</p>
                    </div>
                  </div>
                  {detectedType && (
                    <div className="mt-1 p-3 bg-white/70 dark:bg-slate-900/60 rounded-xl border border-red-100 dark:border-red-950/30 flex items-center justify-between shadow-sm">
                      <span className="text-xs font-bold text-slate-500 dark:text-slate-400 uppercase tracking-wider">Detected Document Type:</span>
                      <span className="bg-red-100 dark:bg-red-900/40 text-red-800 dark:text-red-300 text-xs px-3 py-1 rounded-full font-extrabold border border-red-200/50 dark:border-red-800/40">
                        {detectedType}
                      </span>
                    </div>
                  )}
                </div>
              );
            })()}

            {/* Action buttons */}
            <div className="flex justify-end gap-3 pt-4">
              {file && (
                <button
                  onClick={() => setFile(null)}
                  className="rounded-lg border border-slate-200 px-4 py-2.5 text-sm font-semibold text-slate-600 hover:bg-slate-50 dark:border-slate-800 dark:text-slate-400 dark:hover:bg-slate-900"
                >
                  Clear File
                </button>
              )}
              <button
                onClick={handleUploadSubmit}
                disabled={!file}
                className="flex items-center space-x-1.5 rounded-lg bg-gradient-to-r from-primary-600 to-accent-600 px-6 py-2.5 text-sm font-bold text-white shadow-md hover:opacity-95 disabled:opacity-50 disabled:shadow-none"
              >
                <Sparkles className="h-4 w-4" />
                <span>Begin Interpretation</span>
              </button>
            </div>

          </div>
        )}

      </div>

    </div>
  );
};
export default UploadPage;
