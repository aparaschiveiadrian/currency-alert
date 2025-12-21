export interface User {
    email: string;
    token: string;
}

export interface AuthResponse {
    token: string;
}

export interface CryptoAsset {
    id: string; // UUID
    code: string;
    name: string;
    priceUsd: number;
    lastUpdated: string;
}

export interface Alert {
    id: string; // UUID
    email: string;
    cryptoSymbol: string; // Backend sends this!
    cryptoName?: string;
    targetRate: number;
    direction: 'ABOVE' | 'BELOW';
    active: boolean; // True = Monitoring, False = Triggered/Inactive
    createdAt: string;
    updatedAt?: string;
    triggeredAt?: string; // Date string or null
}

export interface CreateAlertRequest {
    assetId: string;
    targetRate: number;
    direction: 'ABOVE' | 'BELOW';
}

export interface Page<T> {
    content: T[];
    totalPages: number;
    totalElements: number;
    size: number;
    number: number; // current page
}
