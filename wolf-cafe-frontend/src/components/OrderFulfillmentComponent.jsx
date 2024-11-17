import React, { useState, useEffect } from 'react';
import { listRecipes } from '../services/RecipesService';

const OrderFulfillment = () => {
  const [orders, setOrders] = useState([]);
  const [error, setError] = useState(null);

  useEffect(() => {
    getAllOrders();
  }, []);

  function getAllOrders() {
    listRecipes().then((response) => {
      setOrders(response.data);
    }).catch(error => {
      console.error(error);
    });
  }

  const handleFulfillOrder = async (id) => {
    try {
      await updateRecipe(id, { status: 'fulfilled' }); //replace with orders
      getAllRecipes(); //replace with orders
    } catch (err) {
      setError('Failed to fulfill order');
      console.error('Error fulfilling order:', err);
    }
  };

  if (error) return <div>Error: {error}</div>;

  return (
    <div className="container">
      <h1>Order Fulfillment</h1>
      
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
              <td>placeholder</td>
              <td>
                <ul>
                  {order.ingredients.map((ingredient, idx) => (
                    <li key={idx}>• {ingredient.name} ({ingredient.amount})</li>
                  ))}
                </ul>
              </td>
              <td>
                <button 
                  className="btn btn-success"
                  onClick={() => handleFulfillOrder(order.id)}>
                  Fulfill Order
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
};

export default OrderFulfillment;