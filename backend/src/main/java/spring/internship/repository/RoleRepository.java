package spring.internship.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.internship.model.Role;

public interface RoleRepository extends JpaRepository<Role, String> {
}
