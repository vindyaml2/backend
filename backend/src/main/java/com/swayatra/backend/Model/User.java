package com.swayatra.backend.Model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String nameKannada;

    @Column(nullable = false)
    private String phone;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    @Column(nullable = false)
    private String password;
    
    private String gender;

    @Column(unique = true, nullable = false)
    private String aadhaarNumber;

    private String state = "Karnataka";

    private String profilePhotoPath;
    private String aadhaarPhotoPath;

    @Column(name = "shakti_eligible")
    private boolean shaktiEligible = false;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Ticket> tickets;

    // --- MANUALLY ADDED GETTERS AND SETTERS (Fixes the "Undefined" errors) ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getNameKannada() { return nameKannada; }
    public void setNameKannada(String nameKannada) { this.nameKannada = nameKannada; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getAadhaarNumber() { return aadhaarNumber; }
    public void setAadhaarNumber(String aadhaarNumber) { this.aadhaarNumber = aadhaarNumber; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getProfilePhotoPath() { return profilePhotoPath; }
    public void setProfilePhotoPath(String path) { this.profilePhotoPath = path; }

    public String getAadhaarPhotoPath() { return aadhaarPhotoPath; }
    public void setAadhaarPhotoPath(String path) { this.aadhaarPhotoPath = path; }

    public boolean isShaktiEligible() { return shaktiEligible; }
    public void setShaktiEligible(boolean shaktiEligible) { this.shaktiEligible = shaktiEligible; }

    public List<Ticket> getTickets() { return tickets; }
    public void setTickets(List<Ticket> tickets) { this.tickets = tickets; }

    public void updateShaktiStatus() {
        this.shaktiEligible = "Female".equalsIgnoreCase(this.gender) && "Karnataka".equalsIgnoreCase(this.state);
    }
    public void verifyShaktiEligibility() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'verifyShaktiEligibility'");
    }
}