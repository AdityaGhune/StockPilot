
import { useEffect, useState } from "react";
import axiosInstance from "../api/axiosInstance";
import toast from "react-hot-toast";
import {
    ArrowDownLeft,
    ArrowUpRight,
    Search,
    RefreshCw,
    History,
    X,
} from "lucide-react";

function StockMovements() {
    const [movements, setMovements] = useState([]);
    const [loading, setLoading] = useState(true);
    const [search, setSearch] = useState("");
    const [movementFilter, setMovementFilter] = useState("ALL");
    const [selectedMovement, setSelectedMovement] = useState(null);

    const fetchMovements = async () => {
        try {
            const response = await axiosInstance.get("/stock-movement");
            setMovements(response.data);
        } catch (error) {
            toast.error("Unable to load stock movements");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchMovements();
    }, []);

    const filteredMovements = movements.filter((movement) => {
        const matchesSearch = [
            movement.productName,
            movement.sku,
            movement.createdByName,
            movement.referenceType,
        ]
            .filter(Boolean)
            .some((value) =>
                value.toLowerCase().includes(search.toLowerCase())
            );

        const matchesType =
            movementFilter === "ALL" ||
            movement.movementType === movementFilter;

        return matchesSearch && matchesType;
    });

    const incomingCount = movements.filter(
        (m) => m.movementType === "IN"
    ).length;

    const outgoingCount = movements.filter(
        (m) => m.movementType === "OUT"
    ).length;

    const getMovementStyle = (type) => {
        return type === "IN"
            ? "bg-green-500/10 text-green-400"
            : "bg-red-500/10 text-red-400";
    };

    if (loading) {
        return (
            <div className="p-6 text-slate-400">
                Loading stock movements...
            </div>
        );
    }

    return (
        <div className="space-y-6">
            {/* Header */}
            <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
                <div>
                    <h1 className="text-2xl font-bold text-white">
                        Stock Movements
                    </h1>
                    <p className="mt-1 text-sm text-slate-400">
                        Track every incoming and outgoing inventory transaction
                    </p>
                </div>

                <button
                    onClick={fetchMovements}
                    className="flex items-center justify-center gap-2 rounded-lg border border-slate-700 px-4 py-2.5 text-slate-300 hover:bg-slate-800"
                >
                    <RefreshCw size={17} />
                    Refresh
                </button>
            </div>

            {/* Statistics */}
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
                <div className="rounded-xl border border-slate-700 bg-slate-900 p-5">
                    <p className="text-sm text-slate-400">Total Movements</p>
                    <p className="mt-2 text-2xl font-bold text-white">
                        {movements.length}
                    </p>
                </div>

                <div className="rounded-xl border border-slate-700 bg-slate-900 p-5">
                    <div className="flex items-center justify-between">
                        <p className="text-sm text-slate-400">Stock In</p>
                        <ArrowDownLeft size={21} className="text-green-400" />
                    </div>
                    <p className="mt-2 text-2xl font-bold text-green-400">
                        {incomingCount}
                    </p>
                </div>

                <div className="rounded-xl border border-slate-700 bg-slate-900 p-5">
                    <div className="flex items-center justify-between">
                        <p className="text-sm text-slate-400">Stock Out</p>
                        <ArrowUpRight size={21} className="text-red-400" />
                    </div>
                    <p className="mt-2 text-2xl font-bold text-red-400">
                        {outgoingCount}
                    </p>
                </div>
            </div>

            {/* Movement Table */}
            <div className="overflow-hidden rounded-xl border border-slate-700 bg-slate-900">
                <div className="flex flex-col gap-4 border-b border-slate-700 p-4 sm:flex-row sm:items-center sm:justify-between">
                    <h2 className="font-semibold text-white">
                        Transaction History
                    </h2>

                    <div className="flex flex-col gap-3 sm:flex-row">
                        <div className="relative">
                            <Search
                                size={18}
                                className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400"
                            />

                            <input
                                value={search}
                                onChange={(e) => setSearch(e.target.value)}
                                placeholder="Search movements..."
                                className="w-full rounded-lg border border-slate-700 bg-slate-800 py-2.5 pl-10 pr-4 text-sm text-white outline-none focus:border-blue-500"
                            />
                        </div>

                        <select
                            value={movementFilter}
                            onChange={(e) => setMovementFilter(e.target.value)}
                            className="rounded-lg border border-slate-700 bg-slate-800 px-3 py-2.5 text-sm text-white outline-none"
                        >
                            <option value="ALL">All Movements</option>
                            <option value="IN">Stock In</option>
                            <option value="OUT">Stock Out</option>
                        </select>
                    </div>
                </div>

                <div className="overflow-x-auto">
                    <table className="w-full text-left">
                        <thead className="bg-slate-800 text-xs uppercase text-slate-400">
                        <tr>
                            <th className="px-5 py-4">Product</th>
                            <th className="px-5 py-4">Movement</th>
                            <th className="px-5 py-4">Quantity</th>
                            <th className="px-5 py-4">Reference</th>
                            <th className="px-5 py-4">Performed By</th>
                            <th className="px-5 py-4">Date</th>
                            <th className="px-5 py-4">Actions</th>
                        </tr>
                        </thead>

                        <tbody className="divide-y divide-slate-800">
                        {filteredMovements.map((movement) => (
                            <tr key={movement.id} className="text-sm text-slate-300">
                                <td className="px-5 py-4">
                                    <p className="font-medium text-white">
                                        {movement.productName}
                                    </p>
                                    <p className="text-xs text-slate-500">
                                        {movement.sku}
                                    </p>
                                </td>

                                <td className="px-5 py-4">
                    <span
                        className={`inline-flex items-center gap-1 rounded-full px-3 py-1 text-xs ${getMovementStyle(
                            movement.movementType
                        )}`}
                    >
                      {movement.movementType === "IN" ? (
                          <ArrowDownLeft size={13} />
                      ) : (
                          <ArrowUpRight size={13} />
                      )}
                        {movement.movementType}
                    </span>
                                </td>

                                <td className="px-5 py-4 font-semibold">
                                    {movement.movementType === "IN" ? "+" : "-"}
                                    {movement.quantity}
                                </td>

                                <td className="px-5 py-4">
                                    {movement.referenceType.replace("_", " ")} #
                                    {movement.referenceId}
                                </td>

                                <td className="px-5 py-4">
                                    {movement.createdByName || "-"}
                                </td>

                                <td className="px-5 py-4 whitespace-nowrap">
                                    {new Date(movement.createdAt).toLocaleString()}
                                </td>

                                <td className="px-5 py-4">
                                    <button
                                        onClick={() => setSelectedMovement(movement)}
                                        className="text-blue-400 hover:text-blue-300"
                                        title="View details"
                                    >
                                        <History size={18} />
                                    </button>
                                </td>
                            </tr>
                        ))}

                        {filteredMovements.length === 0 && (
                            <tr>
                                <td colSpan="7" className="px-5 py-12 text-center">
                                    <History
                                        size={30}
                                        className="mx-auto mb-3 text-slate-600"
                                    />
                                    <p className="text-slate-400">
                                        No stock movements found
                                    </p>
                                </td>
                            </tr>
                        )}
                        </tbody>
                    </table>
                </div>
            </div>

            {/* Movement Details Modal */}
            {selectedMovement && (
                <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4">
                    <div className="w-full max-w-lg rounded-xl border border-slate-700 bg-slate-900 p-6">
                        <div className="mb-6 flex items-center justify-between">
                            <h2 className="text-xl font-semibold text-white">
                                Movement Details
                            </h2>

                            <button
                                onClick={() => setSelectedMovement(null)}
                                className="text-slate-400 hover:text-white"
                            >
                                <X size={20} />
                            </button>
                        </div>

                        <div className="space-y-4 text-sm">
                            <div>
                                <p className="text-slate-400">Product</p>
                                <p className="mt-1 text-white">
                                    {selectedMovement.productName}
                                </p>
                            </div>

                            <div>
                                <p className="text-slate-400">SKU</p>
                                <p className="mt-1 text-white">
                                    {selectedMovement.sku}
                                </p>
                            </div>

                            <div>
                                <p className="text-slate-400">Movement Type</p>
                                <p className="mt-1 text-white">
                                    {selectedMovement.movementType}
                                </p>
                            </div>

                            <div>
                                <p className="text-slate-400">Quantity</p>
                                <p className="mt-1 text-white">
                                    {selectedMovement.quantity}
                                </p>
                            </div>

                            <div>
                                <p className="text-slate-400">Reference</p>
                                <p className="mt-1 text-white">
                                    {selectedMovement.referenceType} #
                                    {selectedMovement.referenceId}
                                </p>
                            </div>

                            <div>
                                <p className="text-slate-400">Performed By</p>
                                <p className="mt-1 text-white">
                                    {selectedMovement.createdByName || "-"}
                                </p>
                            </div>

                            <div>
                                <p className="text-slate-400">Date and Time</p>
                                <p className="mt-1 text-white">
                                    {new Date(selectedMovement.createdAt).toLocaleString()}
                                </p>
                            </div>

                            {selectedMovement.notes && (
                                <div>
                                    <p className="text-slate-400">Notes</p>
                                    <p className="mt-1 text-white">
                                        {selectedMovement.notes}
                                    </p>
                                </div>
                            )}
                        </div>

                        <div className="mt-6 flex justify-end">
                            <button
                                onClick={() => setSelectedMovement(null)}
                                className="rounded-lg border border-slate-700 px-4 py-2 text-slate-300 hover:bg-slate-800"
                            >
                                Close
                            </button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
}

export default StockMovements;
