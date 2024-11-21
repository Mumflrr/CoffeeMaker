import axios from "axios"

const REST_API_BASE_URL = 'http://localhost:8080/api/users'

export const getAllUsers = () => axios.get(REST_API_BASE_URL)


export const updateRolesAPICall = (id, roles) => axios.put(REST_API_BASE_URL + `/${id}/roles`, roles)

export const getUserId = (name) => axios.get(REST_API_BASE_URL + `/username/${name}`)