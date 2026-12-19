export function formatMoney(amount: number, currency: string): string {
    return new Intl.NumberFormat("pl-PL", { style: "currency", currency }).format(amount);
}

export function formatDate(iso: string): string {
    return new Date(iso).toLocaleString("pl-PL");
}