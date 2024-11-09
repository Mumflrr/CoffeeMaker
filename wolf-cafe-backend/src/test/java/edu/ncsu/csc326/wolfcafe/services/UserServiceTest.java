package edu.ncsu.csc326.wolfcafe.services;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import edu.ncsu.csc326.wolfcafe.dto.RegisterDto;
import edu.ncsu.csc326.wolfcafe.dto.UserDto;
import edu.ncsu.csc326.wolfcafe.entity.Role;
import edu.ncsu.csc326.wolfcafe.entity.User;
import edu.ncsu.csc326.wolfcafe.exception.ResourceNotFoundException;
import edu.ncsu.csc326.wolfcafe.exception.WolfCafeAPIException;
import edu.ncsu.csc326.wolfcafe.mapper.UserMapper;
import edu.ncsu.csc326.wolfcafe.repository.UserRepository;
import edu.ncsu.csc326.wolfcafe.service.AuthService;
import edu.ncsu.csc326.wolfcafe.service.UserService;

@SpringBootTest
public class UserServiceTest {

    @Autowired
    private UserService    userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthService    authService;

    @BeforeEach
    public void setUp () throws Exception {
        // Clear all users before each test
        final List<User> users = userService.getAllUsers();
        for ( final User user : users ) {
            authService.deleteUserById( user.getId() );
        }
    }

    @Test
    @Transactional
    public void testCreateAndGetUser () {
        // Create a new user
        final RegisterDto registerDto = new RegisterDto();
        registerDto.setName( "John Doe" );
        registerDto.setUsername( "johndoe" );
        registerDto.setEmail( "johndoe@example.com" );
        registerDto.setPassword( "apple" );

        final String user = authService.register( registerDto );

        final Optional<User> optionalUser = userRepository.findByUsername( "johndoe" );
        final User fetchedUser = optionalUser.orElse( new User() );

        // Get the user by ID
        assertAll( "Fetched user", () -> assertEquals( "John Doe", fetchedUser.getName() ),
                () -> assertEquals( "johndoe", fetchedUser.getUsername() ),
                () -> assertEquals( "johndoe@example.com", fetchedUser.getEmail() ),
                () -> assertEquals( 1, fetchedUser.getRoles().size() ),
                () -> assertEquals( "ROLE_CUSTOMER", fetchedUser.getRoles().iterator().next().getName() ) );

        // Get the user by username
        final UserDto fetchedUser2 = userService.getUserByUsername( "johndoe" );
        assertAll( "Fetched user by username", () -> assertEquals( "John Doe", fetchedUser2.getName() ),
                () -> assertEquals( "johndoe", fetchedUser2.getUsername() ),
                () -> assertEquals( "johndoe@example.com", fetchedUser2.getEmail() ),
                () -> assertEquals( 1, fetchedUser2.getRoles().size() ),
                () -> assertEquals( "ROLE_CUSTOMER", fetchedUser2.getRoles().iterator().next().getName() ) );

        // Test creating a user with same email then same name
        final RegisterDto registerDto2 = new RegisterDto();
        registerDto2.setName( "John Doe" );
        registerDto2.setUsername( "johndoe" );
        registerDto2.setEmail( "janedoe2@example.com" );
        registerDto2.setPassword( "apple" );

        assertThrows( WolfCafeAPIException.class, () -> authService.register( registerDto2 ) );

        final RegisterDto registerDto3 = new RegisterDto();
        registerDto3.setName( "John Doe" );
        registerDto3.setUsername( "janedoe" );
        registerDto3.setEmail( "johndoe@example.com" );
        registerDto3.setPassword( "apple" );

        assertThrows( WolfCafeAPIException.class, () -> authService.register( registerDto3 ) );
    }

