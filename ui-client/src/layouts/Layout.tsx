import { type ReactNode } from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '@/context/AuthContext';
import { Navbar } from '@/components/layout/Navbar';

interface LayoutProps {
    children: ReactNode;
    requireAuth?: boolean;
}

export function Layout({ children, requireAuth = true }: LayoutProps) {
    const { isAuthenticated } = useAuth();

    if (requireAuth && !isAuthenticated) {
        return <Navigate to="/login" replace />;
    }

    return (
        <div className="min-h-screen bg-slate-50 dark:bg-[#0B0C15] font-sans text-slate-900 dark:text-slate-100 transition-colors duration-500">
            {isAuthenticated && <Navbar />}
            {/* Increased top padding to account for floating navbar */}
            <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-28 animate-in fade-in slide-in-from-bottom-4 duration-700">
                {children}
            </main>
        </div>
    );
}
