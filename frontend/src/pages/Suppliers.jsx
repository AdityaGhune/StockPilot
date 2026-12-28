
import { useEffect, useState } from "react";
import axiosInstance from "../api/axiosInstance";
import toast from "react-hot-toast";
import { Plus, Search, Pencil, Ban, Users } from "lucide-react";
import SupplierForm from "../components/common/SupplierForm";

function Suppliers() {
    const [suppliers, setSuppliers] = useState([]);
    const [loading, setLoading] = useState(true);
    const [showForm, setShowForm] = useState(false);
    const [selectedSupplier, setSelectedSupplier] = useState(null);
    const [search, setSearch] = useState("");

    const fetchSuppliers = async () => {
        try {
            const response = await axiosInstance.get("/suppliers");
            setSuppliers(response.data);
        } catch (error) {
            toast.error("Unable to load suppliers");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchSuppliers();
    }, []);

    const handleDeactivate = async (id) => {
        const confirmed = window.confirm(
            "Are you sure you want to deactivate this supplier?"
        );

        if (!confirmed) return;

        try {
            await axiosInstance.delete(`/suppliers/${id}`);
            toast.success("Supplier deactivated successfully");
            fetchSuppliers();
        } catch (error) {
            toast.error(
                error.response?.data?.message || "Unable to deactivate supplier"
            );
        }
    };

    const filteredSuppliers = suppliers.filter((supplier) =>
        [
            supplier.name,
            supplier.contactPerson,
            supplier.email,
            supplier.phone,
        ]
            .filter(Boolean)
            .some((value) =>
                value.toLowerCase().includes(search.toLowerCase())
            )
    );

    if (loading) {
        return (
            <div className="p-6 text-slate-400">
                Loading suppliers...
            </div>
        );
    }

    return (
        <div className="space-y-6">
            <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
                <div>
                    <h1 className="text-2xl font-bold text-white">Suppliers</h1>
                    <p className="mt-1 text-sm text-slate-400">
                        Manage your supplier information
                    </p>
                </div>

                <button
                    onClick={() => setShowForm(true)}
                    className="flex items-center justify-center gap-2 rounded-lg bg-blue-600 px-4 py-2.5 text-white hover:bg-blue-700"
                >
                    <Plus size={18} />
                    Add Supplier
                </button>
            </div>

            <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
                <div className="rounded-xl border border-slate-700 bg-slate-900 p-5">
                    <p className="text-sm text-slate-400">Total Suppliers</p>
                    <p className="mt-2 text-2xl font-bold text-white">
                        {suppliers.length}
                    </p>
                </div>

                <div className="rounded-xl border border-slate-700 bg-slate-900 p-5">
                    <p className="text-sm text-slate-400">Active Suppliers</p>
                    <p className="mt-2 text-2xl font-bold text-green-400">
                        {suppliers.filter((s) => s.active).length}
                    </p>
                </div>

                <div className="rounded-xl border border-slate-700 bg-slate-900 p-5">
                    <p className="text-sm text-slate-400">Inactive Suppliers</p>
                    <p className="mt-2 text-2xl font-bold text-red-400">
                        {suppliers.filter((s) => !s.active).length}
                    </p>
                </div>
            </div>

            <div className="rounded-xl border border-slate-700 bg-slate-900">
                <div className="border-b border-slate-700 p-4">
                    <div className="relative max-w-md">
                        <Search
                            size={18}
                            className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400"
                        />
                        <input
                            value={search}
                            onChange={(e) => setSearch(e.target.value)}
                            placeholder="Search suppliers..."
                            className="w-full rounded-lg border border-slate-700 bg-slate-800 py-2.5 pl-10 pr-4 text-white outline-none focus:border-blue-500"
                        />
                    </div>
                </div>

                <div className="overflow-x-auto">
                    <table className="w-full text-left">
                        <thead className="bg-slate-800 text-xs uppercase text-slate-400">
                        <tr>
                            <th className="px-5 py-4">Supplier</th>
                            <th className="px-5 py-4">Contact Person</th>
                            <th className="px-5 py-4">Email</th>
                            <th className="px-5 py-4">Phone</th>
                            <th className="px-5 py-4">Status</th>
                            <th className="px-5 py-4">Actions</th>
                        </tr>
                        </thead>

                        <tbody className="divide-y divide-slate-800">
                        {filteredSuppliers.map((supplier) => (
                            <tr key={supplier.id} className="text-sm text-slate-300">
                                <td className="px-5 py-4 font-medium text-white">
                                    {supplier.name}
                                </td>
                                <td className="px-5 py-4">
                                    {supplier.contactPerson || "-"}
                                </td>
                                <td className="px-5 py-4">
                                    {supplier.email || "-"}
                                </td>
                                <td className="px-5 py-4">
                                    {supplier.phone || "-"}
                                </td>
                                <td className="px-5 py-4">
                    <span
                        className={`rounded-full px-3 py-1 text-xs ${
                            supplier.active
                                ? "bg-green-500/10 text-green-400"
                                : "bg-red-500/10 text-red-400"
                        }`}
                    >
                      {supplier.active ? "Active" : "Inactive"}
                    </span>
                                </td>
                                <td className="px-5 py-4">
                                    <div className="flex items-center gap-3">
                                        <button
                                            onClick={() => setSelectedSupplier(supplier)}
                                            className="text-blue-400 hover:text-blue-300"
                                            title="Edit supplier"
                                        >
                                            <Pencil size={17} />
                                        </button>

                                        {supplier.active && (
                                            <button
                                                onClick={() => handleDeactivate(supplier.id)}
                                                className="text-red-400 hover:text-red-300"
                                                title="Deactivate supplier"
                                            >
                                                <Ban size={17} />
                                            </button>
                                        )}
                                    </div>
                                </td>
                            </tr>
                        ))}

                        {filteredSuppliers.length === 0 && (
                            <tr>
                                <td colSpan="6" className="px-5 py-12 text-center">
                                    <Users
                                        size={30}
                                        className="mx-auto mb-3 text-slate-600"
                                    />
                                    <p className="text-slate-400">
                                        No suppliers found
                                    </p>
                                </td>
                            </tr>
                        )}
                        </tbody>
                    </table>
                </div>
            </div>

            {showForm && (
                <SupplierForm
                    onClose={() => setShowForm(false)}
                    onSuccess={fetchSuppliers}
                />
            )}

            {selectedSupplier && (
                <SupplierForm
                    supplier={selectedSupplier}
                    onClose={() => setSelectedSupplier(null)}
                    onSuccess={fetchSuppliers}
                />
            )}
        </div>
    );
}

export default Suppliers;
