package com.lerneon.backend.features.user.services;

import java.util.Optional;

import com.lerneon.backend.features.user.models.entities.User;
import com.lerneon.backend.features.user.models.payload.request.UpdatePasswordRequest;
import com.lerneon.backend.features.user.models.payload.request.UpdateProfileRequest;

public interface UserService {
    Optional<User> findOptionalUserByEmail(String email);

    User findUserByEmail(String email);

    Boolean existByEmail(String email);

    User createUser(User user);

    User updatePassword(UpdatePasswordRequest updatePasswordRequest);

    User updateUser(Integer id, UpdateProfileRequest updateProfileRequest);
}
