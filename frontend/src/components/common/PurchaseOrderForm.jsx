
import { useEffect, useState } from "react";
import axiosInstance from "../../api/axiosInstance";
import toast from "react-hot-toast";
import { X, Plus, Trash2 } from "lucide-react";

function PurchaseOrderForm({ onClose, onSuccess }) {
    const [suppliers, setSuppliers] = useState([]);
    const [products, setProducts] = useState([]);

    const [supplierId, setSupplierId] = useState("");
    const [notes, setNotes] = useState("");

    const [items, setItems] = useState([
        { productId: "", quantity: 1, unitCost: "" },
    ]);

    const [loading, setLoading] = useState(false);
    const [dataLoading, setDataLoading] = useState(true);

    useEffect(() => {
        const fetchData = async () => {
            try {
                const [supplierResponse, productResponse] = await Promise.all([
                    axiosInstance.get("/suppliers"),
                    axiosInstance.get("/products", {
                        params: { page: 0, size: 100 },
                    }),
                ]);

                setSuppliers(
                    supplierResponse.data.filter((supplier) => supplier.active)
                );

                setProducts(
                    productResponse.data.content.filter((product) => product.active)
                );
            } catch (error) {
                toast.error("Unable to load suppliers or products");
            } finally {
                setDataLoading(false);
            }
        };

        fetchData();
    }, []);

    const handleProductChange = (index, productId) => {
        const selectedProduct = products.find(
            (product) => String(product.id) === productId
        );

        setItems((prev) =>
            prev.map((item, i) =>
                i === index
                    ? {
                        ...item,
                        productId,
                        unitCost: selectedProduct
                            ? String(selectedProduct.purchasePrice)
                            : "",
                    }
                    : item
            )
        );
    };

    const handleItemChange = (index, field, value) => {
        setItems((prev) =>
            prev.map((item, i) =>
                i === index ? { ...item, [field]: value } : item
            )
        );
    };

    const addItem = () => {
        setItems((prev) => [
            ...prev,
            { productId: "", quantity: 1, unitCost: "" },
        ]);
    };

    const removeItem = (index) => {
        if (items.length === 1) {
            toast.error("At least one product is required");
            return;
        }

        setItems((prev) => prev.filter((_, i) => i !== index));
    };

    const calculateLineTotal = (item) => {
        return (Number(item.quantity) || 0) * (Number(item.unitCost) || 0);
    };

    const totalAmount = items.reduce(
        (total, item) => total + calculateLineTotal(item),
        0
    );

    const handleSubmit = async (e) => {
        e.preventDefault();

        if (!supplierId) {
            toast.error("Please select a supplier");
            return;
        }

        if (
            items.some(
                (item) =>
                    !item.productId ||
                    Number(item.quantity) <= 0 ||
                    !item.unitCost ||
                    !Number.isFinite(Number(item.unitCost)) ||
                    Number(item.unitCost) <= 0
            )
        ) {
            toast.error("Please enter valid product, quantity and unit cost");
            return;
        }

        const productIds = items.map((item) => Number(item.productId));

        if (new Set(productIds).size !== productIds.length) {
            toast.error("A product cannot be added more than once");
            return;
        }

        const requestData = {
            supplierId: Number(supplierId),
            notes: notes.trim(),
            items: items.map((item) => ({
                productId: Number(item.productId),
                quantity: Number(item.quantity),
                unitCost: Number(item.unitCost),
            })),
        };

        setLoading(true);

        try {
            await axiosInstance.post("/purchase-orders", requestData);

            toast.success("Purchase order created successfully");
            onSuccess();
            onClose();
        } catch (error) {
            toast.error(
                error.response?.data?.message || "Unable to create purchase order"
            );
        } finally {
            setLoading(false);
        }
    };

    if (dataLoading) {
        return (
            <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4">
                <div className="rounded-xl bg-slate-900 p-6 text-slate-300">
                    Loading form data...
                </div>
            </div>
        );
    }

    return (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4">
            <div className="max-h-[90vh] w-full max-w-4xl overflow-y-auto rounded-xl border border-slate-700 bg-slate-900 p-6">
                <div className="mb-6 flex items-center justify-between">
                    <div>
                        <h2 className="text-xl font-semibold text-white">
                            Create Purchase Order
                        </h2>
                        <p className="mt-1 text-sm text-slate-400">
                            Add supplier and products to your purchase order.
                        </p>
                    </div>

                    <button
                        type="button"
                        onClick={onClose}
                        className="text-slate-400 hover:text-white"
                    >
                        <X size={20} />
                    </button>
                </div>

                {suppliers.length === 0 || products.length === 0 ? (
                    <div className="rounded-lg border border-amber-500/30 bg-amber-500/10 p-4 text-sm text-amber-300">
                        {suppliers.length === 0
                            ? "No active suppliers available. Add an active supplier first."
                            : "No active products available. Add an active product first."}
                    </div>
                ) : (
                    <form onSubmit={handleSubmit} className="space-y-6">
                        {/* Supplier */}
                        <div>
                            <label className="text-sm text-slate-300">
                                Select Supplier *
                            </label>

                            <select
                                value={supplierId}
                                onChange={(e) => setSupplierId(e.target.value)}
                                required
                                className="form-input"
                            >
                                <option value="">Choose supplier</option>

                                {suppliers.map((supplier) => (
                                    <option key={supplier.id} value={supplier.id}>
                                        {supplier.name}
                                    </option>
                                ))}
                            </select>
                        </div>

                        {/* Products */}
                        <div>
                            <div className="mb-3 flex items-center justify-between">
                                <h3 className="font-semibold text-white">Order Items</h3>

                                <button
                                    type="button"
                                    onClick={addItem}
                                    className="flex items-center gap-2 text-sm text-blue-400 hover:text-blue-300"
                                >
                                    <Plus size={16} />
                                    Add Product
                                </button>
                            </div>

                            <div className="space-y-4">
                                {items.map((item, index) => (
                                    <div
                                        key={index}
                                        className="rounded-lg border border-slate-700 bg-slate-800/50 p-4"
                                    >
                                        <div className="mb-3 flex items-center justify-between">
                      <span className="text-sm font-medium text-slate-300">
                        Product {index + 1}
                      </span>

                                            <button
                                                type="button"
                                                onClick={() => removeItem(index)}
                                                className="text-red-400 hover:text-red-300"
                                                title="Remove product"
                                            >
                                                <Trash2 size={17} />
                                            </button>
                                        </div>

                                        <div className="grid grid-cols-1 gap-4 md:grid-cols-3">
                                            <div>
                                                <label className="text-xs text-slate-400">
                                                    Product *
                                                </label>

                                                <select
                                                    value={item.productId}
                                                    onChange={(e) =>
                                                        handleProductChange(index, e.target.value)
                                                    }
                                                    required
                                                    className="form-input"
                                                >
                                                    <option value="">Select product</option>

                                                    {products.map((product) => (
                                                        <option
                                                            key={product.id}
                                                            value={product.id}
                                                            disabled={items.some(
                                                                (otherItem, otherIndex) =>
                                                                    otherIndex !== index &&
                                                                    String(otherItem.productId) ===
                                                                    String(product.id)
                                                            )}
                                                        >
                                                            {product.name} ({product.sku})
                                                        </option>
                                                    ))}
                                                </select>
                                            </div>

                                            <div>
                                                <label className="text-xs text-slate-400">
                                                    Quantity *
                                                </label>

                                                <input
                                                    type="number"
                                                    min="1"
                                                    step="1"
                                                    required
                                                    value={item.quantity}
                                                    onChange={(e) =>
                                                        handleItemChange(
                                                            index,
                                                            "quantity",
                                                            e.target.value
                                                        )
                                                    }
                                                    className="form-input"
                                                />
                                            </div>

                                            <div>
                                                <label className="text-xs text-slate-400">
                                                    Unit Cost (₹) *
                                                </label>

                                                <input
                                                    type="number"
                                                    min="0.01"
                                                    step="0.01"
                                                    required
                                                    value={item.unitCost}
                                                    onChange={(e) =>
                                                        handleItemChange(
                                                            index,
                                                            "unitCost",
                                                            e.target.value
                                                        )
                                                    }
                                                    className="form-input"
                                                />
                                            </div>
                                        </div>

                                        <div className="mt-3 text-right text-sm text-slate-400">
                                            Line Total:{" "}
                                            <span className="font-semibold text-white">
                        ₹{calculateLineTotal(item).toFixed(2)}
                      </span>
                                        </div>
                                    </div>
                                ))}
                            </div>
                        </div>

                        {/* Notes */}
                        <div>
                            <label className="text-sm text-slate-300">Notes</label>

                            <textarea
                                value={notes}
                                onChange={(e) => setNotes(e.target.value)}
                                maxLength={500}
                                rows={3}
                                className="form-input resize-none"
                                placeholder="Additional order information..."
                            />
                        </div>

                        {/* Total */}
                        <div className="flex justify-between rounded-lg border border-slate-700 bg-slate-800 p-4">
              <span className="font-medium text-slate-300">
                Grand Total
              </span>

                            <span className="text-xl font-bold text-white">
                ₹{totalAmount.toFixed(2)}
              </span>
                        </div>

                        {/* Actions */}
                        <div className="flex justify-end gap-3">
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
                                {loading ? "Creating..." : "Create Purchase Order"}
                            </button>
                        </div>
                    </form>
                )}
            </div>
        </div>
    );
}

export default PurchaseOrderForm;