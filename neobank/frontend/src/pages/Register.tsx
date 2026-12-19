import { useState} from "react";
import type { FormEvent } from "react";
import {ApiError, apiFetch} from "../api/clients.ts";
import { useNavigate, Link } from "react-router-dom";


export default function Register() {

    const [fullName, setFullName] = useState("");
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [loading, setLoading] = useState(false);

    const navigate = useNavigate();
    const [error, setError] = useState("");


    async function handleSubmit(e: FormEvent<HTMLFormElement>) {
        e.preventDefault();
        setError("");
        setLoading(true);

        try {
            await apiFetch<unknown>("/api/auth/register", {
                method: "POST",
                body: JSON.stringify({ fullName, email, password })
            });

            navigate('/login')
        } catch (exception) {
            if (exception instanceof ApiError) setError(exception.message);
            else setError("Nie udało się połączyć z serwerem");
        } finally {
            setLoading(false);
        }
    }

    return (
        <form onSubmit={handleSubmit}>

            <label htmlFor="fullName">Full name:</label>
            <input type="text" id="fullName" name="fullName"
                   onChange={event => {setFullName(event.target.value)}}/>

            <label htmlFor="email">Email: </label>
            <input type="email" id="email" name="email"
                   onChange={event => {setEmail(event.target.value)}}/>

            <label htmlFor="password">Password:</label>
            <input type="password" id="password" name="password"
                   onChange={event => {setPassword(event.target.value)}}/>

            {error && <p style={{ color: "red" }}>{error}</p>}

            <button type="submit" disabled={loading}>
                {loading ? "Rejestruję…" : "Zarejestruj"}
            </button>

            <p>
                Masz już konto? <Link to="/login">Zaloguj się</Link>
            </p>

        </form>
    )
}