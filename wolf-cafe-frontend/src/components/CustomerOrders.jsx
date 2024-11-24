import React, { useEffect, useState } from 'react';
import { getCustomerOrders, pickUpOrder } from '../services/OrderService';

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

  const handlePickUpOrder = orderId => {
    pickUpOrder(orderId)
      .then(() => {
        getCustomerOrders()
          .then(response => {
            setOrders(response.data);
          })
          .catch(error => {
            console.error('There was an error fetching the orders!', error);
          });
      })
      .catch(error => {
        console.error('There was an error picking up the order!', error);
      });
  }

  const getOrderStatusColor = status => {
    switch (status) {
      case 'PENDING':
        return 'bg-warning text-dark';
      case 'FULFILLED':
        return 'bg-success text-white';
      case 'PICKED_UP':
        return 'bg-secondary text-white';
      default:
        return 'bg-danger text-white';
    }
  }

  return (
    <div>
      <h1>My Orders</h1>
      <table className='table table-bordered tabled-striped'>
        <thead>
          <tr>
            <th>Order ID</th>
            <th>Items ordered</th>
            <th>Price Paid</th>
            <th>Order Status</th>
          </tr>
        </thead>
        <tbody>
          {orders.map(order => (
            <tr key={order.id}>
              <td>{order.id}</td>
              <td>{order.items.map(item => item.name).join(', ')}</td>
              <td>${order.total?.toFixed(2)}</td>
              <td className={getOrderStatusColor(order.status)}>
                {order.status === 'FULFILLED' ? (
                  <button
                    onClick={() => handlePickUpOrder(order.id)}
                    className="btn w-100 h-full text-white"
                    onMouseEnter={e => e.target.textContent = 'Pick Up'}
                    onMouseLeave={e => e.target.textContent = 'Fulfilled'}
                  >
                    Fulfilled
                  </button>
                ) : (
                  order.status === 'PICKED_UP' ? 'Picked Up' : 'Pending'
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
};

export default CustomerOrders;