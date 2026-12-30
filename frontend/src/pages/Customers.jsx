import { useEffect, useState } from "react";
import axiosInstance from "../api/axiosInstance";
import toast from "react-hot-toast";
import { Plus, Search, Pencil, Ban, Users } from "lucide-react";
import CustomerForm from "../components/common/CustomerForm";

function Customers() {
    const [customers, setCustomers] = useState([]);
    const [loading, setLoading] = useState(true);
    const [showForm, setShowForm] = useState(false);
    const [selectedCustomer, setSelectedCustomer] = useState(null);
    const [search, setSearch] = useState("");

    const fetchCustomers = async () => {
        try {
            const response = await axiosInstance.get("/customers");
            setCustomers(response.data);
        } catch (error) {
            toast.error("Unable to load customers");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchCustomers();
    }, []);

    const handleDeactivate = async (id) => {
        const confirmed = window.confirm(
            "Are you sure you want to deactivate this customer?"
        );

        if (!confirmed) return;

        try {
            await axiosInstance.delete(`/customers/${id}`);
            toast.success("Customer deactivated successfully");
            fetchCustomers();
        } catch (error) {
            toast.error(
                error.response?.data?.message || "Unable to deactivate customer"
            );
        }
    };

    const filteredCustomers = customers.filter((customer) =>
        [customer.name, customer.email, customer.phone]
            .filter(Boolean)
            .some((value) =>
                value.toLowerCase().includes(search.toLowerCase())
            )
    );

    if (loading) {
        return (
            <div className="p-6 text-slate-400">
                Loading customers...
            </div>
        );
    }

    return (
        <div className="space-y-6">
            {/* Header */}
            <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
                <div>
                    <h1 className="text-2xl font-bold text-white">Customers</h1>
                    <p className="mt-1 text-sm text-slate-400">
                        Manage your customer information
                    </p>
                </div>

                <button
                    onClick={() => setShowForm(true)}
                    className="flex items-center justify-center gap-2 rounded-lg bg-blue-600 px-4 py-2.5 text-white hover:bg-blue-700"
                >
                    <Plus size={18} />
                    Add Customer
                </button>
            </div>

            {/* Statistics */}
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
                <div className="rounded-xl border border-slate-700 bg-slate-900 p-5">
                    <p className="text-sm text-slate-400">Total Customers</p>
                    <p className="mt-2 text-2xl font-bold text-white">
                        {customers.length}
                    </p>
                </div>

                <div className="rounded-xl border border-slate-700 bg-slate-900 p-5">
                    <p className="text-sm text-slate-400">Active Customers</p>
                    <p className="mt-2 text-2xl font-bold text-green-400">
                        {customers.filter((c) => c.active).length}
                    </p>
                </div>

                <div className="rounded-xl border border-slate-700 bg-slate-900 p-5">
                    <p className="text-sm text-slate-400">Inactive Customers</p>
                    <p className="mt-2 text-2xl font-bold text-red-400">
                        {customers.filter((c) => !c.active).length}
                    </p>
                </div>
            </div>

            {/* Customer Table */}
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
                            placeholder="Search customers..."
                            className="w-full rounded-lg border border-slate-700 bg-slate-800 py-2.5 pl-10 pr-4 text-white outline-none focus:border-blue-500"
                        />
                    </div>
                </div>

                <div className="overflow-x-auto">
                    <table className="w-full text-left">
                        <thead className="bg-slate-800 text-xs uppercase text-slate-400">
                        <tr>
                            <th className="px-5 py-4">Customer</th>
                            <th className="px-5 py-4">Email</th>
                            <th className="px-5 py-4">Phone</th>
                            <th className="px-5 py-4">Address</th>
                            <th className="px-5 py-4">Status</th>
                            <th className="px-5 py-4">Actions</th>
                        </tr>
                        </thead>

                        <tbody className="divide-y divide-slate-800">
                        {filteredCustomers.map((customer) => (
                            <tr
                                key={customer.id}
                                className="text-sm text-slate-300"
                            >
                                <td className="px-5 py-4 font-medium text-white">
                                    {customer.name || "-"}
                                </td>

                                <td className="px-5 py-4">
                                    {customer.email || "-"}
                                </td>

                                <td className="px-5 py-4">
                                    {customer.phone || "-"}
                                </td>

                                <td className="max-w-xs truncate px-5 py-4">
                                    {customer.address || "-"}
                                </td>

                                <td className="px-5 py-4">
                    <span
                        className={`rounded-full px-3 py-1 text-xs ${
                            customer.active
                                ? "bg-green-500/10 text-green-400"
                                : "bg-red-500/10 text-red-400"
                        }`}
                    >
                      {customer.active ? "Active" : "Inactive"}
                    </span>
                                </td>

                                <td className="px-5 py-4">
                                    <div className="flex items-center gap-3">
                                        <button
                                            onClick={() => setSelectedCustomer(customer)}
                                            className="text-blue-400 hover:text-blue-300"
                                            title="Edit customer"
                                        >
                                            <Pencil size={17} />
                                        </button>

                                        {customer.active && (
                                            <button
                                                onClick={() => handleDeactivate(customer.id)}
                                                className="text-red-400 hover:text-red-300"
                                                title="Deactivate customer"
                                            >
                                                <Ban size={17} />
                                            </button>
                                        )}
                                    </div>
                                </td>
                            </tr>
                        ))}

                        {filteredCustomers.length === 0 && (
                            <tr>
                                <td colSpan="6" className="px-5 py-12 text-center">
                                    <Users
                                        size={30}
                                        className="mx-auto mb-3 text-slate-600"
                                    />
                                    <p className="text-slate-400">
                                        No customers found
                                    </p>
                                </td>
                            </tr>
                        )}
                        </tbody>
                    </table>
                </div>
            </div>

            {/* Add Customer */}
            {showForm && (
                <CustomerForm
                    onClose={() => setShowForm(false)}
                    onSuccess={fetchCustomers}
                />
            )}

            {/* Edit Customer */}
            {selectedCustomer && (
                <CustomerForm
                    customer={selectedCustomer}
                    onClose={() => setSelectedCustomer(null)}
                    onSuccess={fetchCustomers}
                />
            )}
        </div>
    );
}

export default Customers;
