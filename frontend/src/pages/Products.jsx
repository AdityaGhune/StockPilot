
import { useEffect, useState } from "react";
import { Package, Plus, Search, RefreshCw,Trash2 } from "lucide-react";
import axiosInstance from "../api/axiosInstance";
import toast from "react-hot-toast";
import ProductForm from "../components/common/ProductForm";

function Products() {
    const [products, setProducts] = useState([]);
    const [loading, setLoading] = useState(true);
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [totalElements, setTotalElements] = useState(0);
    const [showForm, setShowForm] = useState(false);
    const [selectedProduct, setSelectedProduct] = useState(null);
    const [search, setSearch] = useState("");
    const [categoryId, setCategoryId] = useState("");
    const [minPrice, setMinPrice] = useState("");
    const [maxPrice, setMaxPrice] = useState("");
    const [categories, setCategories] = useState([]);
    const [debouncedSearch, setDebouncedSearch] = useState("");

    const pageSize = 10;

    const fetchProducts = async () => {
        try {
            setLoading(true);

            const response = await axiosInstance.get("/products", {
                params: {
                    page,
                    size: pageSize,
                    search: debouncedSearch || undefined,
                    categoryId: categoryId || undefined,
                    minPrice: minPrice || undefined,
                    maxPrice: maxPrice || undefined,
                },
            });

            const data = response.data;

            setProducts(data.content);
            setTotalPages(data.totalPages);
            setTotalElements(data.totalElements);
        } catch (error) {
            toast.error("Unable to load products.");
            console.error("Product loading error:", error);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        console.log("Product filters:", {
            page,
            size: pageSize,
            search,
            categoryId,
            minPrice,
            maxPrice,
        });
        fetchProducts();
    }, [page, search, categoryId, minPrice, maxPrice]);

    useEffect(()=>{
        const fetchCategories = async ()=>{
            try {
                const response = await axiosInstance.get("/categories");
                setCategories(response.data);
            }catch (error){
                toast.error("unable to load categories");
            }
        };
        fetchCategories();
    },[]);

    useEffect(()=>{
        const timer = setTimeout(()=>{
            setDebouncedSearch(search);
        },500);

        return ()=>clearTimeout(timer);
    },[search]);

    const formatPrice = (price) =>
        new Intl.NumberFormat("en-IN", {
            style: "currency",
            currency: "INR",
            maximumFractionDigits: 2,
        }).format(price);

    const handleDeactivate = async (product) => {
        const confirmed = window.confirm(
            `Are you sure you want to deactivate ${product.name}?`
        );

        if (!confirmed) return;

        try {
            await axiosInstance.delete(`/products/${product.id}`);

            toast.success("Product deactivated successfully.");

            fetchProducts();
        } catch (error) {
            toast.error(
                error.response?.data?.message || "Unable to deactivate product."
            );
        }
    };

    return (
        <div className="space-y-6">

            {/* Page heading */}
            <div className="flex flex-wrap justify-between items-center gap-4">
                <div>
                    <div className="flex items-center gap-2 text-blue-400">
                        <Package size={20} />
                        <span className="text-sm font-medium">INVENTORY</span>
                    </div>

                    <h1 className="text-3xl font-bold text-white mt-2">
                        Products
                    </h1>

                    <p className="text-slate-400 mt-1">
                        Manage your product catalogue and stock information.
                    </p>
                </div>

                <button
                    className="flex items-center gap-2 bg-blue-600 hover:bg-blue-500 text-white px-4 py-2.5 rounded-lg transition"
                    onClick={() => setShowForm(true)}
                >
                    <Plus size={18} />
                    Add Product
                </button>
            </div>

            {/* Product count */}
            <div className="bg-slate-900 border border-slate-800 rounded-xl p-5">
                <p className="text-sm text-slate-400">Total Products</p>
                <p className="text-2xl font-bold text-white mt-2">
                    {loading ? "..." : totalElements}
                </p>
            </div>

            {/* Product table */}
            <div className="bg-slate-900 border border-slate-800 rounded-xl overflow-hidden">

                <div className="flex justify-between items-center p-5 border-b border-slate-800">
                    <h2 className="text-white font-semibold">
                        Product Catalogue
                    </h2>

                    <button
                        onClick={fetchProducts}
                        disabled={loading}
                        className="text-slate-400 hover:text-white"
                        title="Refresh products"
                    >
                        <RefreshCw size={18} />
                    </button>
                </div>

                <div className="overflow-x-auto">


                    <div className="bg-slate-900 border border-slate-800 rounded-xl p-5">
                        <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">

                            {/* Search */}
                            <div>
                                <label className="text-sm text-slate-400 mb-2 block">
                                    Search Products
                                </label>

                                <div className="relative">
                                    <Search
                                        size={18}
                                        className="absolute left-3 top-3 text-slate-500"
                                    />

                                    <input
                                        value={search}
                                        onChange={(e) => {
                                            setSearch(e.target.value);
                                            setPage(0);
                                        }}
                                        placeholder="Search name or SKU"
                                        className="form-input pl-10"
                                    />
                                </div>
                            </div>

                            {/* Category */}
                            <div>
                                <label className="text-sm text-slate-400 mb-2 block">
                                    Category
                                </label>

                                <select
                                    value={categoryId}
                                    onChange={(e) => {
                                        setCategoryId(e.target.value);
                                        setPage(0);
                                    }}
                                    className="form-input"
                                >
                                    <option value="">All Categories</option>

                                    {categories.map((category) => (
                                        <option key={category.id} value={category.id}>
                                            {category.name}
                                        </option>
                                    ))}
                                </select>
                            </div>

                            {/* Minimum price */}
                            <div>
                                <label className="text-sm text-slate-400 mb-2 block">
                                    Minimum Price
                                </label>

                                <input
                                    type="number"
                                    min="0"
                                    step="0.01"
                                    value={minPrice}
                                    onChange={(e) => {
                                        setMinPrice(e.target.value);
                                        setPage(0);
                                    }}
                                    placeholder="Minimum price"
                                    className="form-input"
                                />
                            </div>

                            {/* Maximum price */}
                            <div>
                                <label className="text-sm text-slate-400 mb-2 block">
                                    Maximum Price
                                </label>

                                <input
                                    type="number"
                                    min="0"
                                    step="0.01"
                                    value={maxPrice}
                                    onChange={(e) => {
                                        setMaxPrice(e.target.value);
                                        setPage(0);
                                    }}
                                    placeholder="Maximum price"
                                    className="form-input"
                                />
                            </div>

                        </div>
                    </div>


                    <table className="w-full text-left">
                        <thead className="bg-slate-800/60 text-slate-400 text-xs uppercase">
                        <tr>
                            <th className="px-5 py-4">Product</th>
                            <th className="px-5 py-4">SKU</th>
                            <th className="px-5 py-4">Category</th>
                            <th className="px-5 py-4">Purchase Price</th>
                            <th className="px-5 py-4">Selling Price</th>
                            <th className="px-5 py-4">Stock</th>
                            <th className="px-5 py-4">Status</th>
                            <th className="px-5 py-4">Actions</th>
                        </tr>
                        </thead>

                        <tbody className="divide-y divide-slate-800">
                        {loading ? (
                            <tr>
                                <td colSpan="7" className="text-center py-10 text-slate-400">
                                    Loading products...
                                </td>
                            </tr>
                        ) : products.length === 0 ? (
                            <tr>
                                <td colSpan="7" className="text-center py-10 text-slate-400">
                                    No products found.
                                </td>
                            </tr>
                        ) : (
                            products.map((product) => (
                                <tr
                                    key={product.id}
                                    className="hover:bg-slate-800/40 transition"
                                >
                                    <td className="px-5 py-4 text-white font-medium">
                                        {product.name}
                                    </td>

                                    <td className="px-5 py-4 text-slate-400">
                                        {product.sku}
                                    </td>

                                    <td className="px-5 py-4 text-slate-400">
                                        {product.categoryName || "—"}
                                    </td>

                                    <td className="px-5 py-4 text-slate-300">
                                        {formatPrice(product.purchasePrice)}
                                    </td>

                                    <td className="px-5 py-4 text-slate-300">
                                        {formatPrice(product.sellingPrice)}
                                    </td>

                                    <td className="px-5 py-4 text-slate-300">
                                        {product.quantityInStock}
                                    </td>

                                    <td className="px-5 py-4">
                      <span className={`px-2.5 py-1 rounded-full text-xs ${
                          product.active
                              ? "bg-green-500/10 text-green-400"
                              : "bg-red-500/10 text-red-400"
                      }`}>
                        {product.active ? "Active" : "Inactive"}
                      </span>
                                    </td>
                                    <td className="px-5 py-4">
                                        <div className="flex items-center gap-3">
                                            <button
                                                onClick={() => setSelectedProduct(product)}
                                                className="text-blue-400 hover:text-blue-300 text-sm"
                                            >
                                                Edit
                                            </button>

                                            {product.active && (
                                                <button
                                                    onClick={() => handleDeactivate(product)}
                                                    className="text-red-400 hover:text-red-300"
                                                    title="Deactivate product"
                                                >
                                                    <Trash2 size={17} />
                                                </button>
                                            )}
                                        </div>
                                    </td>

                                </tr>
                            ))
                        )}
                        </tbody>
                    </table>
                </div>

                {/* Pagination */}
                <div className="flex flex-wrap justify-between items-center gap-3 p-5 border-t border-slate-800">
                    <p className="text-sm text-slate-400">
                        Page {totalPages === 0 ? 0 : page + 1} of {totalPages}
                    </p>

                    <div className="flex gap-2">
                        <button
                            disabled={page === 0 || loading}
                            onClick={() => setPage((previous) => previous - 1)}
                            className="px-4 py-2 rounded-lg bg-slate-800 text-white disabled:opacity-40"
                        >
                            Previous
                        </button>

                        <button
                            disabled={page >= totalPages - 1 || loading || totalPages === 0}
                            onClick={() => setPage((previous) => previous + 1)}
                            className="px-4 py-2 rounded-lg bg-blue-600 text-white disabled:opacity-40"
                        >
                            Next
                        </button>
                    </div>
                </div>

            </div>

            {showForm && (
                <ProductForm
                    onClose={() => setShowForm(false)}
                    onSuccess={fetchProducts}
                />
            )}
            {selectedProduct && (
                <ProductForm
                    product={selectedProduct}
                    onClose={() => setSelectedProduct(null)}
                    onSuccess={fetchProducts}
                />
            )}
        </div>
    );
}

export default Products;
