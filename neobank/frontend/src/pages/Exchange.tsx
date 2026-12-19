import {type FormEvent, useRef, useState} from "react";
import {ApiError, apiFetch, getErrorMessage} from "../api/clients.ts";
import type { Account, ExchangeResponse } from "../types.ts"
import {useFetch} from "../hook/useFetch.ts";

export default function Exchange() {

    const { data, loading: loadingAccounts, error: loadError } =
        useFetch<Account[]>("/api/accounts");
    const accounts = data ?? [];

    const [error, setError] = useState("");
    const [submitting, setSubmitting] = useState(false);
    const [success, setSuccess] = useState("");

    const [selectedFrom, setSelectedFrom] = useState("");
    const [selectedTo, setSelectedTo] = useState("");

    const fromAccountId = selectedFrom || accounts[0]?.id || "";
    const toAccountId = selectedTo || accounts[1]?.id || "";

    const [amount, setAmount] = useState("");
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

        const from = accounts.find((a) => a.id === fromAccountId);
        const to = accounts.find((a) => a.id === toAccountId);
        if (from && to && from.currency === to.currency) {
            setError("Accounts must have different currencies");
            return;
        }

        setSubmitting(true);

        try {
            const result = await apiFetch<ExchangeResponse>("/api/exchanges", {
                method: "POST",
                headers: {"Idempotency-Key": idempotencyKey.current},
                body: JSON.stringify({
                    fromAccountId,
                    toAccountId,
                    amount: Number(amount)
                })
            });

            setSuccess(
                `Exchanged ${result.fromAmount} ${result.fromCurrency} ` +
                `to ${result.toAmount} ${result.toCurrency} (rate ${result.rate})`
            );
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
            setSubmitting(false);
        }

    }

    if (loadingAccounts) return <p>Loading…</p>;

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
            <select id="to" value={toAccountId}
                    onChange={event => {setSelectedTo(event.target.value)}}>
                {accounts.map((a) => (
                    <option key={a.id} value={a.id}>
                        {a.id.slice(0, 8)}… ({a.balance} {a.currency})
                    </option>
                ))}
            </select>

            <label htmlFor="amount">Transfer amount: </label>
            <input type="number" id="amount" value={amount} step={"0.01"}
                   onChange={event => {setAmount(event.target.value)}}/>

            {(error || loadError) && <p>{error || loadError}</p>}
            {success && <p>{success}</p>}

            <button type={"submit"} disabled={submitting}>
                {submitting ? "Sending..." : "Send"}
            </button>

        </form>
    )

}