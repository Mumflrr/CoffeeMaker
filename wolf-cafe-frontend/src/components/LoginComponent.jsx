import React, { useState } from 'react';
import { loginAPICall, saveLoggedInUser, storeToken } from '../services/AuthService';
import { useNavigate } from 'react-router-dom';

const LoginComponent = () => {
  const [usernameOrEmail, setUsernameOrEmail] = useState('');
  const [password, setPassword] = useState('');
  const [forgotPassword, setForgotPassword] = useState(false);
  const [error, setError] = useState('');

  const navigate = useNavigate();

  const handleLoginForm = async (e) => {
    e.preventDefault();
    setError('');

    const loginObj = { usernameOrEmail, password };
    console.log(loginObj);

    try {
      const response = await loginAPICall(usernameOrEmail, password);
      console.log(response.data);

      const token = 'Bearer ' + response.data.accessToken;
      const role = response.data.role;

      storeToken(token);
      saveLoggedInUser(usernameOrEmail, role);

      navigate('/makerecipes');
      window.location.reload(false);
    } catch (error) {
      console.error('ERROR1', error);
      setError('Invalid credentials or server error. Please try again.');
    }
  };

  const handleForgotPassword = (e) => {
    e.preventDefault();
    setForgotPassword(true);
  };

  return (
    <div className="container">
      {forgotPassword ? (
        <div className="text-center">
          <h2>That's tough</h2>
          <button 
            className="btn btn-secondary"
            onClick={() => setForgotPassword(false)}
          >
            Back to Login
          </button>
        </div>
      ) : (
        <>
          <div className="row">
            <div className="col-md-6 offset-md-3">
              <div className="card mt-4">
                <div className="card-header">
                  <h2 className="text-center">Login Form</h2>
                </div>
                <div className="card-body">
                  {error && (
                    <div className="alert alert-danger" role="alert">
                      {error}
                    </div>
                  )}
                  <form onSubmit={handleLoginForm}>
                    <div className="row mb-3">
                      <label className="col-md-3 control-label">Username</label>
                      <div className="col-md-9">
                        <input
                          type="text"
                          name="usernameOrEmail"
                          className="form-control"
                          placeholder="Enter username or email"
                          value={usernameOrEmail}
                          onChange={(e) => setUsernameOrEmail(e.target.value)}
                          required
                        />
                      </div>
                    </div>

                    <div className="row mb-3">
                      <label className="col-md-3 control-label">Password</label>
                      <div className="col-md-9">
                        <input
                          type="password"
                          name="password"
                          className="form-control"
                          placeholder="Enter password"
                          value={password}
                          onChange={(e) => setPassword(e.target.value)}
                          required
                        />
                      </div>
                    </div>

                    <div className="d-flex justify-content-between align-items-center mb-3">
                      <button 
                        type="submit" 
                        className="btn btn-primary"
                      >
                        Login
                      </button>
                      <button
                        type="button"
                        className="btn btn-link"
                        onClick={handleForgotPassword}
                      >
                        Forgot Password?
                      </button>
                    </div>
                  </form>
                </div>
              </div>
            </div>
          </div>
        </>
      )}
    </div>
  );
};

export default LoginComponent;