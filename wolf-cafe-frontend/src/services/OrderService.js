import axios from "axios";
import { getLoggedInUser } from "./AuthService";

const REST_API_BASE_URL = 'http://localhost:8080/api/orders'

export const getAllOrders = () => axios.get(REST_API_BASE_URL)

export const getCustomerOrders = () => {
    const username = getLoggedInUser()
    return axios.get(REST_API_BASE_URL + `/customer/username/${username}`)
}

export const createOrder = (customerId, recipeIds) => {
  return axios.post(REST_API_BASE_URL + `/${customerId}`, recipeIds);
 }
 
 export const fulfillOrder = (orderId) => {
     return axios.put(`${REST_API_BASE_URL}/${orderId}/fulfill`);
 };

 export const pickUpOrder = (orderId) => {
    return axios.put(`${REST_API_BASE_URL}/${orderId}/pickup`);
}
