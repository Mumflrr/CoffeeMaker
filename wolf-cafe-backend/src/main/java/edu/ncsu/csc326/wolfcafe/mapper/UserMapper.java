package edu.ncsu.csc326.wolfcafe.mapper;

import edu.ncsu.csc326.wolfcafe.dto.UserDto;
import edu.ncsu.csc326.wolfcafe.entity.User;

/*** Converts between UserDto and User entity */

public class UserMapper {

    /**
     * Converts a User entity to UserDto
     *
     * @param User
     *            User to convert
     * @return UserDto object
     */
    public static UserDto mapToUserDto ( final User user ) {
        final UserDto dto = new UserDto();
        dto.setId( user.getId() );
        dto.setName( user.getName() );
        dto.setUsername( user.getUsername() );
        dto.setEmail( user.getEmail() );
        dto.setRoles( user.getRoles() );
        return dto;
    }

    /**
     * Converts a UserDto object to a User entity.
     *
     * @param UserDto
     *            UserDto to convert
     * @return User entity
     */
    public static User mapToUser ( final UserDto user ) {
        final User dto = new User();
        dto.setName( user.getName() );
        dto.setUsername( user.getUsername() );
        dto.setEmail( user.getEmail() );
        dto.setRoles( user.getRoles() );
        return dto;
    }
}
