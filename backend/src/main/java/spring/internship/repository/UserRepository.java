package spring.internship.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.internship.model.User;

public interface UserRepository extends JpaRepository<User, String> {
}
