
import { useState } from "react";
import { X } from "lucide-react";
import axiosInstance from "../../api/axiosInstance";
import toast from "react-hot-toast";

function CategoryForm({ category = null, onClose, onSuccess }) {
    const [form, setForm] = useState({
        name: category?.name || "",
        description: category?.description || "",
    });

    const [saving, setSaving] = useState(false);

    const handleChange = (e) => {
        const { name, value } = e.target;

        setForm((previous) => ({
            ...previous,
            [name]: value,
        }));
    };

    const handleSubmit = async (e) => {
        e.preventDefault();

        try {
            setSaving(true);

            if (category) {
                await axiosInstance.put(
                    `/categories/${category.id}`,
                    form
                );

                toast.success("Category updated successfully.");
            } else {
                await axiosInstance.post("/categories", form);

                toast.success("Category created successfully.");
            }

            onSuccess();
            onClose();

        } catch (error) {
            toast.error(
                error.response?.data?.message || "Unable to save category."
            );
        } finally {
            setSaving(false);
        }
    };

    return (
        <div className="fixed inset-0 z-50 bg-black/70 flex items-center justify-center p-4">
            <div className="bg-slate-900 border border-slate-800 rounded-2xl w-full max-w-lg">

                <div className="flex justify-between items-center p-6 border-b border-slate-800">
                    <div>
                        <h2 className="text-xl font-bold text-white">
                            {category ? "Edit Category" : "Add New Category"}
                        </h2>

                        <p className="text-sm text-slate-400 mt-1">
                            Manage category information.
                        </p>
                    </div>

                    <button
                        onClick={onClose}
                        className="text-slate-400 hover:text-white"
                    >
                        <X size={22} />
                    </button>
                </div>

                <form onSubmit={handleSubmit} className="p-6 space-y-5">

                    <div>
                        <label className="text-sm text-slate-300">
                            Category Name *
                        </label>

                        <input
                            name="name"
                            value={form.name}
                            onChange={handleChange}
                            maxLength={100}
                            required
                            placeholder="Enter category name"
                            className="form-input"
                        />
                    </div>

                    <div>
                        <label className="text-sm text-slate-300">
                            Description
                        </label>

                        <textarea
                            name="description"
                            value={form.description}
                            onChange={handleChange}
                            maxLength={500}
                            rows={4}
                            placeholder="Enter category description"
                            className="form-input"
                        />
                    </div>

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
                            disabled={saving}
                            className="px-5 py-2.5 rounded-lg bg-blue-600 hover:bg-blue-500 text-white disabled:opacity-50"
                        >
                            {saving
                                ? "Saving..."
                                : category
                                    ? "Update Category"
                                    : "Create Category"}
                        </button>
                    </div>

                </form>
            </div>
        </div>
    );
}

export default CategoryForm;
