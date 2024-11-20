import React, { useState, useEffect } from 'react';
import { getAllOrders, fulfillOrder } from '../services/OrderService';

const OrderFulfillment = () => {
    const [orders, setOrders] = useState([]);
    const [error, setError] = useState(null);
    const [loading, setLoading] = useState(true);
    const [successMessage, setSuccessMessage] = useState('');

    useEffect(() => {
        fetchAllOrders();
    }, []);

    const fetchAllOrders = async () => {
        try {
            setLoading(true);
            const response = await getAllOrders();
            setOrders(response.data);
            setError(null);
        } catch (err) {
            setError('Failed to fetch orders. Please try again later.');
            console.error('Error fetching orders:', err);
        } finally {
            setLoading(false);
        }
    };

    const handleFulfillOrder = async (orderId) => {
        try {
            await fulfillOrder(orderId);
            setSuccessMessage('Order fulfilled successfully!');
            await fetchAllOrders();
            setTimeout(() => setSuccessMessage(''), 3000);
        } catch (err) {
            setError('Failed to fulfill order. Please try again.');
            console.error('Error fulfilling order:', err);
        }
    };

    const getStatusBadgeClass = (status) => {
        switch (status) {
            case 'PENDING':
                return 'bg-warning text-dark';
            case 'FULFILLED':
                return 'bg-success text-white';
            default:
                return 'bg-secondary text-white';
        }
    };

    if (loading) {
        return (
            <div className="d-flex justify-content-center align-items-center p-5">
                <div className="spinner-border text-primary" role="status">
                    <span className="visually-hidden">Loading...</span>
                </div>
            </div>
        );
    }

    return (
        <div className="container-fluid p-4">
            <h1 className="h2 mb-4">Order Fulfillment</h1>

            {error && (
                <div className="alert alert-danger alert-dismissible fade show" role="alert">
                    {error}
                    <button type="button" className="btn-close" onClick={() => setError(null)}></button>
                </div>
            )}

            {successMessage && (
                <div className="alert alert-success alert-dismissible fade show" role="alert">
                    {successMessage}
                    <button type="button" className="btn-close" onClick={() => setSuccessMessage('')}></button>
                </div>
            )}

            <div className="table-responsive">
                <table className="table table-striped table-bordered table-hover">
                    <thead className="table-light">
                        <tr>
                            <th>Order ID</th>
                            <th>Customer ID</th>
                            <th>Status</th>
                            <th>Items</th>
                            <th>Total Price</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        {orders.length === 0 ? (
                            <tr>
                                <td colSpan="6" className="text-center text-muted p-4">
                                    No orders found
                                </td>
                            </tr>
                        ) : (
                            orders.map((order) => (
                                <tr key={order.id}>
                                    <td>{order.id}</td>
                                    <td>{order.customerId}</td>
                                    <td>
                                        <span className={`badge ${getStatusBadgeClass(order.status)} rounded-pill`}>
                                            {order.status}
                                        </span>
                                    </td>
                                    <td>
                                        <ul className="list-unstyled mb-0">
                                            {order.recipes?.map((recipe) => (
                                                <li key={recipe.id} className="mb-1">
                                                    • {recipe.name}
                                                </li>
                                            ))}
                                        </ul>
                                    </td>
                                    <td>${order.totalPrice?.toFixed(2)}</td>
                                    <td>
                                        <button
                                            className={`btn ${order.status === 'FULFILLED' ? 'btn-secondary' : 'btn-success'}`}
                                            onClick={() => handleFulfillOrder(order.id)}
                                            disabled={order.status === 'FULFILLED'}
                                        >
                                            {order.status === 'FULFILLED' ? 'Fulfilled' : 'Fulfill Order'}
                                        </button>
                                    </td>
                                </tr>
                            ))
                        )}
                    </tbody>
                </table>
            </div>
        </div>
    );
};

export default OrderFulfillment;