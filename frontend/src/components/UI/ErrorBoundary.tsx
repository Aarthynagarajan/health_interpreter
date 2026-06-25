import { Component, type ErrorInfo, type ReactNode } from 'react';
import { AlertOctagon } from 'lucide-react';

interface Props {
  children?: ReactNode;
}

interface State {
  hasError: boolean;
}

export class ErrorBoundary extends Component<Props, State> {
  public state: State = {
    hasError: false
  };

  public static getDerivedStateFromError(_: Error): State {
    return { hasError: true };
  }

  public componentDidCatch(error: Error, errorInfo: ErrorInfo) {
    console.error("Uncaught error:", error, errorInfo);
  }

  public render() {
    if (this.state.hasError) {
      return (
        <div className="flex min-h-screen flex-col items-center justify-center bg-slate-55 px-4 text-center dark:bg-slate-950">
          <div className="rounded-2xl bg-white p-8 shadow-xl border border-red-100 max-w-md dark:bg-slate-900 dark:border-slate-800">
            <AlertOctagon className="h-12 w-12 text-red-500 mx-auto mb-4" />
            <h2 className="text-2xl font-extrabold text-slate-850 dark:text-slate-100 mb-2">Something went wrong</h2>
            <p className="text-slate-500 dark:text-slate-400 text-sm mb-6">
              The application encountered an unexpected interface error. Try refreshing the page.
            </p>
            <button
              onClick={() => window.location.reload()}
              className="w-full rounded-lg bg-primary-600 py-2.5 text-sm font-semibold text-white shadow-md hover:bg-primary-700"
            >
              Reload application
            </button>
          </div>
        </div>
      );
    }

    return this.props.children;
  }
}
export default ErrorBoundary;
