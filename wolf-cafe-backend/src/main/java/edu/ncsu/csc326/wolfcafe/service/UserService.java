/**
 *
 */
package edu.ncsu.csc326.wolfcafe.service;

import java.util.Collection;
import java.util.List;

import edu.ncsu.csc326.wolfcafe.dto.UserDto;
import edu.ncsu.csc326.wolfcafe.entity.Role;
import edu.ncsu.csc326.wolfcafe.entity.User;
import edu.ncsu.csc326.wolfcafe.exception.ResourceNotFoundException;

/**
 * User service
 */
public interface UserService {
    /**
     * Gets all users
     *
     * @return list of all users
     */
    List<User> getAllUsers ();

    /**
     * Retrieves a user by their ID.
     *
     * @param id
     *            The ID of the user to retrieve
     * @return UserDto containing user information
     * @throws ResourceNotFoundException
     *             if user is not found
     */
    UserDto getUserById ( Long id );

    /**
     * Retrieves a user by their username.
     *
     * @param username
     *            The username of the user to retrieve
     * @return UserDto containing user information
     * @throws ResourceNotFoundException
     *             if user is not found
     */
    UserDto getUserByUsername ( String username );

    /**
     * Updates an existing user's information.
     *
     * @param id
     *            The ID of the user to update
     * @param userDto
     *            The updated user information
     * @return UserDto containing updated user information
     * @throws ResourceNotFoundException
     *             if user is not found
     */
    UserDto updateUser ( Long id, UserDto userDto );

    /**
     * Updates the roles assigned to a user.
     *
     * @param id
     *            The ID of the user
     * @param roles
     *            The role to assign to the user
     * @return UserDto containing updated user information
     * @throws ResourceNotFoundException
     *             if user is not found
     */
    UserDto updateUserRoles ( Long id, Collection<Role> Roles );
}
