
import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import ProtectedRoute from "./routes/ProtectedRoute";
import { useAuth } from "./context/AuthContext";
import Login from "./pages/Login.jsx";
import MainLayout from "./components/layout/MainLayout";
import Dashboard from "./pages/Dashboard";
import Products from "./pages/Products";
import categories from "./pages/Categories.jsx";
import Categories from "./pages/Categories.jsx";

function AppRoutes() {
    const { isAuthenticated } = useAuth();

    return (
        <Routes>
            <Route
                path="/login"
                element={
                    isAuthenticated
                        ? <Navigate to="/dashboard" replace />
                        : <Login />
                }
            />

            <Route element={<ProtectedRoute />}>
                <Route element={<MainLayout />}>
                    <Route path="/dashboard" element={<Dashboard />} />
                    <Route path="/products" element={<Products />} />
                    <Route path="/categories" element={<Categories/>} />
                    <Route path="/suppliers" element={<h1 className="text-white">Suppliers</h1>} />
                    <Route path="/customers" element={<h1 className="text-white">Customers</h1>} />
                    <Route path="/purchase-orders" element={<h1 className="text-white">Purchase Orders</h1>} />
                    <Route path="/sales-orders" element={<h1 className="text-white">Sales Orders</h1>} />
                    <Route path="/inventory" element={<h1 className="text-white">Inventory</h1>} />
                    <Route path="/stock-movements" element={<h1 className="text-white">Stock Movements</h1>} />
                </Route>
            </Route>

            <Route path="/" element={<Navigate to="/dashboard" replace />} />
            <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
    );
}

function App() {
    return (
        <BrowserRouter>
            <AppRoutes />
        </BrowserRouter>
    );
}

export default App;
