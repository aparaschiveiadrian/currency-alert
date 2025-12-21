import { useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import client from '@/api/client';
import type { Alert, CreateAlertRequest } from '@/types';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { Bell, Trash2, AlertTriangle, CheckCircle2, Activity, ArrowUpRight, ArrowDownRight, CircleOff, Clock } from 'lucide-react';
import { motion, AnimatePresence } from 'framer-motion';
import { Link } from 'react-router-dom';

type FilterType = 'ALL' | 'ACTIVE' | 'TRIGGERED';

export default function DashboardPage() {
    const [alerts, setAlerts] = useState<Alert[]>([]);
    const [loading, setLoading] = useState(true);
    const [filter, setFilter] = useState<FilterType>('ALL');

    const fetchAlerts = async () => {
        try {
            const response = await client.get<any>('/alerts');
            // Handle page response or direct list depending on backend
            let data = [];
            if (response.data && Array.isArray(response.data.alerts)) {
                data = response.data.alerts;
            } else if (Array.isArray(response.data)) {
                data = response.data;
            }
            setAlerts(data);
        } catch (error) {
            console.error('Failed to fetch alerts', error);
            setAlerts([]);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchAlerts();
        // Refresh alerts periodically to catch triggers
        const interval = setInterval(fetchAlerts, 150000); // 15 sec refresh
        return () => clearInterval(interval);
    }, []);

    const deleteAlert = async (id: string) => {
        setAlerts(prev => prev.filter(a => a.id !== id));
        try {
            await client.delete(`/alerts/${id}`);
        } catch (error) {
            fetchAlerts();
        }
    };

    const filteredAlerts = alerts.filter(a => {
        if (filter === 'ALL') return true;
        if (filter === 'ACTIVE') return a.active;
        if (filter === 'TRIGGERED') return !a.active; // Assuming inactive means triggered or cancelled. We check triggeredAt for specifics.
        return true;
    });

    return (
        <div className="space-y-8 max-w-5xl mx-auto pb-10">
            {/* Header & Tabs */}
            <div className="flex flex-col md:flex-row justify-between items-end gap-6">
                <div>
                    <h1 className="text-4xl font-bold tracking-tight text-[#1d1d1f] dark:text-[#f5f5f7] mb-2">My Alerts</h1>
                    <p className="text-[#86868b] text-lg">Stay updated with your price targets.</p>
                </div>

                <div className="bg-[#e5e5ea] dark:bg-[#1c1c1e] p-1 rounded-xl flex items-center font-medium text-sm">
                    {(['ALL', 'ACTIVE', 'TRIGGERED'] as FilterType[]).map((f) => (
                        <button
                            key={f}
                            onClick={() => setFilter(f)}
                            className={`px-4 py-1.5 rounded-lg transition-all duration-300 ${filter === f
                                    ? 'bg-white dark:bg-[#636366] text-black dark:text-white shadow-sm'
                                    : 'text-[#86868b] hover:text-[#1d1d1f] dark:hover:text-[#dbdbdb]'
                                }`}
                        >
                            {f.charAt(0) + f.slice(1).toLowerCase()}
                        </button>
                    ))}
                </div>
            </div>

            <div className="grid grid-cols-1 lg:grid-cols-12 gap-10">
                {/* Create Alert Panel */}
                <div className="lg:col-span-4 h-fit sticky top-28">
                    <motion.div
                        initial={{ opacity: 0, x: -20 }}
                        animate={{ opacity: 1, x: 0 }}
                        className="glass-card rounded-3xl p-6"
                    >
                        <CreateAlertForm onSuccess={fetchAlerts} />
                    </motion.div>
                </div>

                {/* Alerts List */}
                <div className="lg:col-span-8 space-y-4">
                    {loading && alerts.length === 0 ? (
                        <div className="flex justify-center py-20">
                            <Activity className="h-8 w-8 text-primary-500 animate-pulse" />
                        </div>
                    ) : filteredAlerts.length === 0 ? (
                        <motion.div
                            initial={{ opacity: 0, scale: 0.95 }}
                            animate={{ opacity: 1, scale: 1 }}
                            className="p-12 text-center rounded-3xl border border-dashed border-slate-300 dark:border-slate-700 bg-slate-50/50 dark:bg-slate-900/50"
                        >
                            <div className="w-16 h-16 bg-slate-100 dark:bg-slate-800 rounded-full flex items-center justify-center mx-auto mb-4">
                                <Bell className="h-8 w-8 text-slate-400" />
                            </div>
                            <h3 className="text-lg font-semibold text-[#1d1d1f] dark:text-white">No alerts found</h3>
                            <p className="text-[#86868b] mb-6">
                                {filter === 'ALL' ? 'Create a new alert to track market movements.' : `No ${filter.toLowerCase()} alerts.`}
                            </p>
                        </motion.div>
                    ) : (
                        <AnimatePresence mode="popLayout">
                            {filteredAlerts.map((alert) => (
                                <AlertCard key={alert.id} alert={alert} onDelete={() => deleteAlert(alert.id)} />
                            ))}
                        </AnimatePresence>
                    )}
                </div>
            </div>
        </div>
    );
}

function AlertCard({ alert, onDelete }: { alert: Alert, onDelete: () => void }) {
    // Determine status from boolean and date
    // Backend: active=true (Monitoring), active=false + triggeredAt!=null (Triggered)
    const isTriggered = !alert.active && !!alert.triggeredAt;
    const isCancelled = !alert.active && !alert.triggeredAt;

    return (
        <motion.div
            layout
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            exit={{ opacity: 0, scale: 0.9 }}
            className={`
                relative p-5 rounded-3xl border shadow-sm transition-all duration-300 group
                ${isTriggered
                    ? 'bg-amber-50/80 dark:bg-amber-950/30 border-amber-200 dark:border-amber-900'
                    : isCancelled
                        ? 'bg-slate-50 dark:bg-slate-900/50 border-slate-200 dark:border-slate-800 opacity-75'
                        : 'bg-white dark:bg-[#1c1c1e] border-slate-100 dark:border-[#2c2c2e] hover:border-primary-200 dark:hover:border-primary-800 hover:shadow-lg'
                }
            `}
        >
            <div className="flex justify-between items-start">
                <div className="flex gap-4 items-center">
                    {/* Icon Status */}
                    <div className={`
                        w-12 h-12 rounded-2xl flex items-center justify-center text-xl font-bold transition-colors
                        ${isTriggered
                            ? 'bg-amber-500 text-white shadow-lg shadow-amber-500/30'
                            : isCancelled
                                ? 'bg-slate-200 dark:bg-slate-800 text-slate-500'
                                : 'bg-primary-50 dark:bg-primary-900/40 text-primary-600 dark:text-primary-400'
                        }
                    `}>
                        {isTriggered ? <AlertTriangle className="h-6 w-6" /> : isCancelled ? <CircleOff className="h-6 w-6" /> : <Activity className="h-6 w-6" />}
                    </div>

                    <div>
                        <div className="flex items-center gap-2">
                            <h3 className="text-lg font-bold text-[#1d1d1f] dark:text-white">
                                {alert.cryptoSymbol || 'ASSET'}
                            </h3>
                            {isTriggered && (
                                <span className="px-2 py-0.5 bg-amber-100 text-amber-700 dark:bg-amber-900/40 dark:text-amber-400 text-[10px] font-bold uppercase tracking-wider rounded-full">
                                    Triggered
                                </span>
                            )}
                            {isCancelled && (
                                <span className="px-2 py-0.5 bg-slate-200 text-slate-600 dark:bg-slate-800 dark:text-slate-400 text-[10px] font-bold uppercase tracking-wider rounded-full">
                                    Inactive
                                </span>
                            )}
                        </div>
                        <div className="text-sm text-[#86868b] flex items-center gap-1">
                            {isTriggered ? (
                                <>
                                    <Clock className="w-3 h-3 text-amber-600" />
                                    <span className="text-amber-700 dark:text-amber-500 font-medium">
                                        Triggered {new Date(alert.triggeredAt!).toLocaleString()}
                                    </span>
                                </>
                            ) : (
                                <>
                                    Created {new Date(alert.createdAt).toLocaleDateString()}
                                </>
                            )}
                        </div>
                    </div>
                </div>

                <Button variant="ghost" size="sm" onClick={onDelete} className="opacity-0 group-hover:opacity-100 transition-opacity text-slate-400 hover:text-red-500">
                    <Trash2 className="h-5 w-5" />
                </Button>
            </div>

            {/* Price Details */}
            <div className={`mt-5 flex items-center justify-between p-3 rounded-2xl border ${isTriggered ? 'bg-amber-100/50 dark:bg-amber-900/20 border-amber-200/50' : 'bg-slate-50/50 dark:bg-white/5 border-slate-100/50 dark:border-white/5'}`}>
                <div className="flex items-center gap-3">
                    <div className={`
                        p-2 rounded-xl flex items-center justify-center 
                        ${alert.direction === 'ABOVE' ? 'bg-green-100 text-green-600 dark:bg-green-900/20' : 'bg-red-100 text-red-600 dark:bg-red-900/20'}
                     `}>
                        {alert.direction === 'ABOVE' ? <ArrowUpRight className="h-5 w-5" /> : <ArrowDownRight className="h-5 w-5" />}
                    </div>
                    <div>
                        <div className="text-xs font-semibold uppercase text-[#86868b] tracking-wider">Target</div>
                        <div className="text-sm font-medium text-[#1d1d1f] dark:text-white">
                            Goes {alert.direction === 'ABOVE' ? 'above' : 'below'}
                        </div>
                    </div>
                </div>

                <div className="text-right">
                    <div className="text-xs font-semibold uppercase text-[#86868b] tracking-wider">Price</div>
                    <div className="text-xl font-mono font-bold text-[#1d1d1f] dark:text-white">
                        ${alert.targetRate.toLocaleString()}
                    </div>
                </div>
            </div>

            {isTriggered && (
                <div className="mt-3 p-2.5 rounded-xl bg-white dark:bg-black/20 border border-amber-200/50 dark:border-amber-900/30 text-xs text-amber-800 dark:text-amber-400 flex items-start gap-2 shadow-sm">
                    <CheckCircle2 className="h-4 w-4 shrink-0 mt-0.5 text-amber-500" />
                    <div className="leading-snug">
                        <strong>Alert fired:</strong> The price of {alert.cryptoSymbol} hit your target on {new Date(alert.triggeredAt!).toLocaleTimeString()}.
                    </div>
                </div>
            )}
        </motion.div>
    );
}

function CreateAlertForm({ onSuccess }: { onSuccess: () => void }) {
    const { register, handleSubmit, reset } = useForm<CreateAlertRequest>();
    const [isLoading, setIsLoading] = useState(false);

    const onSubmit = async (data: CreateAlertRequest) => {
        setIsLoading(true);
        try {
            await client.post('/alerts', data);
            reset();
            onSuccess();
        } catch (error) {
            // handle error
        } finally {
            setIsLoading(false);
        }
    };

    return (
        <div>
            <div className="mb-6">
                <h3 className="font-bold text-xl text-[#1d1d1f] dark:text-white mb-1">New Alert</h3>
                <p className="text-sm text-[#86868b]">Set a price target to get notified.</p>
            </div>

            <div className="text-xs bg-primary-50 dark:bg-primary-900/20 text-primary-700 dark:text-primary-300 p-3 rounded-xl mb-6">
                <strong>Tip:</strong> Use the <Link to="/market" className="underline hover:text-primary-800">Market</Link> view to select assets easily.
            </div>

            <form onSubmit={handleSubmit(onSubmit)} className="space-y-5">
                <Input
                    label="Asset ID (UUID)"
                    placeholder="e.g. bitcoin"
                    {...register('assetId', { required: true })}
                />

                <Input
                    label="Target Price ($)"
                    type="number"
                    step="0.00000001"
                    {...register('targetRate', { required: true })}
                />

                <div>
                    <label className="block text-sm font-semibold text-[#1d1d1f] dark:text-[#f5f5f7] mb-2">When price is</label>
                    <div className="grid grid-cols-2 gap-3">
                        <label className="cursor-pointer">
                            <input type="radio" value="ABOVE" {...register('direction')} className="peer sr-only" defaultChecked />
                            <div className="h-10 rounded-xl border border-slate-200 dark:border-slate-700 flex items-center justify-center text-sm font-medium text-[#86868b] peer-checked:bg-primary-600 peer-checked:text-white peer-checked:border-transparent transition-all">
                                Above
                            </div>
                        </label>
                        <label className="cursor-pointer">
                            <input type="radio" value="BELOW" {...register('direction')} className="peer sr-only" />
                            <div className="h-10 rounded-xl border border-slate-200 dark:border-slate-700 flex items-center justify-center text-sm font-medium text-[#86868b] peer-checked:bg-primary-600 peer-checked:text-white peer-checked:border-transparent transition-all">
                                Below
                            </div>
                        </label>
                    </div>
                </div>

                <Button type="submit" className="w-full" size="lg" isLoading={isLoading}>
                    Create Alert
                </Button>
            </form>
        </div>
    );
}
