
import { useEffect, useState } from "react";
import { X } from "lucide-react";
import axiosInstance from "../../api/axiosInstance";
import toast from "react-hot-toast";



function ProductForm({ onClose, onSuccess, product=null }) {

    const initialForm = {
        name: product?.name || "",
        description: product?.description || "",
        sku: product?.sku || "",
        purchasePrice: product?.purchasePrice ?? "",
        sellingPrice: product?.sellingPrice ?? "",
        categoryId: product?.categoryId ?? "",
        reorderLevel: product?.reorderLevel ?? "0",
    };

    const [form, setForm] = useState(initialForm);
    const [categories, setCategories] = useState([]);
    const [loadingCategories, setLoadingCategories] = useState(true);
    const [saving, setSaving] = useState(false);


    useEffect(() => {
        const fetchCategories = async () => {
            try {
                const response = await axiosInstance.get("/categories");
                setCategories(response.data);
            } catch (error) {
                toast.error("Unable to load categories.");
            } finally {
                setLoadingCategories(false);
            }
        };

        fetchCategories();
    }, []);

    const handleChange = (e) => {
        const { name, value } = e.target;

        setForm((previous) => ({
            ...previous,
            [name]: value,
        }));
    };

    const handleSubmit = async (e) => {
        e.preventDefault();

        if (
            Number(form.purchasePrice) < 0 ||
            Number(form.sellingPrice) < 0 ||
            !Number.isFinite(Number(form.reorderLevel)) ||
            Number(form.reorderLevel) < 0 ||
            !Number.isInteger(Number(form.reorderLevel))
        ) {
            toast.error("Enter valid prices and reorder level.");
            return;
        }

        const request = {
            ...form,
            purchasePrice: Number(form.purchasePrice),
            sellingPrice: Number(form.sellingPrice),
            categoryId: Number(form.categoryId),
            reorderLevel: Number(form.reorderLevel),
        };

        try {
            setSaving(true);

            if (product) {
                await axiosInstance.put(`/products/${product.id}`, request);
                toast.success("Product updated successfully.");
            } else {
                await axiosInstance.post("/products", request);
                toast.success("Product created successfully.");
            }

            toast.success("Product created successfully.");
            onSuccess();
            onClose();
        } catch (error) {
            const message = error.response?.data?.message;

            toast.error(message || "Unable to create product.");
        } finally {
            setSaving(false);
        }
    };

    return (
        <div className="fixed inset-0 z-50 bg-black/70 flex items-center justify-center p-4">
            <div className="bg-slate-900 border border-slate-800 rounded-2xl w-full max-w-2xl max-h-[90vh] overflow-y-auto">

                <div className="flex justify-between items-center p-6 border-b border-slate-800">
                    <div>
                        <h2 className="text-xl font-bold text-white">
                            {product ? "Edit Product" : "Add New Product"}
                        </h2>
                        <p className="text-sm text-slate-400 mt-1">
                            Enter product information below.
                        </p>
                    </div>

                    <button onClick={onClose} className="text-slate-400 hover:text-white">
                        <X size={22} />
                    </button>
                </div>

                <form onSubmit={handleSubmit} className="p-6 space-y-5">

                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                        <div>
                            <label className="text-sm text-slate-300">Product Name *</label>
                            <input
                                name="name"
                                value={form.name}
                                onChange={handleChange}
                                maxLength={150}
                                required
                                className="form-input"
                                placeholder="Enter product name"
                            />
                        </div>

                        <div>
                            <label className="text-sm text-slate-300">SKU *</label>
                            <input
                                name="sku"
                                value={form.sku}
                                onChange={handleChange}
                                maxLength={50}
                                required
                                className="form-input"
                                placeholder="e.g. PROD-001"
                            />
                        </div>
                    </div>

                    <div>
                        <label className="text-sm text-slate-300">Description</label>
                        <textarea
                            name="description"
                            value={form.description}
                            onChange={handleChange}
                            maxLength={1000}
                            rows={3}
                            className="form-input"
                            placeholder="Product description"
                        />
                    </div>

                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                        <div>
                            <label className="text-sm text-slate-300">Purchase Price *</label>
                            <input
                                type="number"
                                name="purchasePrice"
                                value={form.purchasePrice}
                                onChange={handleChange}
                                min="0"
                                step="0.01"
                                required
                                className="form-input"
                                placeholder="0.00"
                            />
                        </div>

                        <div>
                            <label className="text-sm text-slate-300">Selling Price *</label>
                            <input
                                type="number"
                                name="sellingPrice"
                                value={form.sellingPrice}
                                onChange={handleChange}
                                min="0"
                                step="0.01"
                                required
                                className="form-input"
                                placeholder="0.00"
                            />
                        </div>
                    </div>

                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                        <div>
                            <label className="text-sm text-slate-300">Category *</label>
                            <select
                                name="categoryId"
                                value={form.categoryId}
                                onChange={handleChange}
                                required
                                disabled={loadingCategories}
                                className="form-input"
                            >
                                <option value="">
                                    {loadingCategories ? "Loading..." : "Select category"}
                                </option>

                                {categories.map((category) => (
                                    <option key={category.id} value={category.id}>
                                        {category.name}
                                    </option>
                                ))}
                            </select>
                        </div>

                        <div>
                            <label className="text-sm text-slate-300">Reorder Level *</label>
                            <input
                                type="number"
                                name="reorderLevel"
                                value={form.reorderLevel}
                                onChange={handleChange}
                                min="0"
                                step="1"
                                required
                                className="form-input"
                            />
                        </div>
                    </div>

                    <p className="text-xs text-slate-500">
                        Initial stock quantity is zero. Stock increases through purchase orders.
                    </p>

                    <div className="flex justify-end gap-3 pt-4 border-t border-slate-800">
                        <button
                            type="button"
                            onClick={onClose}
                            className="px-5 py-2.5 rounded-lg bg-slate-800 text-slate-300"
                        >
                            Cancel
                        </button>

                        <button
                            type="submit"
                            disabled={saving || loadingCategories || categories.length === 0}
                            className="px-5 py-2.5 rounded-lg bg-blue-600 hover:bg-blue-500 text-white disabled:opacity-50"
                        >
                            {saving
                                ? "Saving..."
                                : product
                                    ? "Update Product"
                                    : "Create Product"}
                        </button>
                    </div>

                </form>
            </div>
        </div>
    );
}

export default ProductForm;