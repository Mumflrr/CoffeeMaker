import axios from "axios"

/** Base URL for the Inventory API - Correspond to methods in Backend's IngredientController. */
const REST_API_BASE_URL = "http://localhost:8080/api/ingredients"

/** Create Ingredients */
export const createIngredient = (ingredient) => axios.post(REST_API_BASE_URL, ingredient)

/** Update Ingredients by the Ingredient Type */
export const updateIngredient = (type, ingredient) => axios.put(REST_API_BASE_URL + '/' + type, ingredient)

/** Get All Ingredients */
export const getAllIngredients = () => axios.get(REST_API_BASE_URL)

/** Delete Ingredients by the Ingredient Type */
export const deleteIngredient = (type) => axios.delete(REST_API_BASE_URL + '/' + type)