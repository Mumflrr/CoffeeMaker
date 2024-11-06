import React, { useEffect, useState } from 'react';
import { editTaxRate, getTaxRate } from '../services/TaxRateService';

const AdminDashboard = () => {
  const [taxRate, setTaxRate] = useState({
    id: 1,
    rate: 0.0,
    active: true
  });

  const [taxRateEdit, setTaxRateEdit] = useState({
    id: 1,
    rate: 0.0,
    active: true
  });

  const [isEditingTaxRate, setIsEditingTaxRate] = useState(false);

  const [users, setUsers] = useState();

  function fetchTaxRates() {
    getTaxRate().then((response) => {
      setTaxRate({...taxRate, rate: response.data});
    }).catch((error) => {
      console.error(error);
    })
  }

  function fetchUsers() {

  }

  useEffect(() => {
    fetchTaxRates();
    fetchUsers();
  }, []);

  const handleEditTaxRate = () => {
    editTaxRate(taxRateEdit).then((response) => {
      fetchTaxRates();
    }).catch((error) => {
      console.error(error);
    })
  };

  const handleEditUser = (id) => {
    // Implement edit user functionality here
    console.log(`Edit user with id: ${id}`);
  };

  const handleDeleteUser = (id) => {
    // Implement delete user functionality here
    console.log(`Delete user with id: ${id}`);
  };

  return (
    <div className='container'>
      <h1 className='text-center my-4'>Admin Dashboard</h1>
      <h2 className='text-center my-4'>Tax Rates</h2>
      <table className="table table-bordered">
        <thead>
          <tr>
            <th>Tax Rate</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr key={taxRate.id}>
            <td>
              {isEditingTaxRate ? (
                <input 
                  style={{ width: '50%', textAlign: 'center' }}
                  type="text" 
                  defaultValue={taxRate.rate}
                  onChange={(e) => setTaxRateEdit({
                    id: taxRate.id,
                    rate: e.target.value,
                    active: taxRate.active
                  })}
                />
              ) : taxRate.rate}
            </td>
            <td className='d-flex justify-content-evenly'>
              {isEditingTaxRate ? (
                <>
                  <button 
                    className="btn btn-success"
                    onClick={() => {
                      handleEditTaxRate()
                      setIsEditingTaxRate(false)
                    }}
                  >
                    Save
                  </button>
                  <button 
                    className="btn btn-danger"
                    onClick={() => setIsEditingTaxRate(false)}
                  >
                    Cancel
                  </button>
                </>
              ) : (
                <button
                  className="btn btn-primary"
                  onClick={() => setIsEditingTaxRate(true)}
                >Edit</button>
              )}
            </td>
          </tr>
        </tbody>
      </table>

      <h2>Users</h2>
      <table>
        <thead>
          <tr>
            <th>User</th>
            <th>Role</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {users?.map((user) => (
            <tr key={user.id}>
              <td>{user.name}</td>
              <td>{user.role}</td>
              <td>
                <button onClick={() => handleEditUser(user.id)}>Edit</button>
                <button onClick={() => handleDeleteUser(user.id)}>Delete</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
};

export default AdminDashboard;