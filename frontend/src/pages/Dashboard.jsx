
import { useEffect, useState } from "react";
import {
    Package,
    ShoppingCart,
    ShoppingBag,
    AlertTriangle,
    ArrowRight,
} from "lucide-react";
import { Link } from "react-router-dom";

import { useAuth } from "../context/AuthContext";
import axiosInstance from "../api/axiosInstance";
import toast from "react-hot-toast";

function Dashboard() {
    const { user } = useAuth();

    const [stats, setStats] = useState({
        totalProducts: 0,
        purchaseOrders: 0,
        salesOrders: 0,
        lowStockItems: 0,
    });

    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchDashboardData = async () => {
            setLoading(true);

            const requests = [
                axiosInstance.get("/products"),
                user?.role === "ADMIN"
                    ? axiosInstance.get("/purchase-orders")
                    : Promise.resolve({ data: [] }),
                axiosInstance.get("/sales-orders"),
                axiosInstance.get("/inventory/low-stock"),
            ];

            const results = await Promise.allSettled(requests);

            setStats({
                totalProducts:
                    results[0].status === "fulfilled"
                        ? results[0].value.data.totalElements ?? 0
                        : 0,

                purchaseOrders:
                    results[1].status === "fulfilled"
                        ? results[1].value.data.length
                        : 0,

                salesOrders:
                    results[2].status === "fulfilled"
                        ? results[2].value.data.length
                        : 0,

                lowStockItems:
                    results[3].status === "fulfilled"
                        ? results[3].value.data.length
                        : 0,
            });

            if (results.some((result) => result.status === "rejected")) {
                toast.error("Some dashboard information could not be loaded.");
            }

            setLoading(false);
        };

        fetchDashboardData();
    }, [user?.role]);

    const quickActions = [
        {
            title: "Manage Products",
            description: "View and manage your product catalogue.",
            path: "/products",
            icon: Package,
        },
        {
            title: "Purchase Orders",
            description: "Manage supplier purchases and incoming stock.",
            path: "/purchase-orders",
            icon: ShoppingCart,
            adminOnly: true,
        },
        {
            title: "Sales Orders",
            description: "Manage customer orders and sales.",
            path: "/sales-orders",
            icon: ShoppingBag,
        },
        {
            title: "Low Stock",
            description: "Review products that need replenishment.",
            path: "/inventory",
            icon: AlertTriangle,
        },
    ];

    const visibleActions = quickActions.filter(
        (action) => !action.adminOnly || user?.role === "ADMIN"
    );

    const metrics = [
        {
            title: "Total Products",
            value: stats.totalProducts,
            description: "Registered products",
            icon: Package,
        },
        {
            title: "Purchase Orders",
            value: stats.purchaseOrders,
            description: "Incoming inventory",
            icon: ShoppingCart,
        },
        {
            title: "Sales Orders",
            value: stats.salesOrders,
            description: "Customer transactions",
            icon: ShoppingBag,
        },
        {
            title: "Low Stock Items",
            value: stats.lowStockItems,
            description: "Products needing attention",
            icon: AlertTriangle,
        },
    ];

    return (
        <div className="space-y-8">
            <div>
                <p className="text-sm text-blue-400 font-medium">OVERVIEW</p>

                <h1 className="text-3xl font-bold text-white mt-2">
                    Welcome back, {user?.name || "User"}
                </h1>

                <p className="text-slate-400 mt-2">
                    Here's your StockPilot workspace.
                </p>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-5">
                {metrics.map((item) => {
                    const Icon = item.icon;

                    return (
                        <div
                            key={item.title}
                            className="bg-slate-900 border border-slate-800 rounded-xl p-5"
                        >
                            <div className="flex justify-between items-center">
                                <p className="text-slate-400 text-sm">{item.title}</p>
                                <Icon size={21} className="text-blue-400" />
                            </div>

                            <p className="text-2xl font-bold text-white mt-5">
                                {loading ? "..." : item.value}
                            </p>

                            <p className="text-xs text-slate-500 mt-2">
                                {item.description}
                            </p>
                        </div>
                    );
                })}
            </div>

            <section>
                <h2 className="text-xl font-semibold text-white mb-4">
                    Quick Actions
                </h2>

                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                    {visibleActions.map((action) => {
                        const Icon = action.icon;

                        return (
                            <Link
                                key={action.path}
                                to={action.path}
                                className="group bg-slate-900 border border-slate-800 rounded-xl p-5 hover:border-blue-500 transition"
                            >
                                <div className="flex items-center justify-between">
                                    <div className="flex items-center gap-3">
                                        <div className="p-3 rounded-lg bg-blue-500/10 text-blue-400">
                                            <Icon size={22} />
                                        </div>

                                        <div>
                                            <h3 className="text-white font-medium">
                                                {action.title}
                                            </h3>

                                            <p className="text-sm text-slate-400 mt-1">
                                                {action.description}
                                            </p>
                                        </div>
                                    </div>

                                    <ArrowRight
                                        size={19}
                                        className="text-slate-500 group-hover:text-blue-400"
                                    />
                                </div>
                            </Link>
                        );
                    })}
                </div>
            </section>
        </div>
    );
}

export default Dashboard;
