import React, { useEffect, useState } from 'react';
import { getAllOrders } from '../services/OrderService';

import { Pie, Bar, Line } from 'react-chartjs-2';
import { BarElement, Chart, ArcElement, CategoryScale, LinearScale, PointElement, LineElement } from 'chart.js';

Chart.register(BarElement, ArcElement, CategoryScale, LinearScale, PointElement, LineElement);


const AllOrdersComponent = () => {
  const [orders, setOrders] = useState([]);

  useEffect(() => {
    getAllOrders()
      .then(response => {
        setOrders(response.data);
      })
      .catch(error => {
        console.error('There was an error fetching the orders!', error);
      });
  }, []);

  const getOrderStatusColor = status => {
    switch (status) {
      case 'PENDING':
        return 'bg-warning text-dark';
      case 'FULFILLED':
        return 'bg-success text-white';
      default:
        return 'bg-secondary text-white';
    }
  }

  // Display a pie chart of all the recipes ordered
  // Display a bar chart of all orders by the price paid
  // Display a line chart of all orders by the order status

  // Get all the items ordered in the orders
  const recipes = orders.flatMap(order => order.items.map(item => item.name));
  const recipeCounts = recipes.reduce((acc, recipe) => {
    acc[recipe] = acc[recipe] ? acc[recipe] + 1 : 1;
    return acc;
  }, {});

  const pieData = {
    labels: Object.keys(recipeCounts),
    datasets: [
      {
        label: 'Orders by Recipe',
        data: Object.values(recipeCounts),
        backgroundColor: [
          'rgba(255, 99, 132, 0.2)',
          'rgba(54, 162, 235, 0.2)',
          'rgba(255, 206, 86, 0.2)',
          'rgba(75, 192, 192, 0.2)',
          'rgba(153, 102, 255, 0.2)',
          'rgba(255, 159, 64, 0.2)',
        ],
        borderColor: [
          'rgba(255, 99, 132, 1)',
          'rgba(54, 162, 235, 1)',
          'rgba(255, 206, 86, 1)',
          'rgba(75, 192, 192, 1)',
          'rgba(153, 102, 255, 1)',
          'rgba(255, 159, 64, 1)',
        ],
        borderWidth: 1,
      },
    ],
  };

  const barData = {
    labels: orders.map(order => order.id),
    datasets: [
      {
        label: 'Orders by Price Paid',
        data: orders.map(order => order.total),
        backgroundColor: 'rgba(54, 162, 235, 0.2)',
        borderColor: 'rgba(54, 162, 235, 1)',
        borderWidth: 1,
      },
    ],
  };
  
  return (
    <div className="container text-center">
      <h2 className="my-4">Order Data Visualizations</h2>
      <div className="row">
        <div className="col-md-6 d-flex flex-column align-items-center">
          <h4>Orders by Price Paid</h4>
          <div className="flex-grow-1 w-75">
            <Bar data={barData} />
          </div>
        </div>
        <div className="col-md-6 d-flex flex-column align-items-center">
          <h4>Orders by Recipe</h4>
          <div className="flex-grow-1 w-50">
            <Pie data={pieData} />
          </div>
        </div>
      </div>

      <h2 className="my-4">All Orders</h2>
      <div className="table-responsive">
        <table className="table table-bordered table-striped">
          <thead className="thead-dark">
            <tr>
              <th>Order ID</th>
              <th>Items Ordered</th>
              <th>Price Paid</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            {orders.map(order => (
              <tr key={order.id}>
                <td>{order.id}</td>
                <td>{order.items.map(item => item.name).join(', ')}</td>
                <td>${order.total.toFixed(2)}</td>
                <td className={getOrderStatusColor(order.status)}>{order.status}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
};

export default AllOrdersComponent;