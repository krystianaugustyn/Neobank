import {useEffect, useState} from "react";
import {ApiError, apiFetch} from "../api/clients.ts";

type Account = {
    id: number,
    balance: number,
    currency: string
}

export default function Accounts() {

    const [accounts, setAccounts] = useState<Account[]>([]);
    const [loading, setLoading] = useState<boolean>(true);
    const [error, setError] = useState<string>("");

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

    if (loading) return <p>Loading...</p>;
    if (error) return <p>{error}</p>;
    if (accounts.length === 0) return <p>You do not have any accounts.</p>;

    return (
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
    )
}