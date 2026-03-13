package vn.devpro.javaweb33_prj.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import vn.devpro.javaweb33_prj.model.User;

public interface UserRepository  extends  JpaRepository<User, Integer>{
	Boolean existsByUsername(String username);
	Optional<User> findById(Integer id);
	Optional<User> findByUsername(String username);
	Optional<User> findByUsernameAndStatus(String username,Boolean status);
}
