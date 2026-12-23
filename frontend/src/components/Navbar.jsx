import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../features/auth/context/AuthContext";

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate("/login");
  };

  if (!user) return null;

  return (
    <nav className="navbar navbar-expand-lg navbar-dark bg-dark">
      <div className="container">
        <Link className="navbar-brand fw-semibold" to="/products">
          Product Management
        </Link>
        <div className="d-flex align-items-center gap-3 text-light">
          <span className="small">
            {user.username}{" "}
            <span className={`badge ${user.role === "ADMIN" ? "bg-warning text-dark" : "bg-secondary"}`}>
              {user.role}
            </span>
          </span>
          <button className="btn btn-outline-light btn-sm" onClick={handleLogout}>
            Logout
          </button>
        </div>
      </div>
    </nav>
  );
}
