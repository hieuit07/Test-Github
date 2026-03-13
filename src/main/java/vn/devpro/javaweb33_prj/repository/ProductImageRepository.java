package vn.devpro.javaweb33_prj.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import vn.devpro.javaweb33_prj.model.ProductImage;

public interface ProductImageRepository extends JpaRepository<ProductImage, Integer>,JpaSpecificationExecutor<ProductImage>{
	List<ProductImage> findAllByProductId(Integer productId);

}
