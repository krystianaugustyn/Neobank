export type Account = {
    id: string;
    balance: number;
    currency: string;
};

export type Page<T> = {
    items: T[];
    page: number;
    size: number;
    totalElements: number;
};

export type TransferItem = {
    id: string;
    fromAccountId: string;
    toAccountId: string;
    amount: number;
    currency: string;
    status: string;
    createdAt: string;
    direction: string;
};

export type NotificationItem = {
    id: string;
    type: string;
    message: string;
    read: boolean;
    createdAt: string;
};

export type ExchangeResponse = {
    fromAmount: number;
    fromCurrency: string;
    toAmount: number;
    toCurrency: string;
    rate: number;
};