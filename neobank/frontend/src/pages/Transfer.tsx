import {type FormEvent, useEffect, useRef, useState} from "react";
import {ApiError, apiFetch} from "../api/clients.ts";

type Account = {
    id: string,
    balance: number,
    currency: string
}


export default function Transfer() {

    const [accounts, setAccounts] = useState<Account[]>([]);
    const [fromAccountId, setFromAccountId] = useState("");
    const [toAccountId, setToAccountId] = useState("");
    const [amount, setAmount] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);
    const [success, setSuccess] = useState("");
    const idempotencyKey = useRef(crypto.randomUUID());

    useEffect(() => {

        async function load() {

            try {
                const data = await apiFetch<Account[]>("/api/accounts", {
                    method: "GET"
                });

                setAccounts(data);
                if (data.length > 0) setFromAccountId(data[0].id);
            } catch(exception) {
                if (exception instanceof ApiError) setError(exception.message);
                else setError("Nie udało się połączyć z serwerem");
            }
        }

        load()

    }, []);

    async function handleSubmit(e: FormEvent<HTMLFormElement>) {
        e.preventDefault();

        setError("");
        setSuccess("");

        if (!fromAccountId || !toAccountId || !amount) {
            setError("Fill in all fields!");
            return;
        }
        if (fromAccountId === toAccountId) {
            setError("From account and to account have to be different");
            return;
        }
        if (Number(amount) <= 0) {
            setError("Amount should be more than 0!");
            return;
        }

        setLoading(true);

        try {
            await apiFetch<unknown>("/api/transfers", {
                method: "POST",
                headers: {"Idempotency-Key": idempotencyKey.current},
                body: JSON.stringify({
                    fromAccountId,
                    toAccountId,
                    amount: Number(amount),
                })
            })

            setSuccess("Transfer done!");
            setToAccountId("");
            setAmount("");
            idempotencyKey.current = crypto.randomUUID();
        } catch (exception) {
            if (exception instanceof ApiError) {
                if (exception.status === 404) setError("Account not found");
                else if (exception.status === 429) setError("Too many attempts, try again later");
                else setError(exception.message);
            } else {
                setError("Can not connect to the server!");
            }
        } finally {
            setLoading(false);
        }

    }

    return (
        <form onSubmit={handleSubmit}>

            <label htmlFor="from">From Account: </label>
            <select id="from" value={fromAccountId}
                   onChange={event => {setFromAccountId(event.target.value)}}>
                {accounts.map((a) => (
                    <option key={a.id} value={a.id}>
                        {a.id.slice(0, 8)}… ({a.balance} {a.currency})
                    </option>
                ))}
            </select>

            <label htmlFor="to">To Account: </label>
            <input type="text" id="to" value={toAccountId}
                   onChange={event => {setToAccountId(event.target.value)}}/>

            <label htmlFor="amount">Transfer amount: </label>
            <input type="number" id="amount" value={amount} step={"0.01"}
                   onChange={event => {setAmount(event.target.value)}}/>

            {error && <p>{error}</p>}
            {success && <p>{success}</p>}

            <button type={"submit"} disabled={loading}>
                {loading ? "Sending..." : "Send"}
            </button>

        </form>
    );
}