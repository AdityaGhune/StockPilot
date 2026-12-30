
import { useEffect, useState } from "react";
import axiosInstance from "../api/axiosInstance";
import toast from "react-hot-toast";
import {
    Plus,
    Eye,
    ShoppingCart,
    RefreshCw,
    X,
} from "lucide-react";
import SalesOrderForm from "../components/common/SalesOrderForm";

function SalesOrders() {
    const [orders, setOrders] = useState([]);
    const [loading, setLoading] = useState(true);
    const [selectedOrder, setSelectedOrder] = useState(null);
    const [showForm, setShowForm] = useState(false);

    const fetchOrders = async () => {
        try {
            const response = await axiosInstance.get("/sales-orders");
            setOrders(response.data);
        } catch (error) {
            toast.error("Unable to load sales orders");
        } finally {
            setLoading(false);
        }
    };

    const handleComplete = async (id) => {
        const confirmed = window.confirm(
            "Complete this sales order? Product stock will be deducted."
        );

        if (!confirmed) return;

        try {
            await axiosInstance.patch(`/sales-orders/${id}/complete`);

            toast.success("Sales order completed successfully");

            setSelectedOrder(null);
            fetchOrders();
        } catch (error) {
            toast.error(
                error.response?.data?.message || "Unable to complete sales order"
            );
        }
    };

    const handleCancel = async (id) => {
        const confirmed = window.confirm(
            "Are you sure you want to cancel this sales order?"
        );

        if (!confirmed) return;

        try {
            await axiosInstance.patch(`/sales-orders/${id}/cancel`);

            toast.success("Sales order cancelled successfully");

            setSelectedOrder(null);
            fetchOrders();
        } catch (error) {
            toast.error(
                error.response?.data?.message || "Unable to cancel sales order"
            );
        }
    };

    useEffect(() => {
        fetchOrders();
    }, []);

    const getStatusStyle = (status) => {
        switch (status) {
            case "CREATED":
                return "bg-blue-500/10 text-blue-400";
            case "COMPLETED":
                return "bg-green-500/10 text-green-400";
            case "CANCELLED":
                return "bg-red-500/10 text-red-400";
            default:
                return "bg-slate-500/10 text-slate-400";
        }
    };

    if (loading) {
        return (
            <div className="p-6 text-slate-400">
                Loading sales orders...
            </div>
        );
    }

    return (
        <div className="space-y-6">
            {/* Header */}
            <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
                <div>
                    <h1 className="text-2xl font-bold text-white">
                        Sales Orders
                    </h1>
                    <p className="mt-1 text-sm text-slate-400">
                        Manage customer orders and outgoing inventory
                    </p>
                </div>

                <button
                    onClick={() => setShowForm(true)}
                    className="flex items-center justify-center gap-2 rounded-lg bg-blue-600 px-4 py-2.5 text-white hover:bg-blue-700"
                >
                    <Plus size={18} />
                    Create Sales Order
                </button>
            </div>

            {/* Statistics */}
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
                <div className="rounded-xl border border-slate-700 bg-slate-900 p-5">
                    <p className="text-sm text-slate-400">Total Orders</p>
                    <p className="mt-2 text-2xl font-bold text-white">
                        {orders.length}
                    </p>
                </div>

                <div className="rounded-xl border border-slate-700 bg-slate-900 p-5">
                    <p className="text-sm text-slate-400">Created</p>
                    <p className="mt-2 text-2xl font-bold text-blue-400">
                        {orders.filter((o) => o.status === "CREATED").length}
                    </p>
                </div>

                <div className="rounded-xl border border-slate-700 bg-slate-900 p-5">
                    <p className="text-sm text-slate-400">Completed</p>
                    <p className="mt-2 text-2xl font-bold text-green-400">
                        {orders.filter((o) => o.status === "COMPLETED").length}
                    </p>
                </div>
            </div>

            {/* Orders Table */}
            <div className="overflow-hidden rounded-xl border border-slate-700 bg-slate-900">
                <div className="flex items-center justify-between border-b border-slate-700 p-4">
                    <h2 className="font-semibold text-white">
                        All Sales Orders
                    </h2>

                    <button
                        onClick={fetchOrders}
                        className="text-slate-400 hover:text-white"
                        title="Refresh"
                    >
                        <RefreshCw size={18} />
                    </button>
                </div>

                <div className="overflow-x-auto">
                    <table className="w-full text-left">
                        <thead className="bg-slate-800 text-xs uppercase text-slate-400">
                        <tr>
                            <th className="px-5 py-4">Order ID</th>
                            <th className="px-5 py-4">Customer</th>
                            <th className="px-5 py-4">Order Date</th>
                            <th className="px-5 py-4">Items</th>
                            <th className="px-5 py-4">Total Amount</th>
                            <th className="px-5 py-4">Status</th>
                            <th className="px-5 py-4">Actions</th>
                        </tr>
                        </thead>

                        <tbody className="divide-y divide-slate-800">
                        {orders.map((order) => (
                            <tr key={order.id} className="text-sm text-slate-300">
                                <td className="px-5 py-4 font-medium text-white">
                                    SO-{order.id}
                                </td>

                                <td className="px-5 py-4">
                                    {order.customerName || "-"}
                                </td>

                                <td className="px-5 py-4">
                                    {new Date(order.orderDate).toLocaleDateString()}
                                </td>

                                <td className="px-5 py-4">
                                    {order.items?.length || 0}
                                </td>

                                <td className="px-5 py-4 font-medium text-white">
                                    ₹{Number(order.totalAmount).toFixed(2)}
                                </td>

                                <td className="px-5 py-4">
                    <span
                        className={`rounded-full px-3 py-1 text-xs ${getStatusStyle(
                            order.status
                        )}`}
                    >
                      {order.status}
                    </span>
                                </td>

                                <td className="px-5 py-4">
                                    <button
                                        onClick={() => setSelectedOrder(order)}
                                        className="text-blue-400 hover:text-blue-300"
                                        title="View details"
                                    >
                                        <Eye size={18} />
                                    </button>
                                </td>
                            </tr>
                        ))}

                        {orders.length === 0 && (
                            <tr>
                                <td colSpan="7" className="px-5 py-12 text-center">
                                    <ShoppingCart
                                        size={30}
                                        className="mx-auto mb-3 text-slate-600"
                                    />
                                    <p className="text-slate-400">
                                        No sales orders found
                                    </p>
                                </td>
                            </tr>
                        )}
                        </tbody>
                    </table>
                </div>
            </div>

            {/* Order Details Modal */}
            {selectedOrder && (
                <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4">
                    <div className="max-h-[90vh] w-full max-w-3xl overflow-y-auto rounded-xl border border-slate-700 bg-slate-900 p-6">
                        <div className="mb-6 flex items-center justify-between">
                            <div>
                                <h2 className="text-xl font-semibold text-white">
                                    Sales Order SO-{selectedOrder.id}
                                </h2>
                                <p className="mt-1 text-sm text-slate-400">
                                    Customer: {selectedOrder.customerName}
                                </p>
                            </div>

                            <button
                                onClick={() => setSelectedOrder(null)}
                                className="text-slate-400 hover:text-white"
                            >
                                <X size={20} />
                            </button>
                        </div>

                        <div className="mb-6 grid grid-cols-2 gap-4 text-sm">
                            <div>
                                <p className="text-slate-400">Created By</p>
                                <p className="mt-1 text-white">
                                    {selectedOrder.createdByName}
                                </p>
                            </div>

                            <div>
                                <p className="text-slate-400">Order Date</p>
                                <p className="mt-1 text-white">
                                    {new Date(selectedOrder.orderDate).toLocaleString()}
                                </p>
                            </div>

                            <div>
                                <p className="text-slate-400">Status</p>
                                <p className="mt-1 text-white">
                                    {selectedOrder.status}
                                </p>
                            </div>

                            <div>
                                <p className="text-slate-400">Total Amount</p>
                                <p className="mt-1 font-semibold text-white">
                                    ₹{Number(selectedOrder.totalAmount).toFixed(2)}
                                </p>
                            </div>
                        </div>

                        <h3 className="mb-3 font-semibold text-white">
                            Order Items
                        </h3>

                        <div className="overflow-x-auto">
                            <table className="w-full text-left text-sm">
                                <thead className="bg-slate-800 text-slate-400">
                                <tr>
                                    <th className="p-3">Product</th>
                                    <th className="p-3">Quantity</th>
                                    <th className="p-3">Unit Price</th>
                                    <th className="p-3">Line Total</th>
                                </tr>
                                </thead>

                                <tbody className="divide-y divide-slate-800 text-slate-300">
                                {selectedOrder.items?.map((item) => (
                                    <tr key={item.id}>
                                        <td className="p-3">
                                            <p className="text-white">{item.productName}</p>
                                            <p className="text-xs text-slate-500">
                                                {item.sku}
                                            </p>
                                        </td>

                                        <td className="p-3">{item.quantity}</td>

                                        <td className="p-3">
                                            ₹{Number(item.unitPrice).toFixed(2)}
                                        </td>

                                        <td className="p-3">
                                            ₹{Number(item.lineTotal).toFixed(2)}
                                        </td>
                                    </tr>
                                ))}
                                </tbody>
                            </table>
                        </div>

                        {selectedOrder.notes && (
                            <div className="mt-5">
                                <p className="text-sm text-slate-400">Notes</p>
                                <p className="mt-1 text-sm text-white">
                                    {selectedOrder.notes}
                                </p>
                            </div>
                        )}

                        <div className="mt-6 flex flex-wrap justify-between gap-3">
                            <div className="flex flex-wrap gap-3">
                                {selectedOrder.status === "CREATED" && (
                                    <>
                                        <button
                                            onClick={() => handleComplete(selectedOrder.id)}
                                            className="rounded-lg bg-green-600 px-4 py-2 text-white hover:bg-green-700"
                                        >
                                            Complete Order
                                        </button>

                                        <button
                                            onClick={() => handleCancel(selectedOrder.id)}
                                            className="rounded-lg bg-red-600 px-4 py-2 text-white hover:bg-red-700"
                                        >
                                            Cancel Order
                                        </button>
                                    </>
                                )}
                            </div>

                            <button
                                onClick={() => setSelectedOrder(null)}
                                className="rounded-lg border border-slate-700 px-4 py-2 text-slate-300 hover:bg-slate-800"
                            >
                                Close
                            </button>
                        </div>
                    </div>
                </div>
            )}

            {showForm && (
                <SalesOrderForm
                    onClose={() => setShowForm(false)}
                    onSuccess={fetchOrders}
                />
            )}
        </div>
    );
}

export default SalesOrders;
