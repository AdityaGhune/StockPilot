
import { useNavigate } from "react-router-dom";
import { Bell, LogOut, UserCircle } from "lucide-react";
import { useAuth } from "../../context/AuthContext";
import toast from "react-hot-toast";

function Topbar() {
    const { user, logout } = useAuth();
    const navigate = useNavigate();

    const handleLogout = () => {
        logout();
        toast.success("Logged out successfully");
        navigate("/login");
    };

    return (
        <header className="h-20 bg-slate-900 border-b border-slate-800 px-6 flex items-center justify-between">
            <div>
                <h2 className="text-lg font-semibold text-white">
                    Inventory Management
                </h2>
                <p className="text-xs text-slate-400">
                    Manage your business operations
                </p>
            </div>

            <div className="flex items-center gap-5">
                <button className="text-slate-400 hover:text-white">
                    <Bell size={20} />
                </button>

                <div className="hidden sm:flex items-center gap-3">
                    <UserCircle size={30} className="text-blue-400" />

                    <div>
                        <p className="text-sm text-white font-medium">
                            {user?.name}
                        </p>
                        <p className="text-xs text-slate-400">
                            {user?.role}
                        </p>
                    </div>
                </div>

                <button
                    onClick={handleLogout}
                    className="flex items-center gap-2 text-slate-400 hover:text-red-400 transition"
                    title="Logout"
                >
                    <LogOut size={19} />
                    <span className="hidden sm:inline text-sm">Logout</span>
                </button>
            </div>
        </header>
    );
}

export default Topbar;
