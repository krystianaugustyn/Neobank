import {type FormEvent, useRef, useState} from "react";
import {ApiError, apiFetch, getErrorMessage} from "../api/clients.ts";
import type { Account } from "../types.ts"
import {useFetch} from "../hook/useFetch.ts";

export default function Transfer() {

    const { data, error: loadError } = useFetch<Account[]>("/api/accounts");
    const accounts = data ?? [];

    const [selectedFrom, setSelectedFrom] = useState("");
    const fromAccountId = selectedFrom || accounts[0]?.id || "";

    const [toAccountId, setToAccountId] = useState("");
    const [amount, setAmount] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);
    const [success, setSuccess] = useState("");
    const idempotencyKey = useRef(crypto.randomUUID());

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
                idempotencyKey.current = crypto.randomUUID();
                if (exception.status === 404) setError("Account not found");
                else if (exception.status === 429) setError("Too many attempts, try again later");
                else setError(exception.message);
            } else {
                setError(getErrorMessage(exception))
            }
        } finally {
            setLoading(false);
        }

    }

    return (
        <form onSubmit={handleSubmit}>

            <label htmlFor="from">From Account: </label>
            <select id="from" value={fromAccountId}
                   onChange={event => {setSelectedFrom(event.target.value)}}>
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

            {(error || loadError) && <p>{error || loadError}</p>}
            {success && <p>{success}</p>}

            <button type={"submit"} disabled={loading}>
                {loading ? "Sending..." : "Send"}
            </button>

        </form>
    );
}