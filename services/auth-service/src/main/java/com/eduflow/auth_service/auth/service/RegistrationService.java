
package com.eduflow.auth_service.auth.service;

import com.eduflow.auth_service.auth.dto.StudentRegistrationRequest;
import com.eduflow.auth_service.role.entity.Role;
import com.eduflow.auth_service.role.repository.RoleRepository;
import com.eduflow.auth_service.user.entity.User;
import com.eduflow.auth_service.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.eduflow.auth_service.auth.dto.InstructorRegistrationRequest;
import com.eduflow.auth_service.instructor.entity.InstructorProfile;
import com.eduflow.auth_service.instructor.repository.InstructorProfileRepository;

@Service
@RequiredArgsConstructor
public class RegistrationService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final InstructorProfileRepository instructorProfileRepository;

    @Transactional
    public User registerStudent(StudentRegistrationRequest request) {

        // Check whether the email is already registered.
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new IllegalArgumentException("Email is already registered.");
        }

        // Retrieve the STUDENT role.
        Role studentRole = roleRepository.findByName("STUDENT")
                .orElseThrow(() ->
                        new IllegalStateException("STUDENT role not found.")
                );

        // Create the user.
        User user = new User();
        user.setEmail(request.email().trim().toLowerCase());
        user.setFullName(request.fullName().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        // Assign the STUDENT role.
        user.getRoles().add(studentRole);

        return userRepository.save(user);
    }

    @Transactional
    public User registerInstructor(InstructorRegistrationRequest request) {

        // Check whether the email is already registered.
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new IllegalArgumentException("Email is already registered.");
        }

        // Create the user account.
        User user = new User();
        user.setEmail(request.email().trim().toLowerCase());
        user.setFullName(request.fullName().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        // Save the user first so it has a generated UUID.
        User savedUser = userRepository.save(user);

        // Create the instructor profile.
        InstructorProfile profile = new InstructorProfile();
        profile.setUser(savedUser);
        profile.setBio(request.bio());
        profile.setAreasOfExpertise(request.areasOfExpertise());

        // Save the profile with its initial DRAFT status.
        instructorProfileRepository.save(profile);

        return savedUser;
    }

}
