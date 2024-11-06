import './App.css'
import React, {useState} from 'react'
import {BrowserRouter, Routes, Route, Navigate} from 'react-router-dom'
import HeaderComponent from './components/HeaderComponent'
import FooterComponent from './components/FooterComponent'
import ListItemsComponent from './components/ListItemsComponent'
import ItemComponent from './components/ItemComponent'
import RegisterComponent from './components/RegisterComponent'
import LoginComponent from './components/LoginComponent'
import NewInventory from './components/LoginComponent'
import NewRecipe from './components/NewRecipeComponent'
import ListRecipesComponent from './components/ListRecipesComponent'
import { isUserLoggedIn } from './services/AuthService'
import AdminDashboard from './components/AdminDashboard'


function App() {

  function AuthenticatedRoute({children}) {
    const isAuth = isUserLoggedIn()
		if (isAuth) {
			return children
		}
		return <Navigate to='/' />
  }
	
	const [isAuth, setIsAuth] = useState(isUserLoggedIn())

  return (
		<BrowserRouter>
			<HeaderComponent />
			<Routes>
			<Route path='/' element={isAuth ? <Navigate to='/items' /> : <LoginComponent />}></Route>
			{/* <Route path='/' element={<LoginComponent />}></Route> */}
			<Route path='/register' element={<RegisterComponent />}></Route>
			<Route path='/login' element={<LoginComponent />}></Route>
			<Route path='/items' element={<AuthenticatedRoute><ListItemsComponent /></AuthenticatedRoute>}></Route>
			<Route path='/add-item' element={<AuthenticatedRoute><ItemComponent /></AuthenticatedRoute>}></Route>
			<Route path='/update-item/:id' element={<AuthenticatedRoute><ItemComponent /></AuthenticatedRoute>}></Route>
			<Route path='/makerecipes' element = { <AuthenticatedRoute><ListRecipesComponent /></AuthenticatedRoute> }></Route>
			<Route path='/recipes' element = { <AuthenticatedRoute><NewRecipe /></AuthenticatedRoute> }></Route>
			<Route path='/inventory' element = { <AuthenticatedRoute><NewInventory /></AuthenticatedRoute> }></Route>
			<Route path='/dashboard' element = { <AuthenticatedRoute><AdminDashboard /></AuthenticatedRoute> }></Route>
			</Routes>
			<FooterComponent />
		</BrowserRouter>
  )
}

export default App
