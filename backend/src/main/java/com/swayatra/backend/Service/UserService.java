package com.swayatra.backend.Service;

import java.io.File;
import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.swayatra.backend.Model.User;
import com.swayatra.backend.Repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public User registerNewUser(User user, MultipartFile aadhaarPhoto) throws IOException {
        // Apply Shakti Logic
        user.verifyShaktiEligibility();

        // Save Photo to local drive
        String uploadDir = "C:/swayatra_uploads/";
        File directory = new File(uploadDir);
        if (!directory.exists()) directory.mkdirs();

        String filePath = uploadDir + user.getName() + "_aadhaar.jpg";
        aadhaarPhoto.transferTo(new File(filePath));
        
        user.setAadhaarPhotoPath(filePath);
        return userRepository.save(user);
    }

    // ✨ ADD THIS NEW METHOD ✨
    /**
     * Get user by ID - needed for ticket booking
     */
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
    }
}