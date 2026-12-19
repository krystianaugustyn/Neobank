import {createContext, type ReactNode, useContext, useEffect, useState} from "react";
import {setAuthToken, setOnUnauthorized} from "../api/clients.ts";

interface AuthContextValue {
    token: string | null;
    login: (token: string) => void;
    logout: () => void;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export default function AuthProvider({ children }: { children: ReactNode }) {

    const [token, setToken] = useState<string | null>(() => {
        const saved = localStorage.getItem("token");
        setAuthToken(saved);
        return saved;
    })

    function login(newToken : string) {
        localStorage.setItem("token", newToken);
        setAuthToken(newToken);
        setToken(newToken);
    }

    function logout() {
        localStorage.removeItem("token");
        setAuthToken(null);
        setToken(null);
    }

    useEffect(() => {
        setOnUnauthorized(logout);
    }, []);

    return (
        <AuthContext.Provider value={{ token, login, logout }}>
            {children}
        </AuthContext.Provider>
    );

}

export function useAuth() {
    const ctx = useContext(AuthContext);
    if (!ctx) throw new Error("useAuth musi być użyty wewnątrz AuthProvider");
    return ctx;
}