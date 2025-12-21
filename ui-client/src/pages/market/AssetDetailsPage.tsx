import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import client from '@/api/client';
import type { CryptoAsset, CreateAlertRequest } from '@/types';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { Modal } from '@/components/ui/Modal';
import { ArrowLeft, Bell, TrendingUp, TrendingDown, Clock, Loader2 } from 'lucide-react';

export default function AssetDetailsPage() {
    const { symbol } = useParams<{ symbol: string }>();
    const navigate = useNavigate();
    const [asset, setAsset] = useState<CryptoAsset | null>(null);
    const [loading, setLoading] = useState(true);
    const [isAlertModalOpen, setIsAlertModalOpen] = useState(false);

    useEffect(() => {
        const fetchAsset = async () => {
            try {
                const response = await client.get<CryptoAsset>(`/assets/${symbol}`);
                setAsset(response.data);
            } catch (error) {
                console.error('Asset not found', error);
                // navigate('/market'); // Redirect if not found? Or show error.
            } finally {
                setLoading(false);
            }
        };
        if (symbol) fetchAsset();
    }, [symbol]);

    if (loading) {
        return (
            <div className="flex h-64 items-center justify-center">
                <Loader2 className="h-8 w-8 animate-spin text-primary-500" />
            </div>
        );
    }

    if (!asset) {
        return <div className="text-center py-12">Asset not found.</div>;
    }

    return (
        <div className="max-w-4xl mx-auto space-y-6">
            <Button variant="ghost" className="pl-0 gap-2 hover:bg-transparent hover:text-primary-600" onClick={() => navigate('/market')}>
                <ArrowLeft className="h-4 w-4" /> Back to Market
            </Button>

            {/* Asset Header Card */}
            <div className="bg-white rounded-2xl p-8 shadow-xl shadow-slate-200/50 border border-slate-100 flex flex-col md:flex-row justify-between items-start md:items-center gap-6">
                <div>
                    <div className="flex items-center gap-3 mb-2">
                        <h1 className="text-4xl font-bold text-slate-900">{asset.name}</h1>
                        <span className="px-3 py-1 bg-slate-100 text-slate-600 rounded-full text-sm font-semibold tracking-wide">
                            {asset.code}
                        </span>
                    </div>
                    <div className="flex items-center gap-2 text-slate-500 text-sm">
                        <Clock className="h-4 w-4" />
                        Last updated: {new Date(asset.lastUpdated).toLocaleString()}
                    </div>
                </div>

                <div className="text-right">
                    <div className="text-5xl font-mono font-bold text-slate-900 tracking-tight">
                        ${asset.priceUsd.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}
                    </div>
                    <div className="mt-4">
                        <Button onClick={() => setIsAlertModalOpen(true)} className="w-full md:w-auto shadow-lg shadow-primary-500/20">
                            <Bell className="h-4 w-4 mr-2" />
                            Set Price Alert
                        </Button>
                    </div>
                </div>
            </div>

            {/* Stats Grid (Placeholder for more data if available later) */}
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div className="bg-white p-6 rounded-xl border border-slate-100 shadow-sm">
                    <h3 className="text-sm font-semibold text-slate-500 uppercase tracking-wider mb-2">Asset ID</h3>
                    <code className="bg-slate-50 p-2 rounded text-xs text-slate-700 block overflow-auto">
                        {asset.id}
                    </code>
                </div>
                {/* Add more stats here like Volume, Change 24h if backend provided it */}
            </div>

            {/* Create Alert Modal */}
            <Modal
                isOpen={isAlertModalOpen}
                onClose={() => setIsAlertModalOpen(false)}
                title={`Set Alert for ${asset.name}`}
            >
                <CreateAlertForm
                    asset={asset}
                    onClose={() => setIsAlertModalOpen(false)}
                    onSuccess={() => {
                        setIsAlertModalOpen(false);
                        navigate('/alerts'); // Go to dashboard to see created alert
                    }}
                />
            </Modal>
        </div>
    );
}

function CreateAlertForm({ asset, onClose, onSuccess }: { asset: CryptoAsset, onClose: () => void, onSuccess: () => void }) {
    const { register, handleSubmit, formState: { errors } } = useForm<CreateAlertRequest>({
        defaultValues: {
            assetId: asset.id,
            targetRate: asset.priceUsd, // Default to current price for ease
            direction: 'ABOVE'
        }
    });
    const [isLoading, setIsLoading] = useState(false);

    const onSubmit = async (data: CreateAlertRequest) => {
        setIsLoading(true);
        try {
            await client.post('/alerts', data);
            onSuccess();
        } catch (error) {
            alert('Failed to set alert.');
            setIsLoading(false);
        }
    };

    return (
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
            <input type="hidden" {...register('assetId')} />

            <div className="bg-slate-50 p-4 rounded-lg mb-4">
                <p className="text-sm text-slate-500">Current Price</p>
                <p className="text-lg font-mono font-bold text-slate-900">
                    ${asset.priceUsd.toLocaleString('en-US', { minimumFractionDigits: 2 })}
                </p>
            </div>

            <Input
                label="Target Price ($)"
                type="number"
                step="0.00000001"
                {...register('targetRate', { required: 'Target price is required' })}
            />

            <div>
                <label className="block text-sm font-medium text-slate-700 mb-1.5">Condition</label>
                <div className="grid grid-cols-2 gap-3">
                    <label className="cursor-pointer">
                        <input type="radio" value="ABOVE" {...register('direction')} className="peer sr-only" />
                        <div className="p-3 border rounded-lg text-center peer-checked:bg-green-50 peer-checked:border-green-500 peer-checked:text-green-700 transition-all hover:bg-slate-50 flex flex-col items-center gap-1">
                            <TrendingUp className="h-5 w-5" />
                            <span className="text-sm font-medium">Above</span>
                        </div>
                    </label>
                    <label className="cursor-pointer">
                        <input type="radio" value="BELOW" {...register('direction')} className="peer sr-only" />
                        <div className="p-3 border rounded-lg text-center peer-checked:bg-red-50 peer-checked:border-red-500 peer-checked:text-red-700 transition-all hover:bg-slate-50 flex flex-col items-center gap-1">
                            <TrendingDown className="h-5 w-5" />
                            <span className="text-sm font-medium">Below</span>
                        </div>
                    </label>
                </div>
            </div>

            <div className="flex gap-3 pt-4">
                <Button type="button" variant="ghost" onClick={onClose} className="flex-1">Cancel</Button>
                <Button type="submit" className="flex-1" disabled={isLoading}>
                    {isLoading ? 'Creating...' : 'Create Alert'}
                </Button>
            </div>
        </form>
    );
}
