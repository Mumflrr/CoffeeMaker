package edu.ncsu.csc326.wolfcafe.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import edu.ncsu.csc326.wolfcafe.dto.RegisterDto;
import edu.ncsu.csc326.wolfcafe.dto.UserDto;
import edu.ncsu.csc326.wolfcafe.entity.Role;
import edu.ncsu.csc326.wolfcafe.entity.User;
import edu.ncsu.csc326.wolfcafe.mapper.UserMapper;
import edu.ncsu.csc326.wolfcafe.repository.UserRepository;
import edu.ncsu.csc326.wolfcafe.service.AuthService;
import edu.ncsu.csc326.wolfcafe.service.UserService;
import jakarta.transaction.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerTest {

    @Autowired
    private MockMvc        mockMvc;

    @MockBean
    private UserService    userService;

    @MockBean
    private AuthService    authService;

    private List<User>     users;

    @Autowired
    private UserRepository userRepository;

    @MockBean
    UserMapper             userMapper;

    @BeforeEach
    @WithMockUser ( username = "admin", roles = "ADMIN" )
    void setUp () {
        // Initialize the users list
        users = new ArrayList<>();

        // Clear database
        userRepository.deleteAll();

        // Create first user
        User createdUser = new User();
        createdUser.setId( 1L ); // Set ID explicitly for testing
        createdUser.setName( "John Doe" );
        createdUser.setUsername( "johndoe" );
        createdUser.setEmail( "johndoe@example.com" );
        createdUser.setPassword( "apple" );
        final Set<Role> roles = new HashSet<>();
        roles.add( new Role( null, "ROLE_CUSTOMER" ) );
        createdUser.setRoles( roles );
        createdUser = userRepository.save( createdUser );
        users.add( createdUser );

        // Create second user
        User createdUser2 = new User();
        createdUser2.setId( 2L );
        createdUser2.setName( "Jane Doe" );
        createdUser2.setUsername( "janedoe" );
        createdUser2.setEmail( "janedoe@example.com" );
        createdUser2.setPassword( "apple" );
        createdUser2.setRoles( roles );
        createdUser2 = userRepository.save( createdUser2 );
        users.add( createdUser2 );

        // Set up mock behavior
        when( userService.getAllUsers() ).thenReturn( users );
    }

    @Test
    @WithMockUser ( username = "admin", roles = "ADMIN" )
    @Transactional
    void testGetAllUsers () throws Exception {
        // Test GET /api/users to return all users with correct data
        mockMvc.perform( get( "/api/users" ) ).andExpect( status().isOk() ).andExpect( jsonPath( "$", hasSize( 2 ) ) )
                .andExpect( jsonPath( "$[0].name", is( "John Doe" ) ) )
                .andExpect( jsonPath( "$[0].email", is( "johndoe@example.com" ) ) )
                .andExpect( jsonPath( "$[0].username", is( "johndoe" ) ) )
                .andExpect( jsonPath( "$[1].name", is( "Jane Doe" ) ) )
                .andExpect( jsonPath( "$[1].email", is( "janedoe@example.com" ) ) )
                .andExpect( jsonPath( "$[1].username", is( "janedoe" ) ) );
    }

    @Test
    @WithMockUser ( username = "admin", roles = "ADMIN" )
    @Transactional
    void testGetUserById () throws Exception {
        // Test GET /api/users/{id} with valid user ID
        final UserDto userDto = UserMapper.mapToUserDto( users.get( 0 ) );
        when( userService.getUserById( 1L ) ).thenReturn( userDto );

        mockMvc.perform( get( "/api/users/1" ) ).andExpect( status().isOk() )
                .andExpect( jsonPath( "$.name", is( "John Doe" ) ) )
                .andExpect( jsonPath( "$.email", is( "johndoe@example.com" ) ) )
                .andExpect( jsonPath( "$.username", is( "johndoe" ) ) )
                .andExpect( jsonPath( "$.roles[0].name", is( "ROLE_CUSTOMER" ) ) );

        // Invalid User
        when( userService.getUserById( 1L ) ).thenReturn( null );

        mockMvc.perform( get( "/api/users/1" ) ).andExpect( status().isNotFound() )
                .andExpect( content().string( "User not found" ) );
    }

    @Test
    @WithMockUser ( username = "admin", roles = "ADMIN" )
    @Transactional
    void testCreateUser () throws Exception {
        // Test POST /api/users to final create a new user
        final RegisterDto registerDto = new RegisterDto( "Teddy Zhang", "teddyzhang@example.com", "teddyzhang",
                "password" );

        when( authService.register( any( RegisterDto.class ) ) ).thenReturn( "User registered successfully." );

        mockMvc.perform( post( "/api/users" ).contentType( MediaType.APPLICATION_JSON ).characterEncoding( "UTF-8" )
                .content( new ObjectMapper().writeValueAsString( registerDto ) ) ).andExpect( status().isCreated() )
                .andExpect( content().contentType( MediaType.TEXT_PLAIN + ";charset=UTF-8" ) )
                .andExpect( content().string( "User registered successfully." ) );

        final RegisterDto registerDto2 = new RegisterDto( "Teddy Zhang", "teddyzhang@example.com", "teddyzhang",
                "password" );

        // Simulate an exception being thrown when trying to register the user
        when( authService.register( any( RegisterDto.class ) ) )
                .thenThrow( new RuntimeException( "Invalid registration details" ) );

        mockMvc.perform( post( "/api/users" ).contentType( MediaType.APPLICATION_JSON ).characterEncoding( "UTF-8" )
                .content( new ObjectMapper().writeValueAsString( registerDto2 ) ) ).andExpect( status().isBadRequest() )
                .andExpect( content().contentType( MediaType.TEXT_PLAIN + ";charset=UTF-8" ) )
                .andExpect( content().string( "Invalid registration details" ) );
    }

    @Test
    @WithMockUser ( username = "admin", roles = "ADMIN" )
    @Transactional
    void testUpdateUser () throws Exception {
        // Create a user to update (using data from setUp)
        final User existingUser = users.get( 0 );

        final UserDto updatedUserDto = new UserDto();
        updatedUserDto.setName( "John Doe Updated" );
        updatedUserDto.setUsername( "johndoe_updated" );
        updatedUserDto.setEmail( "johndoe_updated@example.com" );

        when( userService.updateUser( any( Long.class ), any( UserDto.class ) ) ).thenReturn( updatedUserDto );

        // Perform the PUT request
        mockMvc.perform( put( "/api/users/1" ).contentType( MediaType.APPLICATION_JSON )
                .content( new ObjectMapper().writeValueAsString( updatedUserDto ) ) ).andExpect( status().isOk() )
                .andExpect( content().contentType( MediaType.APPLICATION_JSON ) )
                .andExpect( jsonPath( "$.email", is( "johndoe_updated@example.com" ) ) )
                .andExpect( jsonPath( "$.username", is( "johndoe_updated" ) ) );

        // Test user not found
        final UserDto updatedUserDto2 = new UserDto();
        updatedUserDto.setName( "John Doe Updated" );
        updatedUserDto.setUsername( "johndoe_updated" );
        updatedUserDto.setEmail( "johndoe_updated@example.com" );

        when( userService.updateUser( any( Long.class ), any( UserDto.class ) ) ).thenReturn( null );

        mockMvc.perform( put( "/api/users/1" ).contentType( MediaType.APPLICATION_JSON )
                .content( new ObjectMapper().writeValueAsString( updatedUserDto2 ) ) )
                .andExpect( status().isNotFound() )
                .andExpect( content().contentType( MediaType.TEXT_PLAIN + ";charset=UTF-8" ) )
                .andExpect( content().string( "User not found" ) );

        // Test bad request
        final UserDto updatedUserDto3 = new UserDto();
        updatedUserDto.setName( "John Doe Updated" );
        updatedUserDto.setUsername( "johndoe_updated" );
        updatedUserDto.setEmail( "johndoe_updated@example.com" );

        when( userService.updateUser( any( Long.class ), any( UserDto.class ) ) )
                .thenThrow( new RuntimeException( "Invalid user data" ) );

        mockMvc.perform( put( "/api/users/1" ).contentType( MediaType.APPLICATION_JSON )
                .content( new ObjectMapper().writeValueAsString( updatedUserDto3 ) ) )
                .andExpect( status().isBadRequest() )
                .andExpect( content().contentType( MediaType.TEXT_PLAIN + ";charset=UTF-8" ) )
                .andExpect( content().string( "Invalid user data" ) );
    }

    @Test
    @WithMockUser ( username = "admin", roles = "ADMIN" )
    @Transactional
    void testDeleteUser () throws Exception {
        // Test DELETE /api/users/{id} with error during deletion
        doThrow( new RuntimeException( "Error deleting user" ) ).when( authService ).deleteUserById( 1L );

        mockMvc.perform( delete( "/api/users/1" ) ).andExpect( status().isBadRequest() )
                .andExpect( jsonPath( "$" ).value( "Error deleting user" ) );

        // Test successful DELETE user
        doNothing().when( authService ).deleteUserById( 1L );
        mockMvc.perform( delete( "/api/users/1" ) ).andExpect( status().isOk() )
                .andExpect( content().string( "User successfully deleted" ) );
    }

    @Test
    @WithMockUser ( username = "admin", roles = "ADMIN" )
    @Transactional
    void testUpdateUserRoles () throws Exception {
        // Define new roles for the user
        final User existingUser = users.get( 0 );

        final Collection<Role> updatedRoles = List.of( new Role( null, "USER" ), new Role( null, "ADMIN" ) );

        final UserDto updatedUserDto = new UserDto();
        updatedUserDto.setName( "John Doe Updated" );
        updatedUserDto.setUsername( "johndoe_updated" );
        updatedUserDto.setEmail( "johndoe_updated@example.com" );
        updatedUserDto.setRoles( updatedRoles ); // Add roles

        when( userService.updateUserRoles( any( Long.class ), any( Collection.class ) ) ).thenReturn( updatedUserDto );

        // Perform PUT request to update the user roles and check the response
        mockMvc.perform( put( "/api/users/1/roles" ).contentType( MediaType.APPLICATION_JSON )
                .content( new ObjectMapper().writeValueAsString( updatedRoles ) ) ).andExpect( status().isOk() )
                .andExpect( content().contentType( MediaType.APPLICATION_JSON ) )
                .andExpect( jsonPath( "$.email", is( "johndoe_updated@example.com" ) ) )
                .andExpect( jsonPath( "$.username", is( "johndoe_updated" ) ) )
                .andExpect( jsonPath( "$.roles[0].name", is( "USER" ) ) )
                .andExpect( jsonPath( "$.roles[1].name", is( "ADMIN" ) ) );

        // Test when user is not found
        when( userService.updateUserRoles( any( Long.class ), any( Collection.class ) ) ).thenReturn( null );

        mockMvc.perform( put( "/api/users/1/roles" ).contentType( MediaType.APPLICATION_JSON )
                .content( new ObjectMapper().writeValueAsString( updatedRoles ) ) ).andExpect( status().isNotFound() )
                .andExpect( content().contentType( MediaType.TEXT_PLAIN + ";charset=UTF-8" ) )
                .andExpect( content().string( "User not found" ) );

        // Test invalid roles data (or any exception in service method)
        when( userService.updateUserRoles( any( Long.class ), any( Collection.class ) ) )
                .thenThrow( new RuntimeException( "Invalid roles data" ) );

        mockMvc.perform( put( "/api/users/1/roles" ).contentType( MediaType.APPLICATION_JSON )
                .content( new ObjectMapper().writeValueAsString( updatedRoles ) ) ).andExpect( status().isBadRequest() )
                .andExpect( content().contentType( MediaType.TEXT_PLAIN + ";charset=UTF-8" ) )
                .andExpect( content().string( "Invalid roles data" ) );
    }

}
