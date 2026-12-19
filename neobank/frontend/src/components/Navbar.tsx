import {Link, useNavigate} from "react-router-dom";
import {useAuth} from "../auth/AuthContext.tsx";

export default function Navbar() {

    const { logout } = useAuth();
    const navigate = useNavigate();

    function handleLogOut() {
        logout();
        navigate("/login");
    }
    
    return (
        <nav>
            <Link to="/accounts">Konta</Link>
            <Link to="/exchange">Wymiany</Link>
            <Link to="/history">Historia</Link>
            <Link to="/notifications">Powiadomienia</Link>
            <Link to="/transfer">Transfery</Link>

            <button onClick={handleLogOut}>Log out</button>
        </nav>
    )
}