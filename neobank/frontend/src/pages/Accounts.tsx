import {type FormEvent, useEffect, useState} from "react";
import {ApiError, apiFetch} from "../api/clients.ts";

type Account = {
    id: string,
    balance: number,
    currency: string
}

const CURRENCIES = ["PLN", "USD", "EUR"];

export default function Accounts() {

    const [accounts, setAccounts] = useState<Account[]>([]);
    const [loading, setLoading] = useState<boolean>(true);
    const [error, setError] = useState<string>("");

    const [currency, setCurrency] = useState(CURRENCIES[0]);
    const [createError, setCreateError] = useState("");
    const [creating, setCreating] = useState(false);

    useEffect(() => {

        async function load() {
            setError("");

            try {
                const data = await apiFetch<Account[]>("/api/accounts", {
                    method: "GET"
                })

                setAccounts(data);

            } catch (exception) {
                if (exception instanceof ApiError) setError(exception.message);
                else setError("Nie udało się połączyć z serwerem");
            } finally {
                setLoading(false);
            }
        }

        load();

    }, []);

    async function handleCreate(e: FormEvent<HTMLFormElement>) {
        e.preventDefault();
        setCreateError("");
        setCreating(true);

        try {
            const response = await apiFetch("/api/accounts", {
                method: "POST",
                body: JSON.stringify({ currency })
            })

            setAccounts((prev) => [...prev, {id: crypto.randomUUID(), balance: 0, currency: currency}]);
        } catch (exception) {
            if (exception instanceof ApiError) setError(exception.message);
            else setError("Can not connect to the server!");
        } finally {
            setCreating(false);
        }
    }

    if (loading) return <p>Loading...</p>;
    if (error) return <p>{error}</p>;
    if (accounts.length === 0) return <p>You do not have any accounts.</p>;

    return (
        <div>
            <form onSubmit={handleCreate}>
                <label htmlFor="currency">Currency: </label>
                <select id="currency" value={currency}
                        onChange={(e) => setCurrency(e.target.value)}>
                    {CURRENCIES.map((curr) => (
                        <option key={curr} value={curr}>{curr}</option>
                    ))}
                </select>
                <button type="submit" disabled={creating}>
                    {creating ? "Creating..." : "Create new account"}
                </button>
            </form>
            {createError && <p style={{ color: "red" }}>{createError}</p>}

            {loading && <p>Loading...</p>}
            {error && <p style={{ color: "red" }}>{error}</p>}
            {!loading && !error && accounts.length === 0 && (
                <p>You do not have any accounts.</p>
            )}

            <ul>
                {accounts.map((a) => (
                    <li key={a.id}>
                        Konto #{a.id}:{" "}
                        {new Intl.NumberFormat("pl-PL", {
                            style: "currency",
                            currency: a.currency,
                        }).format(a.balance)}
                    </li>
                ))}
            </ul>
        </div>
    );
}