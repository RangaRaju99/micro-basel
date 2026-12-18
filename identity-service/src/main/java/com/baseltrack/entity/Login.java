package com.baseltrack.entity;import jakarta.persistence.*;/**
 * Models login data used by identity authentication.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Carries login information between identity authentication components.
 */
@Entity @Table(name="logins")public class Login extends BaseEntity {@Id @GeneratedValue(strategy=GenerationType.IDENTITY)private Long id;public Long getId(){return id;}}
