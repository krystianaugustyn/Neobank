import {useEffect, useState} from "react";
import {ApiError, apiFetch} from "../api/clients.ts";

type TransferItem = {
    id: string,
    fromAccountId: string,
    toAccountId: string,
    amount: number,
    currency: string,
    status: string,
    createdAt: string,
    direction: string
}

type Page = {
    items: TransferItem[],
    page: number,
    size: number,
    totalElements: number
}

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
                const data = await apiFetch<Page>(`/api/transfers?page=${page}&size=10`);
                setItems(data.items ?? []);
                setTotalPages(Math.ceil(data.totalElements / data.size))
            } catch (exception) {
                if (exception instanceof ApiError) setError(exception.message);
                else setError("Can not conenct to the server!");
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
                                {new Intl.NumberFormat("pl-PL", {
                                    style: "currency",
                                    currency: item.currency,
                                }).format(item.amount)}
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