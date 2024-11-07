import axios from "axios";
import { getToken } from "./AuthService";

const BASE_REST_API_URL = "http://localhost:8080/api/tax";

axios.interceptors.request.use(function (config) {
  config.headers["Authorization"] = getToken();
  return config;
}, function (error) {
  return Promise.reject(error);
});

export const editTaxRate = (taxRate) => axios.post(BASE_REST_API_URL + "/set", taxRate);

export const getTaxRate = () => axios.get(BASE_REST_API_URL + "/current");