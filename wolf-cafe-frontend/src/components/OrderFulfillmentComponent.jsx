import React, { useState, useEffect } from 'react';
import { listRecipes } from '../services/RecipesService';

const OrderFulfillment = () => {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    fetchOrders();
  }, []);

  const fetchOrders = async () => {
    try {
      const response = await listRecipes();
      setOrders(response.data);
      setLoading(false);
    } catch (err) {
      setError('Failed to fetch orders');
      console.error('Error fetching orders:', err);
      setLoading(false);
    }
  };

  const handleFulfillOrder = async (id) => {
    try {
      await updateRecipe(id, { status: 'fulfilled' });
      await fetchOrders();
    } catch (err) {
      setError('Failed to fulfill order');
      console.error('Error fulfilling order:', err);
    }
  };

  if (loading) return <div>Loading...</div>;
  if (error) return <div>Error: {error}</div>;

  return (
    <div className="container">
      <h1 style={{ textAlign: 'center', margin: '20px 0' }}>Order Fulfillment</h1>
      
      <table className="table table-bordered">
        <thead>
          <tr>
            <th>Customer Name</th>
            <th>Item Ordered</th>
            <th>Price Paid (Change Due)</th>
            <th>Ingredients Needed</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {orders.map((order) => (
            <tr key={order.id}>
              <td>{order.customerName}</td>
              <td>{order.itemOrdered}</td>
              <td>${order.pricePaid.toFixed(2)}</td>
              <td>
                <ul style={{ listStyle: 'none', padding: 0 }}>
                  {order.ingredients.map((ingredient, idx) => (
                    <li key={idx}>• {ingredient.name} ({ingredient.amount})</li>
                  ))}
                </ul>
              </td>
              <td>
                <button 
                  className="btn btn-success"
                  onClick={() => handleFulfillOrder(order.id)}
                  style={{
                    backgroundColor: '#4CAF50',
                    border: 'none',
                    color: 'white',
                    padding: '10px 20px',
                    borderRadius: '4px',
                    cursor: 'pointer'
                  }}
                >
                  Fulfill Order
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      <style>{`
        .container {
          padding: 20px;
          max-width: 1200px;
          margin: 0 auto;
        }
        
        .table {
          width: 100%;
          border-collapse: collapse;
          margin-bottom: 1rem;
          background-color: transparent;
        }
        
        .table th,
        .table td {
          padding: 12px;
          vertical-align: top;
          border: 1px solid #dee2e6;
        }
        
        .table thead th {
          vertical-align: bottom;
          background-color: #f8f9fa;
          border-bottom: 2px solid #dee2e6;
        }
        
        .table tbody tr:hover {
          background-color: rgba(0,0,0,.075);
        }
        
        .btn:hover {
          opacity: 0.9;
        }
      `}</style>
    </div>
  );
};

export default OrderFulfillment;