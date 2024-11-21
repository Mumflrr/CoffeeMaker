import React, { useState, useEffect } from 'react';
import { NavLink } from 'react-router-dom';
import { useNavigate } from 'react-router-dom';
import { isUserLoggedIn, logout, getLoggedInRole, getLoggedInUser } from '../services/AuthService';
import { useCart } from './CartContext';
import { makeRecipe } from '../services/MakeRecipeService';
import { getTaxRate } from '../services/TaxRateService';
import { createOrder } from '../services/OrderService';
import { getUserId } from '../services/UserService';

const HeaderComponent = () => {
  const isAuth = isUserLoggedIn();
  const navigator = useNavigate();
  const role = getLoggedInRole();
  const { cart, cartAmounts, isCartOpen, setIsCartOpen, removeFromCart, clearCart, getTotalAmount } = useCart();
  const [paymentAmount, setPaymentAmount] = useState(0);
  const [message, setMessage] = useState('');
  const [isProcessing, setIsProcessing] = useState(false);
  const [reloadComponent, setReloadComponent] = useState(false);
  const [tipPercentage, setTipPercentage] = useState(15);
  const [customTip, setCustomTip] = useState('');
  const [taxRate, setTaxRate] = useState({
    id: 1,
    rate: 0.0,
    active: true
  });
  
  useEffect(() => {
    fetchTaxRates();
  }, []);

  function handleLogout() {
    logout();
    navigator('/login');
  }
  
  function removeItem(recipe) {
    setReloadComponent(false);
    removeFromCart(recipe);
    setReloadComponent(true);
  }
  
  function fetchTaxRates() {
    getTaxRate().then((response) => {
      setTaxRate({...taxRate, rate: response.data});
    }).catch((error) => {
      console.error(error);
    })
  }

  const handleTipChange = (percentage) => {
    setTipPercentage(percentage);
    setCustomTip('');
  };

  const handleCustomTipChange = (value) => {
    if (!isNaN(value)) {
      setCustomTip(value);
      setTipPercentage(0);
    }
  };

  const calculateTipAmount = (subtotal) => {
    if (customTip) {
      return parseFloat(customTip) || 0;
    }
    return (subtotal * ((tipPercentage - .001) / 100));
  };
  
  const handlePayment = async () => {
    setIsProcessing(true);
    try {
      // Check to make sure the payment amount is a number, greater than or equal to the total amount, and not NaN
      if (isNaN(paymentAmount) || paymentAmount < getTotalAmount()) {
        throw new Error('Invalid payment amount');
      }

      const paymentResponse = paymentAmount - getTotalAmount();

      // If payment is successful, create the order
      if (paymentResponse >= 0) {
        // Extract recipe IDs from cart items
        const recipeIds = cart.flatMap((recipe, index) => 
          // Repeat the recipe ID based on the quantity in cartAmounts
          Array(cartAmounts[index]).fill(recipe.id)
        );

        // Create the order - the backend will identify the user from the auth token
        const name = getLoggedInUser();
        
        const id = await getUserId(name).then((response) => {
          return response.data.id
        }).catch((error) => {
          setMessage(error.response?.data || 'Error getting user ID');
          return
        })

        if (!id) {
          return;
        }
      
        const orderSuccess = await createOrder(id, recipeIds).then(() => {
          console.log("Order Successful");
          setMessage("Order Successful");
          return true;
        }).catch((error) => {
          console.log(error);
          setMessage(error.response?.data || 'Error creating order');
          return false;
        });

        if (!orderSuccess) {
          return;
        }

        // create a new list of recipes with the same number of instances as the quantity in the cart
        // For example, say in the cart we have recipe 1 and in cartAmounts, we have a quantity of 3,
        // then the result array will look like [1, 1, 1]
        const recipes = cart.flatMap((recipe, index) =>
          Array(cartAmounts[index]).fill(recipe)
        );
        
        // Make all the recipes in the cart
        for (const recipe of recipes) {
          await makeRecipe(recipe.name, recipe.price).then(() => {
            console.log(`Made ${recipe.name}`);
          }).catch((error) => {
            console.log(error);
            setMessage(error.response?.data || `Error making ${recipe.name}`);
          });
        }
		
        setMessage(`Payment successful! Your change is $${paymentResponse.toFixed(2)}`);
        clearCart();
        setTimeout(() => setIsCartOpen(false), 5000);
      }
    } catch (error) {
		  console.log(error)
      setMessage(`Error: ${error.response?.data}`);
    } finally {
      setIsProcessing(false);
    }
  };
  
  const handleAmountChange = (amount) => {
    if (!isNaN(amount)) {
      setPaymentAmount(parseFloat(amount));
    }
  };
  
  // ... rest of the component remains exactly the same ...
  const renderCartModal = () => {
    if (!isCartOpen) return null;

    const subtotal = getTotalAmount();
    const taxAmount = subtotal * (taxRate.rate/100);
    const tipAmount = calculateTipAmount(subtotal);
    const totalAmount = subtotal + taxAmount + tipAmount;
    
    return (
      <div className="modal d-block" tabIndex="-1" style={{backgroundColor: 'rgba(0,0,0,0.5)'}}>
        <div className="modal-dialog modal-dialog-centered">
          <div className="modal-content">
            <div className="modal-header">
              <h5 className="modal-title">Your Cart</h5>
              <button type="button" className="btn-close" onClick={() => setIsCartOpen(false)}></button>
            </div>
            <div className="modal-body">
              {cart.length === 0 ? (
                <p>Your cart is empty</p>
              ) : (
                <>
                  {cart.map((recipe, index) => (
                    <div key={index} className="d-flex justify-content-between align-items-center mb-2">
                      <span>({cartAmounts[index]}) {recipe.name} - ${(recipe.price * cartAmounts[index]).toFixed(2)}</span>
                      <button 
                        className="btn btn-sm btn-danger"
                        onClick={() => removeItem(recipe)}>
                        Remove
                      </button>
                    </div>
                  ))}
                  <hr />
                  <p className="fw-bold">Subtotal: ${subtotal.toFixed(2)}</p>
                  <p className="fw-bold">Tax: ${taxAmount.toFixed(2)}</p>
                  
                  {/* Tip Section */}
                  <div className="mb-3">
                    <p className="fw-bold mb-2">Tip:</p>
                    <div className="btn-group w-100 mb-2">
                      {[10, 15, 20].map((percent) => (
                        <button
                          key={percent}
                          className={`btn ${tipPercentage === percent ? 'btn-primary' : 'btn-outline-primary'}`}
                          onClick={() => handleTipChange(percent)}
                        >
                          {percent}%
                        </button>
                      ))}
                    </div>
                    <div className="input-group">
                      <span className="input-group-text">Custom: $</span>
                      <input
                        type="number"
                        value={customTip}
                        onChange={(e) => handleCustomTipChange(e.target.value)}
                        className="form-control"
                        placeholder="Enter custom tip"
                        min="0"
                        step="0.01"
                      />
                    </div>
                    <p className="mt-2">Tip amount: ${tipAmount.toFixed(2)}</p>
                  </div>
                  
                  <p className="fw-bold">Total with Tax & Tip: ${totalAmount.toFixed(2)}</p>
                  <div className="input-group mb-3">
                    <span className="input-group-text">Payment amount: $</span>
                    <input
                      type="number"
                      value={paymentAmount}
                      onChange={(e) => handleAmountChange(e.target.value)}
                      className="form-control"
                      step="0.01"
                      min={totalAmount}
                    />
                  </div>
                  <button
                    onClick={handlePayment}
                    disabled={isProcessing || paymentAmount < totalAmount || isNaN(paymentAmount)}
                    className="btn btn-primary w-100"
                  >
                    {isProcessing ? 'Processing...' : 'Pay'}
                  </button>
                  {message && (
                    <div className={`alert mt-3 ${message.includes('successful') ? 'alert-success' : 'alert-danger'}`}>
                      {message}
                    </div>
                  )}
                </>
              )}
            </div>
          </div>
        </div>
      </div>
    );
  };

  const roleBasedNav = () => {
    switch(role) {
      case 'ROLE_ADMIN':
        return (
          <ul className='navbar-nav'>
            <li className='nav-item'>
              <NavLink to='/makerecipes' className='nav-link'>Order Items</NavLink>
            </li>
            <li className='nav-item'>
              <NavLink to='/dashboard' className='nav-link'>Admin Dashboard</NavLink>
            </li>
          </ul>
        );
      case 'ROLE_STAFF':
        return (
          <ul className='navbar-nav'>
            <li className='nav-item'>
              <NavLink to='/makerecipes' className='nav-link'>Order Items</NavLink>
            </li>
            <li className='nav-item'>
              <NavLink to='/order-fulfillment' className='nav-link'>FullFill Orders</NavLink>
            </li>
            <li className='nav-item'>
              <NavLink to='/recipes' className='nav-link'>Recipe Management</NavLink>
            </li>
            <li className='nav-item'>
              <NavLink to='/inventory' className='nav-link'>Inventory Management</NavLink>
            </li>
            <li className='nav-item'>
              <NavLink to='/order-history' className='nav-link'>Order History</NavLink>
            </li>
          </ul>
        );
      case 'ROLE_CUSTOMER':
        return (
          <ul className='navbar-nav'>
            <li className='nav-item'>
              <NavLink to='/makerecipes' className='nav-link'>Order Items</NavLink>
            </li>
            <li className='nav-item'>
              <NavLink to='/orders' className='nav-link'>My Orders</NavLink>
            </li>
          </ul>
        );
      default:
        return null;
    }
  };

  return (
    <div>
      <header>
        <nav className='navbar navbar-expand-md navbar-dark bg-dark'>
          <div>
            <a href='http://localhost:3000' className='navbar-brand'>
              WolfCafe
            </a>
          </div>
          <div className='collapse navbar-collapse'>
            <p className='text-light me-3'></p>
            {isAuth && roleBasedNav()}
          </div>
          <ul className='navbar-nav'>
            {!isAuth && (
              <>
                <li className='nav-item'>
                  <NavLink to='/register' className='nav-link'>Register</NavLink>
                </li>
                <li className='nav-item'>
                  <NavLink to='/login' className='nav-link'>Login</NavLink>
                </li>
              </>
            )}
            {isAuth && (
              <>
                <li className='nav-item'>
                  <button 
                    className='nav-link btn btn-link position-relative'
                    onClick={() => setIsCartOpen(true)}
                  >
                    <p>Cart</p>
                    {cart.length > 0 && (
                      <span className="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger">
                        {cartAmounts.reduce((sum, a) => sum + a, 0)}
                      </span>
                    )}
                  </button>
                </li>
                <li className='nav-item'>
                  <NavLink to='/login' className='nav-link' onClick={handleLogout}>Logout</NavLink>
                </li>
              </>
            )}
          </ul>
        </nav>
      </header>
      {renderCartModal()}
    </div>
  );
};

export default HeaderComponent;