    @Test
    @Transactional
    public void testUpdateUser () {
        // Create a new user
        final RegisterDto registerDto = new RegisterDto();
        registerDto.setName( "John Doe" );
        registerDto.setUsername( "johndoe" );
        registerDto.setEmail( "johndoe@example.com" );
        registerDto.setPassword( "apple" );

        final String user = authService.register( registerDto );

        final Optional<User> optionalUser = userRepository.findByUsername( "johndoe" );
        User createdUser = new User();
        if ( optionalUser.isPresent() ) {
            createdUser = optionalUser.get();
        }
        // UserMapper.mapToUser( userService.getUserByUsername( "johndoe" ) );
        // Update the user
        createdUser.setName( "Jane Doe" );
        createdUser.setUsername( "janedoe" );
        createdUser.setEmail( "janedoe@example.com" );
        final Collection<Role> roles = new HashSet<>();
        roles.add( new Role( null, "ROLE_ADMIN" ) );
        createdUser.setRoles( roles );

        final UserDto updatedUser = userService.updateUser( createdUser.getId(),
                UserMapper.mapToUserDto( createdUser ) );

        // Verify the updated user
        assertAll( "Updated user", () -> assertEquals( "Jane Doe", updatedUser.getName() ),
                () -> assertEquals( "janedoe", updatedUser.getUsername() ),
                () -> assertEquals( "janedoe@example.com", updatedUser.getEmail() ),
                () -> assertEquals( 1, updatedUser.getRoles().size() ),
                () -> assertEquals( "ROLE_ADMIN", updatedUser.getRoles().iterator().next().getName() ) );
    }

    @Test
    @Transactional
    public void testUpdateUserRoles () {
        // Create a new user
        final RegisterDto registerDto = new RegisterDto();
        registerDto.setName( "John Doe" );
        registerDto.setUsername( "johndoe" );
        registerDto.setEmail( "johndoe@example.com" );
        registerDto.setPassword( "apple" );

        final String user = authService.register( registerDto );

        final Optional<User> optionalUser = userRepository.findByUsername( "johndoe" );
        User createdUser = new User();
        if ( optionalUser.isPresent() ) {
            createdUser = optionalUser.get();
        }

        // Update the user's roles
        final Collection<Role> roles = new HashSet<>();
        roles.add( new Role( null, "ROLE_ADMIN" ) );
        final UserDto updatedUser = userService.updateUserRoles( createdUser.getId(), roles );

        // Verify the updated user's roles
        assertAll( "Updated user roles", () -> assertEquals( "John Doe", updatedUser.getName() ),
                () -> assertEquals( "johndoe", updatedUser.getUsername() ),
                () -> assertEquals( "johndoe@example.com", updatedUser.getEmail() ),
                () -> assertEquals( 1, updatedUser.getRoles().size() ),
                () -> assertEquals( "ROLE_ADMIN", updatedUser.getRoles().iterator().next().getName() ) );
    }

    @Test
    @Transactional
    public void testGetAllUsers () {
        // Create some users
        final RegisterDto registerDto = new RegisterDto();
        registerDto.setName( "John Doe" );
        registerDto.setUsername( "johndoe" );
        registerDto.setEmail( "johndoe@example.com" );
        registerDto.setPassword( "apple" );

        final String user = authService.register( registerDto );

        final Optional<User> optionalUser = userRepository.findByUsername( "johndoe" );
        User createdUser = new User();
        if ( optionalUser.isPresent() ) {
            createdUser = optionalUser.get();
        }

        final RegisterDto registerDto2 = new RegisterDto();
        registerDto2.setName( "Jane Doe" );
        registerDto2.setUsername( "janedoe" );
        registerDto2.setEmail( "janedoe@example.com" );
        registerDto2.setPassword( "apple" );

        final String user2 = authService.register( registerDto2 );

        final Optional<User> optionalUser2 = userRepository.findByUsername( "johndoe" );
        User createdUser2 = new User();
        if ( optionalUser2.isPresent() ) {
            createdUser2 = optionalUser2.get();
        }

        // Get all users
        final List<User> users = userService.getAllUsers();
        assertAll( "All users", () -> assertEquals( 2, users.size() ),
                () -> assertTrue( users.stream().anyMatch( u -> u.getUsername().equals( "johndoe" ) ) ),
                () -> assertTrue( users.stream().anyMatch( u -> u.getUsername().equals( "janedoe" ) ) ) );
    }

    @Test
    @Transactional
    public void testDeleteUser () {
        // Create a new user
        final RegisterDto registerDto = new RegisterDto();
        registerDto.setName( "John Doe" );
        registerDto.setUsername( "johndoe" );
        registerDto.setEmail( "johndoe@example.com" );
        registerDto.setPassword( "apple" );

        final String user = authService.register( registerDto );

        final Optional<User> optionalUser = userRepository.findByUsername( "johndoe" );
        final User createdUser = optionalUser.orElse( new User() );

        // Delete the user
        authService.deleteUserById( createdUser.getId() );

        // Verify the user is deleted
        assertThrows( ResourceNotFoundException.class, () -> userService.getUserById( createdUser.getId() ) );
    }
}
