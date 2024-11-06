/**
 *
 */
package edu.ncsu.csc326.wolfcafe.service;

import java.util.Collection;
import java.util.List;

import edu.ncsu.csc326.wolfcafe.dto.UserDto;
import edu.ncsu.csc326.wolfcafe.entity.Role;
import edu.ncsu.csc326.wolfcafe.entity.User;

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

    UserDto getUserById ( Long id );

    UserDto getUserByUsername ( String username );

    UserDto updateUser ( Long id, UserDto userDto );

    void deleteUser ( Long id );

    UserDto updateUserRoles ( Long id, Collection<Role> Roles );
}
