
import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Eye, EyeOff, Package, User, Mail, Lock } from "lucide-react";
import toast from "react-hot-toast";
import axiosInstance from "../api/axiosInstance";

function Register() {
    const navigate = useNavigate();

    const [formData, setFormData] = useState({
        name: "",
        email: "",
        password: "",
        confirmPassword: "",
    });

    const [showPassword, setShowPassword] = useState(false);
    const [loading, setLoading] = useState(false);

    const handleChange = (e) => {
        const { name, value } = e.target;

        setFormData((prev) => ({
            ...prev,
            [name]: value,
        }));
    };

    const handleRegister = async (e) => {
        e.preventDefault();

        if (formData.password !== formData.confirmPassword) {
            toast.error("Passwords do not match");
            return;
        }

        setLoading(true);

        try {
            await axiosInstance.post("/auth/register", {
                name: formData.name.trim(),
                email: formData.email.trim(),
                password: formData.password,
            });

            toast.success("Registration successful! Please login.");
            navigate("/login");

        } catch (error) {
            toast.error(
                error.response?.data?.message ||
                "Registration failed. Please try again."
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="min-h-screen bg-slate-950 flex items-center justify-center px-4 py-10">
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
                    Create your account
                </h2>

                <p className="text-slate-400 text-sm mb-6">
                    Register to access your workspace.
                </p>

                <form onSubmit={handleRegister} className="space-y-5">

                    {/* Full name */}
                    <div>
                        <label className="text-sm text-slate-300 block mb-2">
                            Full name
                        </label>

                        <div className="relative">
                            <User className="absolute left-3 top-3 text-slate-500" size={18} />

                            <input
                                type="text"
                                name="name"
                                value={formData.name}
                                onChange={handleChange}
                                placeholder="Enter your name"
                                required
                                className="w-full bg-slate-800 border border-slate-700 rounded-lg py-3 pl-10 pr-4 text-white outline-none focus:border-blue-500"
                            />
                        </div>
                    </div>

                    {/* Email */}
                    <div>
                        <label className="text-sm text-slate-300 block mb-2">
                            Email address
                        </label>

                        <div className="relative">
                            <Mail className="absolute left-3 top-3 text-slate-500" size={18} />

                            <input
                                type="email"
                                name="email"
                                value={formData.email}
                                onChange={handleChange}
                                placeholder="you@example.com"
                                required
                                className="w-full bg-slate-800 border border-slate-700 rounded-lg py-3 pl-10 pr-4 text-white outline-none focus:border-blue-500"
                            />
                        </div>
                    </div>

                    {/* Password */}
                    <div>
                        <label className="text-sm text-slate-300 block mb-2">
                            Password
                        </label>

                        <div className="relative">
                            <Lock className="absolute left-3 top-3 text-slate-500" size={18} />

                            <input
                                type={showPassword ? "text" : "password"}
                                name="password"
                                value={formData.password}
                                onChange={handleChange}
                                placeholder="Create a password"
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

                    {/* Confirm password */}
                    <div>
                        <label className="text-sm text-slate-300 block mb-2">
                            Confirm password
                        </label>

                        <div className="relative">
                            <Lock className="absolute left-3 top-3 text-slate-500" size={18} />

                            <input
                                type="password"
                                name="confirmPassword"
                                value={formData.confirmPassword}
                                onChange={handleChange}
                                placeholder="Re-enter your password"
                                required
                                className="w-full bg-slate-800 border border-slate-700 rounded-lg py-3 pl-10 pr-4 text-white outline-none focus:border-blue-500"
                            />
                        </div>
                    </div>

                    <button
                        type="submit"
                        disabled={loading}
                        className="w-full bg-blue-600 hover:bg-blue-500 disabled:opacity-60 text-white font-semibold py-3 rounded-lg transition"
                    >
                        {loading ? "Creating account..." : "Create Account"}
                    </button>

                </form>

                <p className="text-center text-sm text-slate-400 mt-6">
                    Already have an account?{" "}
                    <Link
                        to="/login"
                        className="text-blue-400 hover:text-blue-300 font-medium"
                    >
                        Sign in
                    </Link>
                </p>

                <p className="text-center text-xs text-slate-500 mt-6">
                    StockPilot Inventory Management System
                </p>

            </div>
        </div>
    );
}

export default Register;
