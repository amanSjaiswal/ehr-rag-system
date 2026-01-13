package com.medrag.ehr_rag_system.entity;


import jakarta.persistence.*;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")// 'user' is a reserved keyword in Postgres, so we use 'users'
@Data  // Lombok generates Getters, Setters, toString
@AllArgsConstructor
@NoArgsConstructor
public class User {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, unique = true)
    private String email;

    @Enumerated(EnumType.STRING)
    private Role role; // e.g., DOCTOR, PATIENT   



    public enum Role{
        DOCTOR,
        PATIENT
    }
    
}
