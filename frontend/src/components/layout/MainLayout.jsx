
import { useState } from "react";
import { Outlet } from "react-router-dom";
import { Menu } from "lucide-react";

import Sidebar from "./Sidebar";
import Topbar from "./Topbar";

function MainLayout() {
    const [sidebarOpen, setSidebarOpen] = useState(false);

    return (
        <div className="min-h-screen bg-slate-950 flex">

            {/* Desktop sidebar */}
            <div className="hidden lg:block">
                <Sidebar />
            </div>

            {/* Mobile sidebar */}
            {sidebarOpen && (
                <div className="fixed inset-0 z-50 lg:hidden flex">
                    <div className="shadow-xl">
                        <Sidebar closeSidebar={() => setSidebarOpen(false)} />
                    </div>

                    <button
                        aria-label="Close sidebar"
                        className="flex-1 bg-black/60"
                        onClick={() => setSidebarOpen(false)}
                    />
                </div>
            )}

            <div className="flex-1 min-w-0">

                {/* Mobile menu button */}
                <div className="lg:hidden h-12 bg-slate-900 flex items-center px-4 border-b border-slate-800">
                    <button
                        onClick={() => setSidebarOpen(true)}
                        className="text-white"
                    >
                        <Menu size={22} />
                    </button>
                </div>

                <Topbar />

                <main className="p-6">
                    <Outlet />
                </main>

            </div>
        </div>
    );
}

export default MainLayout;
