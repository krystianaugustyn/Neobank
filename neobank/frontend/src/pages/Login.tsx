import {useState} from "react";
import {ApiError, apiFetch, setAuthToken} from '../api/clients';

export default function Login({ onLoggedIn }: { onLoggedIn: (token: string) => void }) {

    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState("");

    async function handleLogin() {
        setError("");
        try {
            const data = await apiFetch<{ accessToken: string }>("/api/auth/login", {
                method: "POST",
                body: JSON.stringify({ email, password }),
            });
            setAuthToken(data.accessToken);
            onLoggedIn(data.accessToken);
        } catch (e) {
            if (e instanceof ApiError) setError(e.message);
            else setError("Nie udało się połączyć z serwerem");
        }
    }

    return (
        <div>
            <input value={email} onChange={e => setEmail(e.target.value)} placeholder="E-mail" />
            <input type="password" value={password} onChange={e => setPassword(e.target.value)} placeholder="Hasło" />
            <button onClick={handleLogin}>Zaloguj</button>
            {error && <p>{error}</p>}
        </div>
    )

}


