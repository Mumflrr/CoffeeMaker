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
import { isUserLoggedIn, isAdminUser, isCustomerUser, isStaffUser } from './services/AuthService'
import { CartProvider } from './components/CartContext'
import AdminDashboard from './components/AdminDashboard'
import CustomerOrders from './components/CustomerOrders'
import AllOrdersComponent from './components/AllOrdersComponent'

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

	const [isCustomer, setIsCustomer] = useState(isCustomerUser())

	const [isStaff, setIsStaff] = useState(isStaffUser())

  return (
    <CartProvider>
		<BrowserRouter>
			<HeaderComponent />
			<Routes>
				<Route path='/' element={isAuth ? (
					isAdmin ? <Navigate to='/dashboard' /> :
					isCustomer ? <Navigate to='/makerecipes' /> :
					isStaff ? <Navigate to='/order-fulfillment' /> : <Navigate to='/login' />
				) : <LoginComponent />}></Route>
				<Route path='/register' element={<RegisterComponent />}></Route>
				<Route path='/login' element={<LoginComponent />}></Route>
				<Route path='/makerecipes' element = { isCustomer ? <AuthenticatedRoute><ListRecipesComponent /></AuthenticatedRoute> : <Navigate to='/' /> }></Route>
				<Route path='/recipes' element = { isStaff ? <AuthenticatedRoute><NewRecipe /></AuthenticatedRoute> : <Navigate to='/' />}></Route>
				<Route path='/inventory' element = { isStaff ? <AuthenticatedRoute><NewInventory /></AuthenticatedRoute> : <Navigate to='/' />}></Route>
				<Route path='/dashboard' element = { isAdmin ? <AuthenticatedRoute><AdminDashboard /></AuthenticatedRoute> : <Navigate to='/' /> }></Route>
				<Route path='/order-fulfillment' element = { isStaff ? <AuthenticatedRoute><OrderFulfillmentComponent /></AuthenticatedRoute> : <Navigate to='/' />}></Route>
				<Route path='/orders' element = { isCustomer ? <AuthenticatedRoute><CustomerOrders /></AuthenticatedRoute> : <Navigate to='/' />}></Route>
				<Route path='/order-history' element = { isStaff ? <AuthenticatedRoute><AllOrdersComponent /></AuthenticatedRoute> : <Navigate to='/' />}></Route>
			</Routes>
			<FooterComponent />
		</BrowserRouter>
    </CartProvider>
  )
}

export default App