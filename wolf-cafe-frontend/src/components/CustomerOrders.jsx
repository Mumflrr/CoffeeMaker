import React, { useEffect, useState } from 'react';
import { getCustomerOrders } from '../services/OrderService';

const CustomerOrders = () => {
  const [orders, setOrders] = useState([]);

  useEffect(() => {
    // Replace with your API endpoint to fetch orders for the logged-in user
    getCustomerOrders()
      .then(response => {
        setOrders(response.data);
      })
      .catch(error => {
        console.error('There was an error fetching the orders!', error);
      });
  }, []);

  return (
    <div>
      <h1>My Orders</h1>
      <table className='table table-bordered tabled-striped'>
        <thead>
          <tr>
            <th>Recipe Name</th>
            <th>Price Paid</th>
            <th>Order Status</th>
          </tr>
        </thead>
        <tbody>
          {orders.map(order => (
            <tr key={order.id}>
              <td>{order.recipeName}</td>
              <td>{order.pricePaid}</td>
              <td>{order.status}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
};

export default CustomerOrders;