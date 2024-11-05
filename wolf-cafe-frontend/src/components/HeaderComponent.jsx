import React from 'react'
import { NavLink } from 'react-router-dom'
import { useNavigate } from 'react-router-dom'
import { isUserLoggedIn, logout, getLoggedInRole } from '../services/AuthService'

const HeaderComponent = () => {
  const isAuth = isUserLoggedIn()
  const navigator = useNavigate()
  const role = getLoggedInRole()

  function handleLogout() {
    logout()
    navigator('/login')
  }

  const renderRoleBasedNav = () => {
    switch(role) {
      case 'ROLE_ADMIN':
        return (
          <ul className='navbar-nav'>
            <li className='nav-item'>
              <NavLink to='/makerecipes' className='nav-link'>Order Items</NavLink>
            </li>
            <li className='nav-item'>
              <NavLink to='/order-fulfillment' className='nav-link'>Admin Dashboard</NavLink>
            </li>
          </ul>
        )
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
              <NavLink to='/makerecipes' className='nav-link'>Recipe Management</NavLink>
            </li>
			<li className='nav-item'>
			  <NavLink to='/inventory' className='nav-link'>Inventory Management</NavLink>
			</li>
          </ul>
        )
      case 'ROLE_CUSTOMER':
        return (
          <ul className='navbar-nav'>
            <li className='nav-item'>
              <NavLink to='/makerecipes' className='nav-link'>Order Items</NavLink>
            </li>
            <li className='nav-item'>
              <NavLink to='/' className='nav-link'>My Orders</NavLink>
            </li>
          </ul>
        )
      default:
        return null
    }
  }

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
            {isAuth && renderRoleBasedNav()}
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
              <li className='nav-item'>
                <NavLink to='/login' className='nav-link' onClick={handleLogout}>Logout</NavLink>
              </li>
            )}
          </ul>
        </nav>
      </header>
    </div>
  )
}

export default HeaderComponent