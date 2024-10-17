import React, { useEffect, useState } from 'react';
import { listRecipes } from '../services/RecipesService';
import { makeRecipe } from '../services/MakeRecipeService';

const PaymentModal = ({ recipe, onClose, onSuccess }) => {
  const [paymentAmount, setPaymentAmount] = useState(recipe.price);
  const [message, setMessage] = useState('');
  const [isProcessing, setIsProcessing] = useState(false);

  const handlePayment = async () => {
    setIsProcessing(true);
    try {
      const response = await makeRecipe(recipe.name, paymentAmount);
      setMessage(`Payment successful! Your change is $${response.data.toFixed(2)}`);
      onSuccess(response.data);
    } catch (error) {
      setMessage(`Error: ${error.response?.data || 'Something went wrong'}`);
    } finally {
      setIsProcessing(false);
    }
  };

  return (
    <div className="modal-content">
      <div className="modal-header">
        <h5 className="modal-title">Order {recipe.name}</h5>
        <button type="button" className="btn-close" onClick={onClose}></button>
      </div>
      <div className="modal-body">
        <p className="mb-3">Price: ${recipe.price.toFixed(2)}</p>
        <div className="input-group mb-3">
          <span className="input-group-text">Payment amount: $</span>
          <input
            type="number"
            value={paymentAmount}
            onChange={(e) => setPaymentAmount(parseFloat(e.target.value))}
            className="form-control"
            step="0.01"
            min={recipe.price}
          />
        </div>
        <button
          onClick={handlePayment}
          disabled={isProcessing || paymentAmount < recipe.price}
          className="btn btn-primary w-100"
        >
          {isProcessing ? 'Processing...' : 'Pay'}
        </button>
        {message && (
          <div className={`alert mt-3 ${message.includes('successful') ? 'alert-success' : 'alert-danger'}`}>
            {message}
          </div>
        )}
      </div>
    </div>
  );
};

const ListRecipesComponent = () => {
  const [recipes, setRecipes] = useState([]);
  const [selectedRecipe, setSelectedRecipe] = useState(null);

  useEffect(() => {
    getAllRecipes();
  }, []);

  function getAllRecipes() {
    listRecipes().then((response) => {
      setRecipes(response.data);
    }).catch(error => {
      console.error(error);
    });
  }

  const handleOrderClick = (recipe) => {
    setSelectedRecipe(recipe);
  };

  const handlePaymentSuccess = (change) => {
    console.log(`Payment successful. Change: $${change}`);
  };

  const closeModal = () => {
    setSelectedRecipe(null);
  };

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
                <button className="btn btn-primary w-100" onClick={() => handleOrderClick(recipe)}>
                  Order Beverage
                </button>
              </div>
            </div>
          </div>
        ))}
      </div>
      {selectedRecipe && (
        <div className="modal d-block" tabIndex="-1" style={{backgroundColor: 'rgba(0,0,0,0.5)'}}>
          <div className="modal-dialog modal-dialog-centered">
            <PaymentModal
              recipe={selectedRecipe}
              onClose={closeModal}
              onSuccess={handlePaymentSuccess}
            />
          </div>
        </div>
      )}
    </div>
  );
};

export default ListRecipesComponent;