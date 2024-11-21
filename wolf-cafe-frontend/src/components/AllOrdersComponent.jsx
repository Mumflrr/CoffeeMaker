import React, { useEffect, useState } from 'react';
import { getAllOrders } from '../services/OrderService';

import { Pie, Bar } from 'react-chartjs-2';
import { 
  BarElement, Chart, ArcElement, CategoryScale, 
  LinearScale, PointElement, LineElement, Title, Tooltip, Legend 
} from 'chart.js';

Chart.register(BarElement, ArcElement, CategoryScale, LinearScale, PointElement, LineElement, Title, Tooltip, Legend);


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

  // Get all the items ordered in the orders
  const recipes = orders.flatMap(order => order.items.map(item => item.name));
  const recipeCounts = recipes.reduce((acc, recipe) => {
    acc[recipe] = acc[recipe] ? acc[recipe] + 1 : 1;
    return acc;
  }, {});

  const getRandomColor = () => {
    const letters = '0123456789ABCDEF';
    let color = '#';
    for (let i = 0; i < 6; i++) {
      color += letters[Math.floor(Math.random() * 16)];
    }
    return color;
  };

  const pieData = {
    labels: Array.from(Object.keys(recipeCounts)),
    datasets: [
      {
        data: Object.values(recipeCounts),
        backgroundColor: Object.keys(recipeCounts).map(() => getRandomColor()),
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
      <div className="row justify-content-center">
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