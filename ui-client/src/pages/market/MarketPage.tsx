import { useEffect, useState, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import client from '@/api/client';
import type { CryptoAsset, Page } from '@/types';
import { Search, ChevronLeft, ChevronRight, Loader2, TrendingUp, Circle } from 'lucide-react';
import { motion, AnimatePresence } from 'framer-motion';

// Mock function to generate a smooth random SVG path for visual flair
const generateSparkline = (id: string) => {
    // Deterministic pseudo-random based on ID char codes
    const seed = id.split('').reduce((a, c) => a + c.charCodeAt(0), 0);
    const points = [];
    for (let i = 0; i < 10; i++) {
        const y = 20 + Math.sin((seed + i) * 0.5) * 10 + (Math.random() * 5);
        points.push(`${i * 10},${y}`);
    }
    return `M0,20 L${points.join(' L')}`;
};

// Component to handle Icon with fallback
const AssetIcon = ({ symbol, name }: { symbol: string; name: string }) => {
    const [error, setError] = useState(false);
    const url = `https://assets.coincap.io/assets/icons/${symbol.toLowerCase()}@2x.png`;

    if (error) {
        return (
            <div className="w-12 h-12 rounded-full bg-slate-100 dark:bg-slate-800 flex items-center justify-center text-lg font-bold text-slate-500 dark:text-slate-400 shadow-sm border border-slate-200 dark:border-slate-700">
                {symbol.substring(0, 2)}
            </div>
        );
    }

    return (
        <img
            src={url}
            alt={name}
            onError={() => setError(true)}
            className="w-12 h-12 rounded-full shadow-md hover:scale-110 transition-transform duration-300"
        />
    );
};

export default function MarketPage() {
    const [assets, setAssets] = useState<CryptoAsset[]>([]);
    const [loading, setLoading] = useState(true);
    const [search, setSearch] = useState('');
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const navigate = useNavigate();

    const fetchAssets = useCallback(async () => {
        // Keep loading true only on first load/page change, not silent refreshes if we implemented them
        if (assets.length === 0) setLoading(true);

        try {
            let url = `/assets?page=${page}&size=10`;
            if (search.trim()) {
                url = `/assets/search?query=${search}&page=${page}&size=10`;
            }

            const response = await client.get<Page<CryptoAsset>>(url);
            setAssets(response.data.content);
            setTotalPages(response.data.totalPages);
        } catch (error) {
            console.error('Failed to fetch assets', error);
        } finally {
            setLoading(false);
        }
    }, [page, search]);

    useEffect(() => {
        setPage(0);
    }, [search]);

    useEffect(() => {
        fetchAssets();
        // Auto-refresh every 10 seconds for "Live" feel
        const interval = setInterval(fetchAssets, 10000);
        return () => clearInterval(interval);
    }, [fetchAssets]);

    const featuredAssets = !search && page === 0 ? assets.slice(0, 3) : [];
    const listAssets = !search && page === 0 ? assets.slice(3) : assets;

    return (
        <div className="space-y-8 max-w-6xl mx-auto pb-10">
            {/* Header Section */}
            <div className="flex flex-col md:flex-row justify-between items-end gap-6 px-2">
                <div>
                    <div className="flex items-center gap-3 mb-1">
                        <h1 className="text-5xl font-bold tracking-tight text-[#1d1d1f] dark:text-[#f5f5f7]">
                            Market
                        </h1>
                        <div className="flex items-center gap-1.5 px-3 py-1 rounded-full bg-green-100 dark:bg-green-900/30 text-green-700 dark:text-green-400 text-xs font-bold uppercase tracking-wider animate-pulse">
                            <Circle className="w-2 h-2 fill-current" />
                            Live
                        </div>
                    </div>
                    <p className="text-[#86868b] text-xl font-medium">
                        Discover top performers & trends.
                    </p>
                </div>

                <div className="w-full md:w-80 relative group">
                    <Search className="absolute left-4 top-3.5 h-5 w-5 text-[#86868b] group-focus-within:text-primary-500 transition-colors" />
                    <input
                        type="text"
                        className="block w-full pl-12 pr-4 py-3 rounded-2xl border-none bg-white dark:bg-[#1c1c1e] text-[#1d1d1f] dark:text-white placeholder-[#86868b] focus:ring-0 shadow-sm focus:shadow-lg transition-all text-base"
                        placeholder="Search coin..."
                        value={search}
                        onChange={(e) => setSearch(e.target.value)}
                    />
                </div>
            </div>

            {/* Hero / Featured Section (Only on first page */}
            {/* Featured Section */}
            <AnimatePresence>
                {(loading && page === 0 && !search) ? (
                    // Skeleton for Featured
                    <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
                        {[1, 2, 3].map(i => (
                            <div key={i} className="h-48 bg-slate-200 dark:bg-slate-800/50 rounded-[32px] animate-pulse" />
                        ))}
                    </div>
                ) : (featuredAssets.length > 0 && (
                    <motion.div
                        initial={{ opacity: 0, height: 0 }}
                        animate={{ opacity: 1, height: 'auto' }}
                        exit={{ opacity: 0, height: 0 }}
                        className="grid grid-cols-1 md:grid-cols-3 gap-6"
                    >
                        {featuredAssets.map((asset, i) => (
                            // ... existing featured card logic ...
                            <motion.div
                                key={asset.id}
                                initial={{ opacity: 0, y: 20 }}
                                animate={{ opacity: 1, y: 0 }}
                                transition={{ delay: i * 0.1 }}
                                whileHover={{ scale: 1.03, y: -5 }}
                                onClick={() => navigate(`/market/${asset.code}`)}
                                className="relative overflow-hidden cursor-pointer rounded-[32px] p-6 h-48 flex flex-col justify-between text-white shadow-xl hover:shadow-2xl transition-all duration-300"
                                style={{
                                    background: i === 0
                                        ? 'linear-gradient(135deg, #FF9966 0%, #FF5E62 100%)' // Orange/Red
                                        : i === 1
                                            ? 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' // Blue/Cyan
                                            : 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' // Purple
                                }}
                            >
                                {/* Decorative Sparkline Overlay */}
                                <svg className="absolute bottom-0 left-0 w-full h-24 opacity-30 pointer-events-none" viewBox="0 0 90 40" preserveAspectRatio="none">
                                    <path d={generateSparkline(asset.id)} fill="none" stroke="white" strokeWidth="2" strokeLinecap="round" />
                                    <path d={`${generateSparkline(asset.id)} V 50 H 0 Z`} fill="white" stroke="none" opacity="0.2" />
                                </svg>

                                <div className="relative z-10 flex justify-between items-start">
                                    <div>
                                        <span className="text-white/80 font-bold tracking-wide text-sm">{asset.code}</span>
                                        <h3 className="text-2xl font-bold">{asset.name}</h3>
                                    </div>
                                </div>

                                <div className="relative z-10">
                                    <div className="text-3xl font-bold tracking-tight">
                                        ${asset.priceUsd.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}
                                    </div>
                                </div>
                            </motion.div>
                        ))}
                    </motion.div>
                ))}
            </AnimatePresence>

            {/* Main List */}
            <div className="flex flex-col gap-4">
                {loading ? (
                    // Skeleton for List
                    Array(5).fill(0).map((_, i) => (
                        <div key={i} className="h-24 bg-white dark:bg-[#1c1c1e] rounded-3xl border border-transparent p-5 pl-7 flex items-center justify-between shadow-sm animate-pulse">
                            <div className="flex items-center gap-5">
                                <div className="w-12 h-12 rounded-full bg-slate-100 dark:bg-slate-800" />
                                <div className="space-y-2">
                                    <div className="h-4 w-32 bg-slate-100 dark:bg-slate-800 rounded-lg" />
                                    <div className="h-3 w-16 bg-slate-100 dark:bg-slate-800 rounded-lg" />
                                </div>
                            </div>
                        </div>
                    ))
                ) : listAssets.length > 0 ? (
                    listAssets.map((asset, index) => (
                        <motion.div
                            initial={{ opacity: 0, x: -10 }}
                            animate={{ opacity: 1, x: 0 }}
                            transition={{ delay: index * 0.05 }}
                            key={asset.id}
                            onClick={() => navigate(`/market/${asset.code}`)}
                            className="group relative bg-white dark:bg-[#1c1c1e] rounded-3xl p-4 sm:p-5 pl-4 sm:pl-6 flex items-center justify-between cursor-pointer border border-transparent shadow-md hover:shadow-xl dark:shadow-none dark:hover:bg-[#2c2c2e] hover:z-10 transition-all duration-300"
                        >
                            <div className="flex items-center gap-5">
                                <AssetIcon symbol={asset.code} name={asset.name} />

                                <div>
                                    <div className="font-bold text-lg text-[#1d1d1f] dark:text-white transition-colors">
                                        {asset.name}
                                    </div>
                                    <div className="text-sm font-semibold text-[#86868b]">
                                        {asset.code}
                                    </div>
                                </div>
                            </div>

                            <div className="text-right pr-2">
                                <div className="text-lg font-mono font-bold text-[#1d1d1f] dark:text-white">
                                    ${asset.priceUsd.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 4 })}
                                </div>
                                <div className="text-xs text-green-500 flex items-center justify-end gap-1 font-semibold">
                                    <TrendingUp className="h-3 w-3" />
                                    Live
                                </div>
                            </div>
                        </motion.div>
                    ))
                ) : (
                    !loading && (
                        <div className="text-center py-20 text-[#86868b]">
                            No assets found.
                        </div>
                    )
                )}
            </div>

            {/* Footer Pagination */}
            <div className="flex justify-center items-center gap-8 mt-4 pt-4 border-t border-slate-100 dark:border-slate-800/50">
                <button
                    disabled={page === 0 || loading}
                    onClick={() => setPage(p => Math.max(0, p - 1))}
                    className="w-12 h-12 rounded-full bg-slate-100 dark:bg-[#2c2c2e] hover:bg-white hover:shadow-lg dark:hover:bg-[#3a3a3c] flex items-center justify-center transition-all disabled:opacity-30 text-[#1d1d1f] dark:text-white"
                >
                    <ChevronLeft className="h-6 w-6" />
                </button>
                <span className="text-sm font-semibold text-[#86868b] tracking-wider uppercase">
                    Page {page + 1}
                </span>
                <button
                    disabled={page >= totalPages - 1 || loading}
                    onClick={() => setPage(p => p + 1)}
                    className="w-12 h-12 rounded-full bg-slate-100 dark:bg-[#2c2c2e] hover:bg-white hover:shadow-lg dark:hover:bg-[#3a3a3c] flex items-center justify-center transition-all disabled:opacity-30 text-[#1d1d1f] dark:text-white"
                >
                    <ChevronRight className="h-6 w-6" />
                </button>
            </div>
        </div>
    );
}
