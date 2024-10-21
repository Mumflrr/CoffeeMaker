import React, { useState, useEffect } from 'react';
import { listRecipes, createRecipe, updateRecipe, deleteRecipe } from '../services/RecipesService';
import { getAllIngredients } from '../services/IngredientService';

const RecipeForm = ({ recipe, ingredients, onSave, onCancel }) => {
  const [formData, setFormData] = useState(recipe);

  const handleChange = (field, value) => {
    setFormData(prev => ({ ...prev, [field]: value }));
  };

  const handleIngredientChange = (name, amount) => {
    setFormData(prev => ({
      ...prev,
      ingredients: { ...prev.ingredients, [name]: parseInt(amount) || 0 }
    }));
  };

  const handleRemoveIngredient = (name) => {
    setFormData(prev => {
      const newIngredients = { ...prev.ingredients };
      delete newIngredients[name];
      return { ...prev, ingredients: newIngredients };
    });
  };

  return (
    <>
      <td>{recipe.id ? formData.name : <input type="text" className="form-control" value={formData.name} onChange={e => handleChange('name', e.target.value)} />}</td>
      <td><input type="number" className="form-control" value={formData.price} onChange={e => handleChange('price', parseFloat(e.target.value))} /></td>
      <td>
        {Object.entries(formData.ingredients).map(([name, amount]) => (
          <div key={name} className="d-flex align-items-center mb-2">
            <span className="me-2" style={{ minWidth: '100px' }}>{name}:</span>
            <input type="number" className="form-control me-2" value={amount} onChange={e => handleIngredientChange(name, e.target.value)} />
            <button className="btn btn-danger btn-sm" onClick={() => handleRemoveIngredient(name)}>Remove</button>
          </div>
        ))}
        <select className="form-control mt-2" onChange={e => {
          if (e.target.value) {
            handleIngredientChange(e.target.value, 1);
            e.target.value = '';
          }
        }}>
          <option value="">Add ingredient...</option>
          {ingredients
            .filter(ing => !formData.ingredients[ing.ingredientType])
            .map(ing => <option key={ing.id} value={ing.ingredientType}>{ing.ingredientType}</option>)}
        </select>
      </td>
      <td>
        <button className="btn btn-success me-2" onClick={() => onSave(formData)}>{recipe.id ? 'Save' : 'Add'}</button>
        <button className="btn btn-secondary" onClick={onCancel}>Cancel</button>
      </td>
    </>
  );
};

const RecipeManager = () => {
  const [recipes, setRecipes] = useState([]);
  const [ingredients, setIngredients] = useState([]);
  const [editingId, setEditingId] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    fetchData();
  }, []);

  const fetchData = async () => {
    try {
      const [recipesResponse, ingredientsResponse] = await Promise.all([listRecipes(), getAllIngredients()]);
      setRecipes(recipesResponse.data);
      setIngredients(ingredientsResponse.data);
      setLoading(false);
    } catch (err) {
      setError('Failed to fetch data');
      console.error('Error fetching data:', err);
      setLoading(false);
    }
  };

  const handleSaveRecipe = async (recipeData) => {
    if (!recipeData.name || !recipeData.price || recipeData.price < 0 || Object.values(recipeData.ingredients).some(amount => amount <= 0)) {
      alert('Please fill all fields correctly');
      return;
    }

    try {
      
      const formattedRecipe = {
        name: recipeData.name,
        price: parseFloat(recipeData.price),
        ingredients: Object.fromEntries(Object.entries(recipeData.ingredients).filter(([_, value]) => value > 0))
      };

      console.log('Sending recipe data:', formattedRecipe);
      console.log('Recipe ID:', recipeData.id);

      let response;
      if (recipeData.id) {
        response = await updateRecipe(recipeData.id, formattedRecipe);
      } else {
        response = await createRecipe(formattedRecipe);
      }

      console.log('API Response:', response);

      await fetchData();
      setEditingId(null);
    } catch (err) {
      console.error('Detailed error:', err.response ? err.response.data : err.message);
      setError(`Failed to ${recipeData.id ? 'update' : 'create'} recipe: ${err.message}`);
    }
  };

  const handleDeleteRecipe = async (id) => {
    if (window.confirm('Are you sure you want to delete this recipe?')) {
      try {
        await deleteRecipe(id);
        await fetchData();
      } catch (err) {
        setError('Failed to delete recipe');
        console.error('Error deleting recipe:', err);
      }
    }
  };

  if (loading) return <div>Loading...</div>;
  if (error) return <div>Error: {error}</div>;

  return (
    <div className="container">
      <h2 className="text-center my-4">Recipes</h2>
      <table className="table table-bordered">
        <thead>
          <tr>
            <th>Recipe</th>
            <th>Price</th>
            <th>Ingredients</th>
            <th style={{ width: '200px' }}>Actions</th>
          </tr>
        </thead>
        <tbody>
          {recipes.map(recipe => (
            <tr key={recipe.id}>
              {editingId === recipe.id ? (
                <RecipeForm recipe={recipe} ingredients={ingredients} onSave={handleSaveRecipe} onCancel={() => setEditingId(null)} />
              ) : (
                <>
                  <td>{recipe.name}</td>
                  <td>${recipe.price}</td>
                  <td>
                    {Object.entries(recipe.ingredients).map(([name, amount]) => (
                      <div key={name}>{name}: {amount}</div>
                    ))}
                  </td>
                  <td>
                    <button className="btn btn-primary me-2" onClick={() => setEditingId(recipe.id)} disabled={editingId !== null}>Edit</button>
                    <button className="btn btn-danger" onClick={() => handleDeleteRecipe(recipe.id)} disabled={editingId !== null}>Delete</button>
                  </td>
                </>
              )}
            </tr>
          ))}
          {editingId === 'new' && (
            <tr>
              <RecipeForm recipe={{id: null, name: '', price: '', ingredients: {}}} ingredients={ingredients} onSave={handleSaveRecipe} onCancel={() => setEditingId(null)} />
            </tr>
          )}
        </tbody>
      </table>
      <div className="text-center">
        <button className="btn btn-success" onClick={() => setEditingId('new')} disabled={editingId !== null}>Add Recipe</button>
      </div>
    </div>
  );
};

export default RecipeManager;