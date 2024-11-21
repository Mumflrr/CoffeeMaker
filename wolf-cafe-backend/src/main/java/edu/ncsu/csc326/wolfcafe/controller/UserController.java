package edu.ncsu.csc326.wolfcafe.controller;

import java.util.Collection;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.ncsu.csc326.wolfcafe.dto.RegisterDto;
import edu.ncsu.csc326.wolfcafe.dto.UserDto;
import edu.ncsu.csc326.wolfcafe.entity.Role;
import edu.ncsu.csc326.wolfcafe.service.AuthService;
import edu.ncsu.csc326.wolfcafe.service.UserService;

/**
 * UserController provides endpoints for user management operations.
 */
@CrossOrigin ( "*" )
@RestController
@RequestMapping ( "/api/users" )
public class UserController {

    /** Connection to AuthService */
    @Autowired
    private AuthService authService;

    /** Connection to UserService */
    @Autowired
    private UserService userService;

    /**
     * REST API method to retrieve all users
     *
     * @return ResponseEntity containing all users if successful
     */
    @GetMapping
    @PreAuthorize ( "hasRole('ADMIN')" )
    public ResponseEntity< ? > getAllUsers () {
        try {
            return new ResponseEntity<>( userService.getAllUsers(), HttpStatus.OK );
        }
        catch ( final Exception e ) {
            return new ResponseEntity<>( e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR );
        }
    }

    /**
     * REST API method to retrieve a user by their ID
     *
     * @param id
     *            The ID of the user to retrieve
     * @return ResponseEntity containing the requested user if found
     */
    @GetMapping ( "/{id}" )
    @PreAuthorize ( "hasRole('ADMIN')" )
    public ResponseEntity< ? > getUserById ( @PathVariable ( "id" ) final Long id ) {
        try {
            final UserDto user = userService.getUserById( id );
            if ( user == null ) {
                return new ResponseEntity<>( "User not found", HttpStatus.NOT_FOUND );
            }
            return new ResponseEntity<UserDto>( user, HttpStatus.OK );
        }
        catch ( final Exception e ) {
            return new ResponseEntity<>( e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR );
        }
    }

    /**
     * Get user by username
     * @param username
     * @return ResponseEntity containing the requested user if found
     */
    @GetMapping ( "/username/{username}" )
    @PreAuthorize ( "hasAnyRole('ADMIN', 'CUSTOMER', 'STAFF')" )
    public ResponseEntity< ? > getUserByUsername ( @PathVariable ( "username" ) final String username ) {
        try {
            final UserDto user = userService.getUserByUsername( username );
            if ( user == null ) {
                return new ResponseEntity<>( "User not found", HttpStatus.NOT_FOUND );
            }
            return new ResponseEntity<UserDto>( user, HttpStatus.OK );
        }
        catch ( final Exception e ) {
            return new ResponseEntity<>( e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR );
        }
    }

    /**
     * REST API method to create a new user
     *
     * @param registerDto
     *            The user registration information
     * @return ResponseEntity containing the created user if successful
     */
    @PostMapping
    @PreAuthorize ( "hasRole('ADMIN')" )
    public ResponseEntity< ? > createUser ( @RequestBody final RegisterDto registerDto ) {
        try {
            final String newUser = authService.register( registerDto );
            return new ResponseEntity<>( newUser, HttpStatus.CREATED );
        }
        catch ( final Exception e ) {
            return new ResponseEntity<>( e.getMessage(), HttpStatus.BAD_REQUEST );
        }
    }

    /**
     * REST API method to update an existing user
     *
     * @param id
     *            The ID of the user to update
     * @param userDto
     *            The updated user information
     * @return ResponseEntity containing the updated user if successful
     */
    @PutMapping ( "/{id}" )
    @PreAuthorize ( "hasRole('ADMIN')" )
    public ResponseEntity< ? > updateUser ( @PathVariable ( "id" ) final Long id, @RequestBody final UserDto userDto ) {
        try {
            final UserDto updatedUser = userService.updateUser( id, userDto );
            if ( updatedUser == null ) {
                return new ResponseEntity<>( "User not found", HttpStatus.NOT_FOUND );
            }
            return ResponseEntity.ok( updatedUser );
        }
        catch ( final Exception e ) {
            return new ResponseEntity<>( e.getMessage(), HttpStatus.BAD_REQUEST );
        }
    }

    /**
     * REST API method to delete a user
     *
     * @param id
     *            The ID of the user to delete
     * @return ResponseEntity with success or error message
     */
    @DeleteMapping ( "/{id}" )
    @PreAuthorize ( "hasRole('ADMIN')" )
    public ResponseEntity< ? > deleteUser ( @PathVariable ( "id" ) final Long id ) {
        try {
            authService.deleteUserById( id );
            return new ResponseEntity<>( "User successfully deleted", HttpStatus.OK );
        }
        catch ( final Exception e ) {
            return new ResponseEntity<>( e.getMessage(), HttpStatus.BAD_REQUEST );
        }
    }

    /**
     * REST API method to update user roles
     *
     * @param id
     *            The ID of the user whose roles are to be updated
     * @param roles
     *            The new set of roles for the user
     * @return ResponseEntity containing the updated user if successful
     */
    @PutMapping ( "/{id}/roles" )
    @PreAuthorize ( "hasRole('ADMIN')" )
    public ResponseEntity< ? > updateUserRoles ( @PathVariable ( "id" ) final Long id,
            @RequestBody final Collection<Role> roles ) {
        try {
            final UserDto updatedUser = userService.updateUserRoles( id, roles );
            if ( updatedUser == null ) {
                return new ResponseEntity<>( "User not found", HttpStatus.NOT_FOUND );
            }
            return ResponseEntity.ok( updatedUser );
        }
        catch ( final Exception e ) {
            return new ResponseEntity<>( e.getMessage(), HttpStatus.BAD_REQUEST );
        }
    }
}
