import {useEffect, useState} from "react";
import {ApiError, apiFetch, getErrorMessage} from "../api/clients.ts";
import type { TransferItem, Page } from "../types.ts"
import {formatMoney} from "../utils/format.ts";

export default function History() {

    const [items, setItems] = useState<TransferItem[]>([]);
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(true);
    const [totalPages, setTotalPages] = useState(0);
    const [page, setPage] = useState(0);

    useEffect(() => {

        async function load() {
            setError("");
            setLoading(true);

            try {
                const data = await apiFetch<Page<TransferItem>>(`/api/transfers?page=${page}&size=10`);
                setItems(data.items ?? []);
                setTotalPages(Math.ceil(data.totalElements / data.size))
            } catch (exception) {
                setError(getErrorMessage(exception))
            } finally {
                setLoading(false);
            }

        }

        load();

    }, [page]);

    if (error) return <p>{error}</p>

    return (
        <div>
            {loading && <p>Ładowanie…</p>}

            {!loading && items.length === 0 && <p>Brak transakcji.</p>}

            {items.length > 0 && (
                <table>
                    <thead>
                    <tr>
                        <th>Data</th>
                        <th>Kierunek</th>
                        <th>Z konta</th>
                        <th>Na konto</th>
                        <th>Kwota</th>
                        <th>Status</th>
                    </tr>
                    </thead>
                    <tbody>
                    {items.map((item) => (
                        <tr key={item.id}>
                            <td>{new Date(item.createdAt).toLocaleString("pl-PL")}</td>
                            <td>{item.direction}</td>
                            <td>{item.fromAccountId.slice(0, 8)}…</td>
                            <td>{item.toAccountId.slice(0, 8)}…</td>
                            <td>
                                {formatMoney(item.amount, item.currency)}
                            </td>
                            <td>{item.status}</td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            )}

            <button onClick={() => setPage((p) => p - 1)} disabled={page === 0}>
                Poprzednia
            </button>
            <span> Strona {page + 1} z {totalPages} </span>
            <button onClick={() => setPage((p) => p + 1)} disabled={page >= totalPages - 1}>
                Następna
            </button>
        </div>
    );

}