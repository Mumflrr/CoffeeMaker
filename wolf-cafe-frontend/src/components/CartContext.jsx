import React, { createContext, useContext, useState } from 'react';

const CartContext = createContext();

export const CartProvider = ({ children }) => {
  const [cart, setCart] = useState([]);
  const [cartAmounts, setCartAmounts] = useState([]);
  const [isCartOpen, setIsCartOpen] = useState(false);

  const addToCart = (recipe) => {
      const index = cart.indexOf(recipe);

      if (index !== -1) {
          // Create a copy of cartAmounts and increment the amount at the correct index
          const newCartAmounts = [...cartAmounts];
          newCartAmounts[index]++;
          setCartAmounts(newCartAmounts);
      } else {
          // Add recipe to cart and add initial amount to cartAmounts
          setCart(prevCart => [...prevCart, recipe]);
          setCartAmounts(prevCartAmounts => [...prevCartAmounts, 1]);
      }
  };

  const removeFromCart = (recipe) => {
      const index = cart.indexOf(recipe);

      if (index !== -1) {
          // Create a copy of cartAmounts and decrement the amount at the correct index
          const newCartAmounts = [...cartAmounts];
          newCartAmounts[index]--;

          if (newCartAmounts[index] === 0) {
              // If quantity is zero, remove from cart and cartAmounts
              setCart(prevCart => prevCart.filter(item => item.id !== recipe.id));
              setCartAmounts(prevCartAmounts => 
                  prevCartAmounts.filter((_, i) => i !== index)
              );
          } else {
              // Update cartAmounts if quantity is greater than zero
              setCartAmounts(newCartAmounts);
          }
      }
  };


  const clearCart = () => {
    setCart([]);
	setCartAmounts([]);
  };

  const getTotalAmount = () => {
	var amount = 0;
	
	for (var i = 0; i < cart.length; i++) {
		amount += cart[i].price * cartAmounts[i];
	}
	
    return amount;
  };

  return (
    <CartContext.Provider value={{
      cart,
	  cartAmounts,
      isCartOpen,
      setIsCartOpen,
      addToCart,
      removeFromCart,
      clearCart,
      getTotalAmount
    }}>
      {children}
    </CartContext.Provider>
  );
};

export const useCart = () => useContext(CartContext);
