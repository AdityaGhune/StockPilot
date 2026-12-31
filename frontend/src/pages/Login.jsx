
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { Eye, EyeOff, Package, Lock, Mail } from "lucide-react";
import toast from "react-hot-toast";
import { useAuth } from "../context/AuthContext";
import { Link } from "react-router-dom";

function Login() {
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [showPassword, setShowPassword] = useState(false);
    const [loading, setLoading] = useState(false);

    const { login } = useAuth();
    const navigate = useNavigate();

    const handleLogin = async (e) => {
        e.preventDefault();
        setLoading(true);

        try {
            await login(email, password);
            toast.success("Login successful!");
            navigate("/dashboard");
        } catch (error) {
            toast.error(
                error.response?.data?.message || "Invalid email or password"
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="min-h-screen bg-slate-950 flex items-center justify-center px-4">
            <div className="w-full max-w-md bg-slate-900 border border-slate-800 rounded-2xl p-8 shadow-2xl">

                <div className="flex flex-col items-center mb-8">
                    <div className="bg-blue-600 p-3 rounded-xl mb-4">
                        <Package size={32} className="text-white" />
                    </div>

                    <h1 className="text-3xl font-bold text-white">
                        StockPilot
                    </h1>

                    <p className="text-slate-400 mt-2 text-sm">
                        Smart Inventory & Order Management
                    </p>
                </div>

                <h2 className="text-xl font-semibold text-white mb-2">
                    Welcome back
                </h2>

                <p className="text-slate-400 text-sm mb-6">
                    Sign in to access your workspace.
                </p>

                <form onSubmit={handleLogin} className="space-y-5">

                    <div>
                        <label className="text-sm text-slate-300 block mb-2">
                            Email address
                        </label>

                        <div className="relative">
                            <Mail className="absolute left-3 top-3 text-slate-500" size={18} />

                            <input
                                type="email"
                                value={email}
                                onChange={(e) => setEmail(e.target.value)}
                                placeholder="admin@example.com"
                                required
                                className="w-full bg-slate-800 border border-slate-700 rounded-lg py-3 pl-10 pr-4 text-white outline-none focus:border-blue-500"
                            />
                        </div>
                    </div>

                    <div>
                        <label className="text-sm text-slate-300 block mb-2">
                            Password
                        </label>

                        <div className="relative">
                            <Lock className="absolute left-3 top-3 text-slate-500" size={18} />

                            <input
                                type={showPassword ? "text" : "password"}
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                placeholder="Enter your password"
                                required
                                className="w-full bg-slate-800 border border-slate-700 rounded-lg py-3 pl-10 pr-12 text-white outline-none focus:border-blue-500"
                            />

                            <button
                                type="button"
                                onClick={() => setShowPassword(!showPassword)}
                                className="absolute right-3 top-3 text-slate-400"
                            >
                                {showPassword ? <EyeOff size={18} /> : <Eye size={18} />}
                            </button>
                        </div>
                    </div>

                    <button
                        type="submit"
                        disabled={loading}
                        className="w-full bg-blue-600 hover:bg-blue-500 disabled:opacity-60 text-white font-semibold py-3 rounded-lg transition"
                    >
                        {loading ? "Signing in..." : "Sign In"}
                    </button>

                </form>

                <p className="text-center text-xs text-slate-500 mt-8">
                    StockPilot Inventory Management System
                </p>
                <p className="text-center text-sm text-slate-400 mt-6">
                    Don't have an account?{" "}
                    <Link
                        to="/register"
                        className="text-blue-400 hover:text-blue-300 font-medium"
                    >
                        Create account
                    </Link>
                </p>

            </div>
        </div>

    );
}

export default Login;
