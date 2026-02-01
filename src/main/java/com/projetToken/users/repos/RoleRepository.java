package com.projetToken.users.repos;

import org.springframework.data.jpa.repository.JpaRepository;

import com.projetToken.users.entities.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {
	Role findByRole(String role);
}

