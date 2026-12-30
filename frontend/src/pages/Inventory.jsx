
import { useEffect, useState } from "react";
import axiosInstance from "../api/axiosInstance";
import toast from "react-hot-toast";
import {
    Package,
    AlertTriangle,
    Boxes,
    RefreshCw,
} from "lucide-react";

function Inventory() {
    const [products, setProducts] = useState([]);
    const [lowStockProducts, setLowStockProducts] = useState([]);
    const [loading, setLoading] = useState(true);

    const fetchInventory = async () => {
        try {
            const [productResponse, lowStockResponse] = await Promise.all([
                axiosInstance.get("/products", {
                    params: { page: 0, size: 1000 },
                }),
                axiosInstance.get("/inventory/low-stock"),
            ]);

            setProducts(productResponse.data.content);
            setLowStockProducts(lowStockResponse.data);
        } catch (error) {
            toast.error("Unable to load inventory data");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchInventory();
    }, []);

    const totalProducts = products.length;

    const totalStock = products.reduce(
        (total, product) => total + product.quantityInStock,
        0
    );

    const getStockStatus = (product) => {
        if (product.quantityInStock === 0) {
            return {
                label: "Out of Stock",
                style: "bg-red-500/10 text-red-400",
            };
        }

        if (product.quantityInStock <= product.reorderLevel) {
            return {
                label: "Low Stock",
                style: "bg-amber-500/10 text-amber-400",
            };
        }

        return {
            label: "In Stock",
            style: "bg-green-500/10 text-green-400",
        };
    };

    if (loading) {
        return (
            <div className="p-6 text-slate-400">
                Loading inventory...
            </div>
        );
    }

    return (
        <div className="space-y-6">
            {/* Header */}
            <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
                <div>
                    <h1 className="text-2xl font-bold text-white">
                        Inventory Management
                    </h1>
                    <p className="mt-1 text-sm text-slate-400">
                        Monitor stock levels and low-stock products
                    </p>
                </div>

                <button
                    onClick={fetchInventory}
                    className="flex items-center justify-center gap-2 rounded-lg border border-slate-700 px-4 py-2.5 text-slate-300 hover:bg-slate-800"
                >
                    <RefreshCw size={17} />
                    Refresh
                </button>
            </div>

            {/* Statistics */}
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
                <div className="rounded-xl border border-slate-700 bg-slate-900 p-5">
                    <div className="flex items-center justify-between">
                        <p className="text-sm text-slate-400">Total Products</p>
                        <Package className="text-blue-400" size={22} />
                    </div>

                    <p className="mt-3 text-2xl font-bold text-white">
                        {totalProducts}
                    </p>
                </div>

                <div className="rounded-xl border border-slate-700 bg-slate-900 p-5">
                    <div className="flex items-center justify-between">
                        <p className="text-sm text-slate-400">Total Units in Stock</p>
                        <Boxes className="text-green-400" size={22} />
                    </div>

                    <p className="mt-3 text-2xl font-bold text-white">
                        {totalStock}
                    </p>
                </div>

                <div className="rounded-xl border border-slate-700 bg-slate-900 p-5">
                    <div className="flex items-center justify-between">
                        <p className="text-sm text-slate-400">Low Stock Products</p>
                        <AlertTriangle className="text-amber-400" size={22} />
                    </div>

                    <p className="mt-3 text-2xl font-bold text-white">
                        {lowStockProducts.length}
                    </p>
                </div>
            </div>

            {/* Low Stock Table */}
            <div className="overflow-hidden rounded-xl border border-slate-700 bg-slate-900">
                <div className="border-b border-slate-700 p-4">
                    <div className="flex items-center gap-2">
                        <AlertTriangle size={19} className="text-amber-400" />
                        <h2 className="font-semibold text-white">
                            Low Stock Products
                        </h2>
                    </div>

                    <p className="mt-1 text-sm text-slate-400">
                        Products whose stock has reached or fallen below the reorder level.
                    </p>
                </div>

                <div className="overflow-x-auto">
                    <table className="w-full text-left">
                        <thead className="bg-slate-800 text-xs uppercase text-slate-400">
                        <tr>
                            <th className="px-5 py-4">Product</th>
                            <th className="px-5 py-4">SKU</th>
                            <th className="px-5 py-4">Current Stock</th>
                            <th className="px-5 py-4">Reorder Level</th>
                            <th className="px-5 py-4">Selling Price</th>
                            <th className="px-5 py-4">Status</th>
                        </tr>
                        </thead>

                        <tbody className="divide-y divide-slate-800">
                        {lowStockProducts.map((product) => (
                            <tr key={product.id} className="text-sm text-slate-300">
                                <td className="px-5 py-4 font-medium text-white">
                                    {product.name}
                                </td>

                                <td className="px-5 py-4">
                                    {product.sku}
                                </td>

                                <td className="px-5 py-4 font-semibold text-amber-400">
                                    {product.quantityInStock}
                                </td>

                                <td className="px-5 py-4">
                                    {product.reorderLevel}
                                </td>

                                <td className="px-5 py-4">
                                    ₹{Number(product.sellingPrice).toFixed(2)}
                                </td>

                                <td className="px-5 py-4">
                    <span className="rounded-full bg-amber-500/10 px-3 py-1 text-xs text-amber-400">
                      {product.quantityInStock === 0
                          ? "Out of Stock"
                          : "Low Stock"}
                    </span>
                                </td>
                            </tr>
                        ))}

                        {lowStockProducts.length === 0 && (
                            <tr>
                                <td colSpan="6" className="px-5 py-12 text-center">
                                    <Package
                                        size={30}
                                        className="mx-auto mb-3 text-slate-600"
                                    />
                                    <p className="text-slate-400">
                                        No low-stock products found
                                    </p>
                                </td>
                            </tr>
                        )}
                        </tbody>
                    </table>
                </div>
            </div>

            {/* Complete Inventory */}
            <div className="overflow-hidden rounded-xl border border-slate-700 bg-slate-900">
                <div className="border-b border-slate-700 p-4">
                    <h2 className="font-semibold text-white">
                        Current Inventory
                    </h2>
                </div>

                <div className="overflow-x-auto">
                    <table className="w-full text-left">
                        <thead className="bg-slate-800 text-xs uppercase text-slate-400">
                        <tr>
                            <th className="px-5 py-4">Product</th>
                            <th className="px-5 py-4">SKU</th>
                            <th className="px-5 py-4">Current Stock</th>
                            <th className="px-5 py-4">Reorder Level</th>
                            <th className="px-5 py-4">Stock Status</th>
                        </tr>
                        </thead>

                        <tbody className="divide-y divide-slate-800">
                        {products.map((product) => {
                            const status = getStockStatus(product);

                            return (
                                <tr key={product.id} className="text-sm text-slate-300">
                                    <td className="px-5 py-4 font-medium text-white">
                                        {product.name}
                                    </td>

                                    <td className="px-5 py-4">{product.sku}</td>

                                    <td className="px-5 py-4">
                                        {product.quantityInStock}
                                    </td>

                                    <td className="px-5 py-4">
                                        {product.reorderLevel}
                                    </td>

                                    <td className="px-5 py-4">
                      <span
                          className={`rounded-full px-3 py-1 text-xs ${status.style}`}
                      >
                        {status.label}
                      </span>
                                    </td>
                                </tr>
                            );
                        })}

                        {products.length === 0 && (
                            <tr>
                                <td colSpan="5" className="px-5 py-12 text-center text-slate-400">
                                    No inventory products found
                                </td>
                            </tr>
                        )}
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    );
}

export default Inventory;
