package vn.devpro.javaweb33_prj.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import vn.devpro.javaweb33_prj.model.Category;
import vn.devpro.javaweb33_prj.model.Product;

public interface ProductRepository extends JpaRepository<Product, Integer>,JpaSpecificationExecutor<Product>{
    public Boolean existsByName(String name);
	
	Optional<Product> findById(Integer id);
    Page<Product> findByStatusTrue(Pageable pageable);
    Page<Product> findByNameContainingIgnoreCase(String keyword,Pageable pageable);
    
}
