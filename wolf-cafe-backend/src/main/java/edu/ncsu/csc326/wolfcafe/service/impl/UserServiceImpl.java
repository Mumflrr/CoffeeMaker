package edu.ncsu.csc326.wolfcafe.service.impl;

import java.util.Collection;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import edu.ncsu.csc326.wolfcafe.dto.UserDto;
import edu.ncsu.csc326.wolfcafe.entity.Role;
import edu.ncsu.csc326.wolfcafe.entity.User;
import edu.ncsu.csc326.wolfcafe.exception.ResourceNotFoundException;
import edu.ncsu.csc326.wolfcafe.repository.UserRepository;
import edu.ncsu.csc326.wolfcafe.service.UserService;

/**
 * Implementation of the UserService interface.
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    /**
     * Gets all users from the system.
     *
     * @return List of all users
     */
    @Override
    public List<User> getAllUsers () {
        return userRepository.findAll();
    }

    /**
     * Retrieves a user by their ID.
     *
     * @param id
     *            The ID of the user to retrieve
     * @return UserDto containing user information
     * @throws ResourceNotFoundException
     *             if user is not found
     */
    @Override
    public UserDto getUserById ( final Long id ) {
        final User user = userRepository.findById( id )
                .orElseThrow( () -> new ResourceNotFoundException( "User not found with id: " + id ) );
        return convertToDto( user );
    }

    /**
     * Retrieves a user by their username.
     *
     * @param username
     *            The username of the user to retrieve
     * @return UserDto containing user information
     * @throws ResourceNotFoundException
     *             if user is not found
     */
    @Override
    public UserDto getUserByUsername ( final String username ) {
        final User user = userRepository.findByUsername( username )
                .orElseThrow( () -> new ResourceNotFoundException( "User not found with username: " + username ) );
        return convertToDto( user );
    }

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
    @Override
    public UserDto updateUser ( final Long id, final UserDto userDto ) {
        final User user = userRepository.findById( id )
                .orElseThrow( () -> new ResourceNotFoundException( "User not found with id: " + id ) );

        user.setName( userDto.getName() );
        user.setEmail( userDto.getEmail() );
        user.setUsername( userDto.getUsername() );

        final User updatedUser = userRepository.save( user );
        return convertToDto( updatedUser );
    }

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
    @Override
    public UserDto updateUserRoles ( final Long id, final Collection<Role> roles ) {
        final User user = userRepository.findById( id )
                .orElseThrow( () -> new ResourceNotFoundException( "User not found with id: " + id ) );

        user.setRoles( roles );
        final User updatedUser = userRepository.save( user );
        return convertToDto( updatedUser );
    }

    /**
     * Converts a User entity to a UserDto.
     *
     * @param user
     *            The User entity to convert
     * @return UserDto containing user information
     */
    private UserDto convertToDto ( final User user ) {
        final UserDto dto = new UserDto();
        dto.setName( user.getName() );
        dto.setUsername( user.getUsername() );
        dto.setEmail( user.getEmail() );
        dto.setRoles( user.getRoles() );
        return dto;
    }

    @Override
    public void deleteUser ( final Long id ) {
        final User user = userRepository.findById( id )
                .orElseThrow( () -> new ResourceNotFoundException( "User not found with id: " + id ) );

        userRepository.delete( user );
    }
}
