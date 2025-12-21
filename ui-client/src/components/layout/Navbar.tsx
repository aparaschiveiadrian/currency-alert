import { Link, useLocation } from 'react-router-dom';
import { useAuth } from '@/context/AuthContext';
import { useTheme } from '@/context/ThemeContext';
import { Bell, LayoutDashboard, LogOut, TrendingUp, Sun, Moon } from 'lucide-react';
import { Button } from '../ui/Button';

export function Navbar() {
    const { logout } = useAuth();
    const { theme, toggleTheme } = useTheme();
    const location = useLocation();

    const isActive = (path: string) => location.pathname.startsWith(path);
    const linkClass = (path: string) =>
        `flex items-center gap-2 px-3 py-2 rounded-full text-sm font-medium transition-all duration-300 ${isActive(path)
            ? 'bg-primary-50 text-primary-600 dark:bg-primary-500/10 dark:text-primary-400 shadow-sm'
            : 'text-slate-500 hover:text-slate-900 hover:bg-slate-50/80 dark:text-slate-400 dark:hover:text-slate-200 dark:hover:bg-slate-800/50'
        }`;

    return (
        <nav className="fixed top-0 left-0 right-0 z-50 px-4 py-4 pointer-events-none">
            <div className="max-w-7xl mx-auto pointer-events-auto">
                <div className="glass rounded-2xl px-6 h-16 flex justify-between items-center transition-all duration-500">
                    <div className="flex items-center gap-8">
                        <Link to="/" className="flex items-center gap-2 group">
                            <div className="bg-primary-600 p-1.5 rounded-lg text-white shadow-lg shadow-primary-500/30 group-hover:scale-110 transition-transform duration-300">
                                <TrendingUp className="h-5 w-5" />
                            </div>
                            <span className="text-lg font-bold bg-gradient-to-r from-slate-900 to-slate-600 dark:from-white dark:to-slate-400 bg-clip-text text-transparent">
                                CurrencyAlert
                            </span>
                        </Link>

                        <div className="hidden md:flex gap-2">
                            <Link to="/market" className={linkClass('/market')}>
                                <LayoutDashboard className="h-4 w-4" />
                                Market
                            </Link>
                            <Link to="/alerts" className={linkClass('/alerts')}>
                                <Bell className="h-4 w-4" />
                                Alerts
                            </Link>
                        </div>
                    </div>

                    <div className="flex items-center gap-3">
                        <button
                            onClick={toggleTheme}
                            className="p-2 rounded-full text-slate-500 hover:bg-slate-100 dark:text-slate-400 dark:hover:bg-slate-800 transition-colors"
                        >
                            {theme === 'light' ? <Moon className="h-4 w-4" /> : <Sun className="h-4 w-4" />}
                        </button>

                        <div className="h-6 w-px bg-slate-200 dark:bg-slate-700 mx-1"></div>

                        <Button
                            variant="ghost"
                            size="sm"
                            onClick={logout}
                            className="text-slate-500 hover:text-red-600 dark:text-slate-400 dark:hover:text-red-400"
                        >
                            <LogOut className="h-4 w-4 mr-2" />
                            Logout
                        </Button>
                    </div>
                </div>
            </div>
        </nav>
    );
}
