import { InputHTMLAttributes, forwardRef } from 'react';

interface InputProps extends InputHTMLAttributes<HTMLInputElement> {
    label?: string;
    error?: string;
}

const Input = forwardRef<HTMLInputElement, InputProps>(
    ({ className = '', label, error, ...props }, ref) => {
        return (
            <div className="w-full space-y-1.5">
                {label && (
                    <label className="text-sm font-semibold text-slate-700 dark:text-slate-300 ml-1">
                        {label}
                    </label>
                )}
                <input
                    ref={ref}
                    className={`
            flex h-11 w-full rounded-xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-950 px-3 py-2 text-sm 
            ring-offset-white dark:ring-offset-slate-950
            file:border-0 file:bg-transparent file:text-sm file:font-medium 
            placeholder:text-slate-400 dark:placeholder:text-slate-500
            focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary-500 focus-visible:ring-offset-2
            disabled:cursor-not-allowed disabled:opacity-50
            transition-all duration-200 shadow-sm
            ${error ? 'border-red-500 focus-visible:ring-red-500' : ''}
            ${className}
          `}
                    {...props}
                />
                {error && (
                    <p className="text-xs text-red-500 font-medium ml-1 animate-in slide-in-from-top-1 fade-in duration-200">{error}</p>
                )}
            </div>
        );
    }
);

Input.displayName = 'Input';

export { Input };
