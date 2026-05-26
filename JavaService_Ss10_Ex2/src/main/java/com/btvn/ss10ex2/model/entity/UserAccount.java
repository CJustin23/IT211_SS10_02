package com.btvn.ss10ex2.model.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "user_accounts")
@Data
public class UserAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    private Double balance;
}