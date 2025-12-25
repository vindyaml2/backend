package com.swayatra.backend.Controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.swayatra.backend.Model.User;
import com.swayatra.backend.Repository.UserRepository;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.POST, RequestMethod.GET, RequestMethod.PUT, RequestMethod.OPTIONS})
public class UserController {

    @Autowired
    private UserRepository userRepository;

    // Reads "C:/Swayatra/uploads/" from application.properties
    @Value("${file.upload-dir}")
    private String uploadDir;

    // --- 1. REGISTRATION (Verified Karnataka & Aadhaar) ---
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(
            @RequestParam("name") String name,
            @RequestParam("nameKannada") String nameKannada, // Received from Flutter
            @RequestParam("phone") String phone,
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            @RequestParam("gender") String gender,
            @RequestParam("state") String state, 
            @RequestParam("aadhaarNumber") String aadhaarNumber, 
            @RequestParam("profilePhoto") MultipartFile profilePhoto,
            @RequestParam("aadhaarPhoto") MultipartFile aadhaarPhoto) {

        try {
            // 1. Aadhaar Format Validation (12 digits, starts with 2-9)
            if (!aadhaarNumber.matches("^[2-9]{1}[0-9]{11}$")) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid Aadhaar Number format.");
            }

            // 2. Karnataka Residency Enforcement
            if (!"Karnataka".equalsIgnoreCase(state)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Registration is restricted to Karnataka residents only.");
            }

            // 3. Ensure photos are provided
            if (profilePhoto.isEmpty() || aadhaarPhoto.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Both Profile and Aadhaar photos are required for verification.");
            }

            // 4. Handle File Storage (Using external C:/ drive path)
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String profileName = UUID.randomUUID() + "_" + profilePhoto.getOriginalFilename();
            String aadhaarName = UUID.randomUUID() + "_" + aadhaarPhoto.getOriginalFilename();

            Files.copy(profilePhoto.getInputStream(), uploadPath.resolve(profileName), StandardCopyOption.REPLACE_EXISTING);
            Files.copy(aadhaarPhoto.getInputStream(), uploadPath.resolve(aadhaarName), StandardCopyOption.REPLACE_EXISTING);

            // 5. Create and Save User Entity
            User user = new User();
            user.setName(name);
            user.setNameKannada(nameKannada); // Stores the Kannada name from Flutter
            user.setPhone(phone);
            user.setEmail(email);
            user.setPassword(password);
            user.setGender(gender);
            user.setAadhaarNumber(aadhaarNumber);
            user.setState(state);
            user.setProfilePhotoPath(profileName);
            user.setAadhaarPhotoPath(aadhaarName);
            
            // Sync Shakti Status
            user.updateShaktiStatus();

            userRepository.save(user);
            return ResponseEntity.ok(Map.of(
                "message", "Verified & Registered successfully", 
                "userId", user.getId(),
                "kannadaName", nameKannada
            ));

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Server Error: " + e.getMessage());
        }
    }

    // --- 2. LOGIN ---
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody User loginData) {
        User foundUser = userRepository.findByEmail(loginData.getEmail());
        if (foundUser != null && foundUser.getPassword().equals(loginData.getPassword())) {
            return ResponseEntity.ok(foundUser);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid Email or Password");
        }
    }

    // --- 3. GET USER BY ID ---
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return userRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // --- 4. UPDATE USER ---
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody Map<String, String> updates) {
        return userRepository.findById(id).map(user -> {
            if (updates.containsKey("gender")) {
                user.setGender(updates.get("gender"));
                user.updateShaktiStatus();
            }
            if (updates.containsKey("name")) user.setName(updates.get("name"));
            if (updates.containsKey("phone")) user.setPhone(updates.get("phone"));
            
            userRepository.save(user);
            return ResponseEntity.ok(user);
        }).orElse(ResponseEntity.notFound().build());
    }
}