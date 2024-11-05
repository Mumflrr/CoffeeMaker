import React, { useEffect, useState } from 'react';
import { listRecipes } from '../services/RecipesService';
import { useCart } from './CartContext';

const ListRecipesComponent = () => {
  const [recipes, setRecipes] = useState([]);
  const { addToCart } = useCart();

  useEffect(() => {
    getAllRecipes();
  }, []);

  function getAllRecipes() {
    listRecipes()
      .then((response) => {
        setRecipes(response.data);
      })
      .catch(error => {
        console.error(error);
      });
  }

  return (
    <div className="container">
      <h2 className="text-center my-4">Welcome to Coffee Maker!</h2>
      <div className="row">
        {recipes.map(recipe => (
          <div key={recipe.id} className="col-md-4 mb-4">
            <div className="card">
              <div className="card-body">
                <h5 className="card-title">{recipe.name}</h5>
                <p className="card-text">Price: ${recipe.price.toFixed(2)}</p>
                <h6 className="card-subtitle mb-2 text-muted">Ingredients:</h6>
                <ul className="list-unstyled">
                  {Object.entries(recipe.ingredients).map(([name, amount]) => (
                    <li key={name}>{name}: {amount}</li>
                  ))}
                </ul>
                <button 
                  className="btn btn-primary w-100" 
                  onClick={() => addToCart(recipe)}
                >
                  Add to Cart
                </button>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};

export default ListRecipesComponent;