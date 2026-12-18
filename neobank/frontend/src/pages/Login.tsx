import {useState} from "react";
import {ApiError, apiFetch} from '../api/clients';
import {useAuth} from "../auth/AuthContex.tsx";
import {useNavigate} from "react-router-dom";

export default function Login() {

    const { login } = useAuth()
    const navigate = useNavigate()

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

            login(data.accessToken)
            navigate('/accounts')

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


