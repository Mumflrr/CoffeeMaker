// CLAUDE AI HELPED WITH STYLING (eg. what to put in classname for styles)

import React, { useState } from 'react';
import { NavLink } from 'react-router-dom';
import { useNavigate } from 'react-router-dom';
import { isUserLoggedIn, logout, getLoggedInRole } from '../services/AuthService';
import { useCart } from './CartContext';
import { makeRecipe } from '../services/MakeRecipeService';

const HeaderComponent = () => {
  const isAuth = isUserLoggedIn();
  const navigator = useNavigate();
  const role = getLoggedInRole();
  const { cart, cartAmounts, isCartOpen, setIsCartOpen, removeFromCart, clearCart, getTotalAmount } = useCart();
  const [paymentAmount, setPaymentAmount] = useState(0);
  const [message, setMessage] = useState('');
  const [isProcessing, setIsProcessing] = useState(false);
  const [reloadComponent, setReloadComponent] = useState(false);

  function handleLogout() {
    logout();
    navigator('/login');
  }
  
  function removeItem(recipe) {
	setReloadComponent(false);
	removeFromCart(recipe);
	setReloadComponent(true);
  }
  
  const handlePayment = async () => {
    setIsProcessing(true);
    try {
      const response = await makeRecipe(
        cart.map(item => item.name), 
        paymentAmount
      );
      setMessage(`Payment successful! Your change is $${response.data.toFixed(2)}`);
      clearCart();
      setTimeout(() => setIsCartOpen(false), 2000);
    } catch (error) {
      setMessage(`Error: ${error.response?.data || 'Something went wrong'}`);
    } finally {
      setIsProcessing(false);
    }
  };

  const renderCartModal = () => {
    if (!isCartOpen) return null;

    const totalAmount = getTotalAmount();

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
                  <p className="fw-bold">Total: ${totalAmount.toFixed(2)}</p>
                  <div className="input-group mb-3">
                    <span className="input-group-text">Payment amount: $</span>
                    <input
                      type="number"
                      value={paymentAmount}
                      onChange={(e) => setPaymentAmount(parseFloat(e.target.value))}
                      className="form-control"
                      step="0.01"
                      min={totalAmount}
                    />
                  </div>
                  <button
                    onClick={handlePayment}
                    disabled={isProcessing || paymentAmount < totalAmount}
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
              <NavLink to='/' className='nav-link'>FullFill Orders</NavLink>
            </li>
            <li className='nav-item'>
              <NavLink to='/recipes' className='nav-link'>Recipe Management</NavLink>
            </li>
            <li className='nav-item'>
              <NavLink to='/inventory' className='nav-link'>Inventory Management</NavLink>
            </li>
			<li className='nav-item'>
			  <NavLink to='/' className='nav-link'>Order History</NavLink>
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