import React, { useEffect, useState } from 'react';
import { editTaxRate, getTaxRate } from '../services/TaxRateService';
import { getAllUsers, updateRolesAPICall } from '../services/UserService';
import { deleteUsersAPICall } from '../services/AuthService';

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

  const [users, setUsers] = useState([]);

  const [userEdit, setUserEdit] = useState({
    id: 0,
    name: '',
    roles: []
  });

  const roles = [
    { id: 1, name: 'ROLE_ADMIN' },
    { id: 2, name: 'ROLE_STAFF' },
    { id: 3, name: 'ROLE_CUSTOMER' }
  ]

  const [selectedRole, setSelectedRole] = useState({
    id: 1,
    name: 'ROLE_ADMIN'
  });

  function fetchTaxRates() {
    getTaxRate().then((response) => {
      setTaxRate({...taxRate, rate: response.data});
    }).catch((error) => {
      console.error(error);
    })
  }

  function fetchUsers() {
    getAllUsers().then((response) => {
      console.log(response.data);
      setUsers(response.data);
    }).catch((error) => {
      console.error(error);
    })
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
    updateRolesAPICall(id, userEdit.roles).then((response) => {
      setUserEdit({ id: 0, name: '', roles: [] });
      fetchUsers();
    }).catch((error) => {
      console.error(error);
    })
  };

  const handleDeleteUser = (id) => {
    if (window.confirm('Are you sure you want to delete this user?')) {
      // Check if user is deleting themselves
      if (sessionStorage.getItem('authenticatedUser') === users.find((user) => user.id === id).name) {
        alert('You cannot delete yourself!');
        return;
      }

      deleteUsersAPICall(id).then((response) => {
        fetchUsers();
      }).catch((error) => {
        console.error(error);
      })
    }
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

      <h2 className='text-center my-4'>Users</h2>
      <table className="table table-bordered">
        <thead>
          <tr>
            <th>User</th>
            <th>Role</th>
            <th>Actions</th>
            <th>Delete</th>
          </tr>
        </thead>
        <tbody>
          {users?.map((user) => (
            userEdit.id === user.id ? (
              <tr key={userEdit.id}>
                <td>
                  {userEdit.name}
                </td>
                <td>
                {/* Display user roles with delete option */}
                <ul>
                  {userEdit.roles.map((role) => (
                    <li key={role.id}>
                      {role.name}
                      <button
                        className="btn btn-sm btn-danger ms-2 my-1"
                        onClick={() =>
                          setUserEdit({
                            ...userEdit,
                            roles: userEdit.roles.filter((r) => r.id !== role.id),
                          })
                        }
                      >
                        Delete
                      </button>
                    </li>
                  ))}
                </ul>

                {/* Dropdown to add new role */}
                <div className="mt-2">
                  <select
                    className="form-select"
                    value={selectedRole.name}
                    onChange={(e) => {
                      if (e.target.value === '') {
                        return
                      }

                      roles.forEach((role) => {
                        if (role.name === e.target.value && role.id !== 0) {
                          console.log(role);
                          setSelectedRole(role);
                        }
                      });
                    }}
                  >
                    {roles.map((role) => (
                      <option key={role.id} value={role.name}>
                        {role.name}
                      </option>
                    ))}
                  </select>
                  <button
                    className="btn btn-primary ms-2"
                    onClick={() => {
                      if (
                        selectedRole &&
                        (!userEdit.roles.find((r) => r.id === selectedRole.id) ||
                          selectedRole.id === 0)
                      ) {
                        setUserEdit({
                          ...userEdit,
                          roles: [
                            ...userEdit.roles,
                            { id: selectedRole.id, name: selectedRole.name },
                          ],
                        });
                      }
                    }}
                  >
                    Add Role
                  </button>
                </div>
                </td>
                <td className='d-flex justify-content-evenly'>
                  <button
                    className='btn btn-success'
                    onClick={() => handleEditUser(user.id, userEdit)}
                  >
                    Save
                  </button>
                  <button
                    className='btn btn-danger'
                    onClick={() => setUserEdit({ id: 0, name: '', roles: [] })}
                  >
                    Cancel
                  </button>
                </td>
                <td>
                  <button
                    className='btn btn-danger'
                    onClick={() => handleDeleteUser(user.id)}
                    disabled
                  >
                    Delete
                  </button>
                </td>
              </tr>
            ) : (
              <tr key={user.id}>
                <td>{user.name}</td>
                <td>
                  <ul>
                    {user.roles.map((role) => (
                      <li key={role.id}>{role.name}</li>
                    ))}
                  </ul>
                </td>
                <td>
                  <button
                    className='btn btn-primary'
                    onClick={() => setUserEdit(user)}
                  >
                    Edit
                  </button>
                </td>
                <td>
                  <button
                    className='btn btn-danger'
                    onClick={() => handleDeleteUser(user.id)}
                  >
                    Delete
                  </button>
                </td>
              </tr>
            )
          ))}
        </tbody>
      </table>
    </div>
  );
};

export default AdminDashboard;