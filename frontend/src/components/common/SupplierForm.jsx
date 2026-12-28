
import { useEffect, useState } from "react";
import axiosInstance from "../../api/axiosInstance";
import toast from "react-hot-toast";
import { X } from "lucide-react";

function SupplierForm({ supplier = null, onClose, onSuccess }) {
    const [formData, setFormData] = useState({
        name: "",
        contactPerson: "",
        email: "",
        phone: "",
        address: "",
    });

    const [loading, setLoading] = useState(false);

    const isEditing = Boolean(supplier);

    useEffect(() => {
        if (supplier) {
            setFormData({
                name: supplier.name || "",
                contactPerson: supplier.contactPerson || "",
                email: supplier.email || "",
                phone: supplier.phone || "",
                address: supplier.address || "",
            });
        }
    }, [supplier]);

    const handleChange = (e) => {
        const { name, value } = e.target;

        setFormData((prev) => ({
            ...prev,
            [name]: value,
        }));
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setLoading(true);

        try {
            if (isEditing) {
                await axiosInstance.put(`/suppliers/${supplier.id}`, formData);
                toast.success("Supplier updated successfully");
            } else {
                await axiosInstance.post("/suppliers", formData);
                toast.success("Supplier created successfully");
            }

            onSuccess();
            onClose();
        } catch (error) {
            toast.error(
                error.response?.data?.message || "Unable to save supplier"
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4">
            <div className="w-full max-w-lg rounded-xl border border-slate-700 bg-slate-900 p-6">
                <div className="mb-6 flex items-center justify-between">
                    <h2 className="text-xl font-semibold text-white">
                        {isEditing ? "Edit Supplier" : "Add Supplier"}
                    </h2>

                    <button
                        type="button"
                        onClick={onClose}
                        className="text-slate-400 hover:text-white"
                    >
                        <X size={20} />
                    </button>
                </div>

                <form onSubmit={handleSubmit} className="space-y-4">
                    <div>
                        <label className="text-sm text-slate-300">Supplier Name *</label>
                        <input
                            name="name"
                            value={formData.name}
                            onChange={handleChange}
                            required
                            maxLength={150}
                            className="form-input"
                            placeholder="Enter supplier name"
                        />
                    </div>

                    <div>
                        <label className="text-sm text-slate-300">Contact Person</label>
                        <input
                            name="contactPerson"
                            value={formData.contactPerson}
                            onChange={handleChange}
                            maxLength={100}
                            className="form-input"
                            placeholder="Enter contact person"
                        />
                    </div>

                    <div>
                        <label className="text-sm text-slate-300">Email</label>
                        <input
                            type="email"
                            name="email"
                            value={formData.email}
                            onChange={handleChange}
                            maxLength={150}
                            className="form-input"
                            placeholder="Enter email address"
                        />
                    </div>

                    <div>
                        <label className="text-sm text-slate-300">Phone</label>
                        <input
                            type="tel"
                            name="phone"
                            value={formData.phone}
                            onChange={handleChange}
                            maxLength={20}
                            className="form-input"
                            placeholder="Enter phone number"
                        />
                    </div>

                    <div>
                        <label className="text-sm text-slate-300">Address</label>
                        <textarea
                            name="address"
                            value={formData.address}
                            onChange={handleChange}
                            maxLength={500}
                            rows={3}
                            className="form-input resize-none"
                            placeholder="Enter supplier address"
                        />
                    </div>

                    <div className="flex justify-end gap-3 pt-2">
                        <button
                            type="button"
                            onClick={onClose}
                            className="rounded-lg border border-slate-700 px-4 py-2 text-slate-300 hover:bg-slate-800"
                        >
                            Cancel
                        </button>

                        <button
                            type="submit"
                            disabled={loading}
                            className="rounded-lg bg-blue-600 px-5 py-2 text-white hover:bg-blue-700 disabled:opacity-50"
                        >
                            {loading
                                ? "Saving..."
                                : isEditing
                                    ? "Update Supplier"
                                    : "Create Supplier"}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
}

export default SupplierForm;
