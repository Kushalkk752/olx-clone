package com.olx.resale.app.service;

import com.olx.resale.app.entity.User;
import com.olx.resale.app.entity.enums.Role;
import com.olx.resale.app.payload.*;

import java.util.List;
import java.util.Set;

public interface UserService {

   RegistrationResponse signUp(RegistrationRequest registrationRequest, Set<Role> role);

   User getUserById(long id);

    UserDto getProfileDetails();
}
