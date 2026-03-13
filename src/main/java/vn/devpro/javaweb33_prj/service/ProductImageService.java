package vn.devpro.javaweb33_prj.service;

import java.util.List;

import org.springframework.stereotype.Service;

import vn.devpro.javaweb33_prj.model.ProductImage;
import vn.devpro.javaweb33_prj.repository.ProductImageRepository;

@Service
public class ProductImageService {
  private final ProductImageRepository pir;

  public ProductImageService(ProductImageRepository pir) {
	super();
	this.pir = pir;
  }
  public List<ProductImage> findAllByProductId(Integer productId){
	  return pir.findAllByProductId(productId);
  }
}
