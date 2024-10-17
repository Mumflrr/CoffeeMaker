import React, { useState, useEffect } from 'react';
import { getAllIngredients, updateIngredient, deleteIngredient, createIngredient } from '../services/IngredientService';

const NewInventory = () => {
  // Inventory of ingredients
  const [inventory, setInventory] = useState([]);

  // Get all ingredients from the database and set the inventory
  // Catch any errors and log them to the console
  function listIngredients() {
    getAllIngredients().then((response) => {
      setInventory(response.data);
    }).catch(error => {
      console.error(error);
    });
  }

  // When the component is loaded, list all the ingredients
  useEffect(() => {
    listIngredients()
  }, []);

  // Update an ingredient in the database and refresh the inventory
  function updateAnIngredient(type, ingredient) {
    // Check if the new ingredient amount is a positive integer
    if (!ingredient.amount || ingredient.amount < 0) {
      alert('Amount must be a positive integer');
      return;
    }

    // Check if the new ingredient type is not empty
    if (!ingredient.ingredientType) {
      alert('Ingredient type cannot be empty');
      return;
    }
    
    // Update the ingredient in the database and refresh the inventory
    updateIngredient(type, ingredient).then((response) => {
      listIngredients();
    }).catch(error => {
      console.error(error);
    });
  }

  // Delete an ingredient from the database and refresh the inventory
  function deleteIngredientFromDb(type) {
    deleteIngredient(type).then((response) => {
      listIngredients();
    }).catch(error => {
      console.error(error);
    });
  }

  // Create an ingredient in the database and refresh the inventory
  function createIngredientInDb(ingredient) {
    // Check if the new ingredient amount is a positive integer
    if (!ingredient.amount || ingredient.amount < 0) {
      alert('Amount must be a positive integer');
      return;
    }

    // Check if the new ingredient type is not empty
    if (!ingredient.ingredientType) {
      alert('Ingredient type cannot be empty');
      return;
    }

    // Create the ingredient in the database and refresh the inventory
    createIngredient(ingredient).then((response) => {
      listIngredients();
    }).catch(error => {
      console.error(error);
    });
  }

  // Editting ingredient state. When an ingredient is being edited, this state is set to the ingredient being edited
  // When an ingredient is not being edited, this state is set to an empty ingredient object
  const [edittingIngredient, setEdittingIngredient] = useState({
    id: 0,
    ingredientType: '',
    amount: 0
  });

  // Adding ingredient state. When an ingredient is being added, this state is set to the ingredient being added
  // When an ingredient is not being added, this state is set to null
  const [addingIngredient, setAddingIngredient] = useState(null);

  // Create a popup that asks a user if they are sure they want to delete an ingredient
  // If the user clicks yes, delete the ingredient
  // If the user clicks no, do nothing
  function confirmDeleteIngredient(type) {
    if (window.confirm('Are you sure you want to delete this ingredient?')) {
      deleteIngredientFromDb(type);
    }
  }

  return (
    <div className="container">
      <h2 className="text-center my-4">Inventory</h2>
      <table className="table table-bordered">
        <thead>
          <tr>
            <th>Ingredient</th>
            <th style={{ width: '5%'}}>Quantity</th>
            <th style={{ width: '25%'}}>Actions</th>
            <th style={{ width: '10%'}}>Delete</th>
          </tr>
        </thead>
        <tbody>
          {inventory?.map(ingredient => (
            <tr key={ingredient.id}>
              {edittingIngredient.id == ingredient.id ? (
                <>
                  <td>{ingredient.ingredientType}</td>
                  <td>
                    <input
                      style={{ width: '100%'}}
                      type="number"
                      defaultValue={ingredient.amount}
                      // When the save button is clicked, update the ingredient with the new amount
                      onChange={(e) => setEdittingIngredient({ id: ingredient.id, ingredientType: ingredient.ingredientType, amount: e.target.value })}
                    />
                  </td>
                  <td style={{
                    display: 'flex',
                    justifyContent: 'space-evenly',
                  }}>
                    <button className="btn btn-success" onClick={() => {
                      // Call the update ingredient function with the new ingredient
                      updateAnIngredient(ingredient.ingredientType, edittingIngredient);
                      // Reset the editting ingredient state
                      setEdittingIngredient({ id: 0, ingredientType: '', amount: 0 });
                    }}>Save</button>
                    <button className="btn btn-danger" onClick={() => {
                      // Reset the editting ingredient state
                      setEdittingIngredient({ id: 0, ingredientType: '', amount: 0 });
                    }}>Cancel</button>
                  </td>
                  <td>
                    <button className="btn btn-danger w-100" disabled>Delete</button>
                  </td>
                </>
              ) : (
                <>
                  <td>{ingredient.ingredientType}</td>
                  <td>{ingredient.amount}</td>
                  <td>
                    <button className="btn btn-primary w-100" onClick={() => {
                      // Set the editting ingredient state to the ingredient being edited
                      setEdittingIngredient({
                        id: ingredient.id, ingredientType: ingredient.ingredientType, amount: ingredient.amount})
                    }}>Edit</button>
                  </td>
                  <td>
                    <button className="btn btn-danger w-100" onClick={() => confirmDeleteIngredient(ingredient.ingredientType)}>Delete</button>
                  </td>
                </>
              )}
            </tr>
          ))}
          {addingIngredient ? (
            <tr>
              <td>
                <input
                  type="text"
                  placeholder="Ingredient Type"
                  value={addingIngredient.ingredientType}
                  onChange={(e) => setAddingIngredient({ ...addingIngredient, ingredientType: e.target.value })}
                />
              </td>
              <td>
                <input
                  style={{ width: '100%'}}
                  type="number"
                  placeholder="Amount"
                  value={addingIngredient.amount}
                  onChange={(e) => setAddingIngredient({ ...addingIngredient, amount: e.target.value })}
                />
              </td>
              <td colSpan="2">
                <div style={{
                  display: 'flex',
                  justifyContent: 'space-evenly',
                }}>
                  <button className="btn btn-success" onClick={() => {
                    createIngredientInDb(addingIngredient);
                    setAddingIngredient(null);
                  }}>Add</button>
                  <button className="btn btn-danger" onClick={() => setAddingIngredient(null)}>Cancel</button>
                </div>
              </td>
            </tr>
          ) : null}
        </tbody>
      </table>
      <div className="text-center align-left">
        <button className="btn btn-success" onClick={() => setAddingIngredient({ id: 0, ingredientType: '', amount: 0 })}>Add Ingredient</button>
      </div>
    </div>
  );
};

export default NewInventory;