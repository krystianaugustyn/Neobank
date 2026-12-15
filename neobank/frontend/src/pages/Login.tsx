import {useState} from "react";
import {apiFetch} from '../api/clients';

export default function Login({ onLoggedIn }: { onLoggedIn: (token: string) => void }) {

    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState("");

    async function handleLogin() {

        setError('')
        const response = await fetch('/api/auth/login', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({email, password}),
        })

        if (!response.ok) {
            setError('Wrong email or password!')
            return
        }

        const data = await apiFetch<{ accessToken: string }>('/api/auth/login', {
            method: 'POST',
            body: JSON.stringify({ email, password }),
        })
        onLoggedIn(data.accessToken)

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