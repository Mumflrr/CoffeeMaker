package edu.ncsu.csc326.wolfcafe.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import edu.ncsu.csc326.wolfcafe.dto.RegisterDto;
import edu.ncsu.csc326.wolfcafe.entity.User;
import edu.ncsu.csc326.wolfcafe.repository.RoleRepository;
import edu.ncsu.csc326.wolfcafe.repository.UserRepository;
import edu.ncsu.csc326.wolfcafe.service.AuthService;
import edu.ncsu.csc326.wolfcafe.service.UserService;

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

    @Autowired
    private RoleRepository roleRepository;

    @BeforeEach
    @WithMockUser ( username = "admin", roles = "ADMIN" )
    void setUp () {
        // Clear all users before each test
        // final List<User> users = userService.getAllUsers();
        // for ( final User user : users ) {
        // authService.deleteUserById( user.getId() );
        // }
        userRepository.deleteAll();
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
        users.add( createdUser );
        users.add( createdUser2 );
    }

    @Test
    @WithMockUser ( username = "admin", roles = "ADMIN" )
    void testGetAllUsers () throws Exception {
        when( userService.getAllUsers() ).thenReturn( users );

        mockMvc.perform( get( "/api/users" ) ).andExpect( status().isOk() ).andExpect( jsonPath( "$", hasSize( 3 ) ) )
                .andExpect( jsonPath( "$[0].id", is( 1 ) ) ).andExpect( jsonPath( "$[0].name", is( "John Doe" ) ) )
                .andExpect( jsonPath( "$[0].email", is( "john@example.com" ) ) )
                .andExpect( jsonPath( "$[0].username", is( "johndoe" ) ) )
                .andExpect( jsonPath( "$[0].roles[0]", is( "ROLE_USER" ) ) );
    }

    // @Test
    // @WithMockUser ( username = "admin", roles = "ADMIN" )
    // void testGetUserById () throws Exception {
    // when( userService.getUserById( 1L ) ).thenReturn(
    // UserMapper.mapToUserDto( users.get( 0 ) ) );
    //
    // mockMvc.perform( get( "/api/users/1" ) ).andExpect( status().isOk()
    // ).andExpect( jsonPath( "$.id", is( 1 ) ) )
    // .andExpect( jsonPath( "$.name", is( "John Doe" ) ) )
    // .andExpect( jsonPath( "$.email", is( "john@example.com" ) ) )
    // .andExpect( jsonPath( "$.username", is( "johndoe" ) ) )
    // .andExpect( jsonPath( "$.roles[0]", is( "ROLE_USER" ) ) );
    // }
    //
    // @Test
    // @WithMockUser ( username = "admin", roles = "ADMIN" )
    // void testCreateUser () throws Exception {
    // final RegisterDto registerDto = new RegisterDto( "Jane Doe",
    // "jane@example.com", "janedoe", "password" );
    // when( authService.register( registerDto ) ).thenReturn( "User created" );
    //
    // mockMvc.perform( post( "/api/users" ).contentType(
    // MediaType.APPLICATION_JSON )
    // .content( new ObjectMapper().writeValueAsString( registerDto ) )
    // ).andExpect( status().isCreated() )
    // .andExpect( jsonPath( "$" ).value( "User created" ) );
    // }

    // @Test
    // @WithMockUser ( username = "admin", roles = "ADMIN" )
    // void testUpdateUser () throws Exception {
    // final UserDto updatedUser = new UserDto( 1L, "John Doe Updated",
    // "john.updated@example.com", "johndoeUpdated",
    // Collections.singleton( Role.ROLE_USER ) );
    // when( userService.updateUser( 1L, updatedUser ) ).thenReturn( updatedUser
    // );
    //
    // mockMvc.perform( put( "/api/users/1" ).contentType(
    // MediaType.APPLICATION_JSON )
    // .content( new ObjectMapper().writeValueAsString( updatedUser ) )
    // ).andExpect( status().isOk() )
    // .andExpect( jsonPath( "$.id", is( 1 ) ) ).andExpect( jsonPath( "$.name",
    // is( "John Doe Updated" ) ) )
    // .andExpect( jsonPath( "$.email", is( "john.updated@example.com" ) ) )
    // .andExpect( jsonPath( "$.username", is( "johndoeUpdated" ) ) )
    // .andExpect( jsonPath( "$.roles[0]", is( "ROLE_USER" ) ) );
    // }

    // @Test
    // @WithMockUser ( username = "admin", roles = "ADMIN" )
    // void testDeleteUser () throws Exception {
    // doThrow( new RuntimeException( "Error deleting user" ) ).when(
    // authService ).deleteUserById( 1L );
    //
    // mockMvc.perform( delete( "/api/users/1" ) ).andExpect(
    // status().isBadRequest() )
    // .andExpect( jsonPath( "$" ).value( "Error deleting user" ) );
    // }

    // @Test
    // @WithMockUser ( username = "admin", roles = "ADMIN" )
    // void testUpdateUserRoles () throws Exception {
    // final UserDto updatedUser = new UserDto( 1L, "John Doe",
    // "john@example.com", "johndoe",
    // Arrays.asList( Role.ROLE_USER, Role.ROLE_ADMIN ) );
    // when( userService.updateUserRoles( 1L, Arrays.asList( Role.ROLE_USER,
    // Role.ROLE_ADMIN ) ) )
    // .thenReturn( updatedUser );
    //
    // mockMvc.perform( put( "/api/users/1/roles" ).contentType(
    // MediaType.APPLICATION_JSON )
    // .content( new ObjectMapper().writeValueAsString( Arrays.asList(
    // Role.ROLE_USER, Role.ROLE_ADMIN ) ) ) )
    // .andExpect( status().isOk() ).andExpect( jsonPath( "$.id", is( 1 ) ) )
    // .andExpect( jsonPath( "$.name", is( "John Doe" ) ) )
    // .andExpect( jsonPath( "$.email", is( "john@example.com" ) ) )
    // .andExpect( jsonPath( "$.username", is( "johndoe" ) ) )
    // .andExpect( jsonPath( "$.roles[0]", is( "ROLE_USER" ) ) )
    // .andExpect( jsonPath( "$.roles[1]", is( "ROLE_ADMIN" ) ) );
    // }
}
