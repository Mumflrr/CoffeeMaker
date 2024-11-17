import './App.css'
import React, {useState} from 'react'
import {BrowserRouter, Routes, Route, Navigate} from 'react-router-dom'
import HeaderComponent from './components/HeaderComponent'
import FooterComponent from './components/FooterComponent'
import RegisterComponent from './components/RegisterComponent'
import LoginComponent from './components/LoginComponent'
import NewInventory from './components/NewInventoryComponent'
import NewRecipe from './components/NewRecipeComponent'
import ListRecipesComponent from './components/ListRecipesComponent'
import OrderFulfillmentComponent from './components/OrderFulfillmentComponent'
import { isUserLoggedIn } from './services/AuthService'
import { isAdminUser, isUserLoggedIn } from './services/AuthService'
import { isUserLoggedIn, isAdminUser } from './services/AuthService'
import { CartProvider } from './components/CartContext'
import AdminDashboard from './components/AdminDashboard'
import CustomerOrders from './components/CustomerOrders'

function App() {

  function AuthenticatedRoute({children}) {
    const isAuth = isUserLoggedIn()

    if (isAuth) {
      return children
    }
    return <Navigate to='/' />
  }
	
	const [isAuth, setIsAuth] = useState(isUserLoggedIn())

	const [isAdmin, setIsAdmin] = useState(isAdminUser())

  return (
    <CartProvider>
		<BrowserRouter>
			<HeaderComponent />
			<Routes>
				<Route path='/' element={isAuth ? <Navigate to='/makerecipes' /> : <LoginComponent />}></Route>
				<Route path='/register' element={<RegisterComponent />}></Route>
				<Route path='/login' element={<LoginComponent />}></Route>
				<Route path='/makerecipes' element = { <AuthenticatedRoute><ListRecipesComponent /></AuthenticatedRoute> }></Route>
				<Route path='/recipes' element = { <AuthenticatedRoute><NewRecipe /></AuthenticatedRoute> }></Route>
				<Route path='/inventory' element = { <AuthenticatedRoute><NewInventory /></AuthenticatedRoute> }></Route>
				<Route path='/order-fulfillment' element = { <AuthenticatedRoute><OrderFulfillmentComponent /></AuthenticatedRoute> }></Route>
				<Route path='/dashboard' element = { isAdmin ? <AuthenticatedRoute><AdminDashboard /></AuthenticatedRoute> : <Navigate to='/' /> }></Route>
				<Route path='/orders' element = { <AuthenticatedRoute><CustomerOrders /></AuthenticatedRoute> }></Route>
			</Routes>
			<FooterComponent />
		</BrowserRouter>
    </CartProvider>
  )
}

export default App