package vn.devpro.javaweb33_prj.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import vn.devpro.javaweb33_prj.model.Category;
import vn.devpro.javaweb33_prj.model.Role;

public interface RoleRepository extends JpaRepository<Role, Integer>{
	public Boolean existsByName(String name);
	
	Optional<Role> findById(Integer id);
	public Role findByName(String name);
}
