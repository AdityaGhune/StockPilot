
import { useEffect, useState } from "react";
import { Tags, Plus, RefreshCw, Pencil, Trash2 } from "lucide-react";

import axiosInstance from "../api/axiosInstance";
import CategoryForm from "../components/common/CategoryForm";
import toast from "react-hot-toast";

function Categories() {
    const [categories, setCategories] = useState([]);
    const [loading, setLoading] = useState(true);
    const [showForm, setShowForm] = useState(false);
    const [selectedCategory, setSelectedCategory] = useState(null);

    const fetchCategories = async () => {
        try {
            setLoading(true);

            const response = await axiosInstance.get("/categories");

            setCategories(response.data);

        } catch (error) {
            toast.error("Unable to load categories.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchCategories();
    }, []);

    const handleDelete = async (category) => {
        const confirmed = window.confirm(
            `Are you sure you want to delete ${category.name}?`
        );

        if (!confirmed) return;

        try {
            await axiosInstance.delete(`/categories/${category.id}`);

            toast.success("Category deleted successfully.");

            fetchCategories();

        } catch (error) {
            toast.error(
                error.response?.data?.message ||
                "Unable to delete category. It may contain products."
            );
        }
    };

    return (
        <div className="space-y-6">

            {/* Heading */}
            <div className="flex flex-wrap justify-between items-center gap-4">
                <div>
                    <div className="flex items-center gap-2 text-blue-400">
                        <Tags size={20} />
                        <span className="text-sm font-medium">INVENTORY</span>
                    </div>

                    <h1 className="text-3xl font-bold text-white mt-2">
                        Categories
                    </h1>

                    <p className="text-slate-400 mt-1">
                        Organize products into categories.
                    </p>
                </div>

                <button
                    onClick={() => setShowForm(true)}
                    className="flex items-center gap-2 bg-blue-600 hover:bg-blue-500 text-white px-4 py-2.5 rounded-lg"
                >
                    <Plus size={18} />
                    Add Category
                </button>
            </div>

            {/* Summary */}
            <div className="bg-slate-900 border border-slate-800 rounded-xl p-5">
                <p className="text-sm text-slate-400">Total Categories</p>

                <p className="text-2xl font-bold text-white mt-2">
                    {loading ? "..." : categories.length}
                </p>
            </div>

            {/* Category table */}
            <div className="bg-slate-900 border border-slate-800 rounded-xl overflow-hidden">

                <div className="flex justify-between items-center p-5 border-b border-slate-800">
                    <h2 className="text-white font-semibold">
                        Category List
                    </h2>

                    <button
                        onClick={fetchCategories}
                        disabled={loading}
                        className="text-slate-400 hover:text-white"
                    >
                        <RefreshCw size={18} />
                    </button>
                </div>

                <div className="overflow-x-auto">
                    <table className="w-full text-left">

                        <thead className="bg-slate-800/60 text-slate-400 text-xs uppercase">
                        <tr>
                            <th className="px-5 py-4">ID</th>
                            <th className="px-5 py-4">Category Name</th>
                            <th className="px-5 py-4">Description</th>
                            <th className="px-5 py-4">Actions</th>
                        </tr>
                        </thead>

                        <tbody className="divide-y divide-slate-800">

                        {loading ? (
                            <tr>
                                <td colSpan="4" className="text-center py-10 text-slate-400">
                                    Loading categories...
                                </td>
                            </tr>
                        ) : categories.length === 0 ? (
                            <tr>
                                <td colSpan="4" className="text-center py-10 text-slate-400">
                                    No categories found.
                                </td>
                            </tr>
                        ) : (
                            categories.map((category) => (
                                <tr
                                    key={category.id}
                                    className="hover:bg-slate-800/40 transition"
                                >
                                    <td className="px-5 py-4 text-slate-400">
                                        #{category.id}
                                    </td>

                                    <td className="px-5 py-4 text-white font-medium">
                                        {category.name}
                                    </td>

                                    <td className="px-5 py-4 text-slate-400">
                                        {category.description || "—"}
                                    </td>

                                    <td className="px-5 py-4">
                                        <div className="flex items-center gap-3">

                                            <button
                                                onClick={() => setSelectedCategory(category)}
                                                className="text-blue-400 hover:text-blue-300"
                                                title="Edit category"
                                            >
                                                <Pencil size={17} />
                                            </button>

                                            <button
                                                onClick={() => handleDelete(category)}
                                                className="text-red-400 hover:text-red-300"
                                                title="Delete category"
                                            >
                                                <Trash2 size={17} />
                                            </button>

                                        </div>
                                    </td>
                                </tr>
                            ))
                        )}

                        </tbody>
                    </table>
                </div>

            </div>

            {/* Create form */}
            {showForm && (
                <CategoryForm
                    onClose={() => setShowForm(false)}
                    onSuccess={fetchCategories}
                />
            )}

            {/* Edit form */}
            {selectedCategory && (
                <CategoryForm
                    category={selectedCategory}
                    onClose={() => setSelectedCategory(null)}
                    onSuccess={fetchCategories}
                />
            )}

        </div>
    );
}

export default Categories;
