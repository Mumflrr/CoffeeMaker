import axios from 'axios';
import { getToken } from './AuthService';

const BASE_REST_API_URL = 'http://localhost:8080/api/orders';

// Configure axios interceptor to add authorization token to all requests
axios.interceptors.request.use(
    function (config) {
        config.headers['Authorization'] = getToken();
        return config;
    },
    function (error) {
        return Promise.reject(error);
    }
);

export const createOrder = (customerId, recipeIds) => {
  return axios.post(`${BASE_REST_API_URL}`, null, {
    params: {
      customerId: customerId,
      recipeIds: recipeIds.join(',')
    }
  });
 }


export const pickUpOrder = (orderId) => {
    return axios.put(`${BASE_REST_API_URL}/${orderId}/pickup`);
};


export const getAllOrders = () => {
    return axios.get(BASE_REST_API_URL);
};


export const getOrderById = (orderId) => {
    return axios.get(`${BASE_REST_API_URL}/${orderId}`);
};


export const fulfillOrder = (orderId) => {
    return axios.put(`${BASE_REST_API_URL}/${orderId}/fulfill`);
};