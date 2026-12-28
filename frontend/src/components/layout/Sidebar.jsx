
import { NavLink } from "react-router-dom";
import {
    LayoutDashboard,
    Package,
    Tags,
    Truck,
    Users,
    ShoppingCart,
    ShoppingBag,
    Boxes,
    ArrowLeftRight,
    X,
} from "lucide-react";
import { useAuth } from "../../context/AuthContext";

function Sidebar({ closeSidebar }) {
    const { user } = useAuth();

    const menuItems = [
        { name: "Dashboard", path: "/dashboard", icon: LayoutDashboard },
        { name: "Products", path: "/products", icon: Package },
        { name: "Categories", path: "/categories", icon: Tags },
        { name: "Suppliers", path: "/suppliers", icon: Truck, adminOnly: true },
        { name: "Customers", path: "/customers", icon: Users },
        { name: "Purchase Orders", path: "/purchase-orders", icon: ShoppingCart, adminOnly: true },
        { name: "Sales Orders", path: "/sales-orders", icon: ShoppingBag },
        { name: "Inventory", path: "/inventory", icon: Boxes },
        { name: "Stock Movements", path: "/stock-movements", icon: ArrowLeftRight },
    ];

    const visibleItems = menuItems.filter(
        (item) => !item.adminOnly || user?.role === "ADMIN"
    );

    return (
        <aside className="w-64 min-h-screen bg-slate-900 border-r border-slate-800 flex flex-col">
            <div className="h-20 px-6 flex items-center justify-between border-b border-slate-800">
                <div className="flex items-center gap-3">
                    <div className="bg-blue-600 p-2 rounded-lg">
                        <Package className="text-white" size={22} />
                    </div>
                    <span className="text-xl font-bold text-white">StockPilot</span>
                </div>

                <button onClick={closeSidebar} className="lg:hidden text-slate-400">
                    <X size={20} />
                </button>
            </div>

            <nav className="flex-1 p-4 space-y-1">
                <p className="text-xs uppercase tracking-wider text-slate-500 px-3 py-3">
                    Main Menu
                </p>

                {visibleItems.map((item) => {
                    const Icon = item.icon;

                    return (
                        <NavLink
                            key={item.path}
                            to={item.path}
                            onClick={closeSidebar}
                            className={({ isActive }) =>
                                `flex items-center gap-3 px-3 py-3 rounded-lg text-sm transition ${
                                    isActive
                                        ? "bg-blue-600 text-white"
                                        : "text-slate-400 hover:bg-slate-800 hover:text-white"
                                }`
                            }
                        >
                            <Icon size={19} />
                            {item.name}
                        </NavLink>
                    );
                })}
            </nav>

            <div className="p-4 border-t border-slate-800">
                <p className="text-xs text-slate-500">Inventory Management</p>
                <p className="text-sm text-slate-300 mt-1">StockPilot v1.0</p>
            </div>
        </aside>
    );
}

export default Sidebar;
