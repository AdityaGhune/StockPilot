
import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import ProtectedRoute from "./routes/ProtectedRoute";
import { useAuth } from "./context/AuthContext";
import Login from "./pages/Login.jsx";
import MainLayout from "./components/layout/MainLayout";
import Dashboard from "./pages/Dashboard";
import Products from "./pages/Products";
import Categories from "./pages/Categories.jsx";
import Suppliers from "./pages/Suppliers.jsx";
import Customers from "./pages/Customers.jsx";
import PurchaseOrders from "./pages/PurchaseOrders.jsx";
import SalesOrders from "./pages/SalesOrders.jsx";
import Inventory from "./pages/Inventory";
import StockMovements from "./pages/StockMovements.jsx";
import Register from "./pages/Register.jsx";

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
            <Route
                path="/register"
                element={
                    isAuthenticated
                        ? <Navigate to="/dashboard" replace />
                        : <Register />
                }
            />

            <Route element={<ProtectedRoute />}>
                <Route element={<MainLayout />}>
                    <Route path="/dashboard" element={<Dashboard />} />
                    <Route path="/products" element={<Products />} />
                    <Route path="/categories" element={<Categories/>} />
                    <Route path="/suppliers" element={<Suppliers/>} />
                    <Route path="/customers" element={<Customers/>} />
                    <Route path="/purchase-orders" element={<PurchaseOrders/>} />
                    <Route path="/sales-orders" element={<SalesOrders/>} />
                    <Route path="inventory" element={<Inventory />} />
                    <Route path="stock-movements" element={<StockMovements />} />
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
