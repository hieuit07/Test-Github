package vn.devpro.javaweb33_prj.service;

import org.springframework.data.domain.Pageable;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import vn.devpro.javaweb33_prj.Dto.Jw33Constant;
import vn.devpro.javaweb33_prj.Dto.ProductDto;
import vn.devpro.javaweb33_prj.model.Category;
import vn.devpro.javaweb33_prj.model.Product;
import vn.devpro.javaweb33_prj.model.ProductImage;
import vn.devpro.javaweb33_prj.model.User;
import vn.devpro.javaweb33_prj.repository.CategoryRepository;
import vn.devpro.javaweb33_prj.repository.ProductImageRepository;
import vn.devpro.javaweb33_prj.repository.ProductRepository;
import vn.devpro.javaweb33_prj.repository.UserRepository;

@Service
public class ProductService implements Jw33Constant{
   private final ProductRepository prp;
   private final CategoryRepository crp;
   private final UserRepository urp;
   private final ProductImageRepository pirp;
   public ProductService(ProductRepository prp, CategoryRepository crp, UserRepository urp,ProductImageRepository pirp) {
	this.prp = prp;
	this.crp = crp;
	this.urp = urp;
	this.pirp=pirp;
}

   
   public Product findById(Integer id) {
	   return prp.findById(id).orElse(null);
   }
   public List<Product> findAll(){
	  return prp.findAll();
   }
   public Boolean existsByName(String name) {
	   return prp.existsByName(name);
   }
   public Boolean isExistFile(MultipartFile file) {
	   if(file != null && file.getOriginalFilename() != null && file.getOriginalFilename().length() >0) {
		   return Boolean.TRUE;
	   }
	   return Boolean.FALSE;
   }
   public Boolean isExistFiles(MultipartFile[] files) {
	   if(files != null && files.length >0) {
		   return Boolean.TRUE;
		   
	   }
	   return Boolean.FALSE;
   }
   public Boolean existsByNameExceptId(String name,Integer id) {
	   List<Product> products= prp.findAll();
	   for(Product product : products) {
		   if(product.getId() != id && product.getName().trim().equalsIgnoreCase(name.trim())) {
			   return true;
		   }
	   }
	   return false;
   }
   public Page<Product> search(
		   String keyword,
		   Integer categoryId,
		   Boolean status,
		   BigDecimal fromPrice,
		   BigDecimal toPrice,
		   LocalDateTime fromDate,
		   LocalDateTime toDate,
		   Pageable pageable){
	   Specification<Product> spec= Specification.where(null);
	   if(keyword != null && !keyword.trim().isEmpty()) {
		   String kw = "%" + keyword.trim().toLowerCase() + "%";
		   spec = spec.and((root, q, cb) -> {
			   q.distinct(true);
			   List<jakarta.persistence.criteria.Predicate> ors = new ArrayList<>();
			   ors.add(cb.like(cb.lower(root.get("name")), kw));
			   ors.add(cb.like(cb.lower(root.get("shortDescription")), kw));
			   ors.add(cb.like(cb.lower(root.get("detailDescription")), kw));
			   ors.add(cb.like(cb.lower(root.get("seo")), kw));
			   Join<Product, Category> cat = root.join("category", JoinType.LEFT);
			   ors.add(cb.like(cb.lower(cat.get("name")), kw));
			   return cb.or(ors.toArray(new jakarta.persistence.criteria.Predicate[0]));
		   });
	   }
	   if (categoryId != null && categoryId != 0) {
		    spec = spec.and((root, q, cb) -> {
		        return cb.equal(root.get("category").get("id"), categoryId);
		    });
		}
		// ========== Status ==========
		if (status != null) {
		    spec = spec.and((root, q, cb) ->
		        cb.equal(root.get("status"), status)
		    );
		}
		// ========== Price range ==========
		if (fromPrice != null) {
		    spec = spec.and((root, q, cb) ->
		        cb.greaterThanOrEqualTo(root.get("price"), fromPrice)
		    );
		}
		if (toPrice != null) {
		    spec = spec.and((root, q, cb) ->
		        cb.lessThanOrEqualTo(root.get("price"), toPrice)
		    );
		}
		// ========== Create date ==========
		if (fromDate != null) {
		    spec = spec.and((root, q, cb) ->
		        cb.greaterThanOrEqualTo(root.get("createDate"), fromDate)
		    );
		}
		if (toDate != null) {
		    spec = spec.and((root, q, cb) ->
		        cb.lessThanOrEqualTo(root.get("createDate"), toDate)
		    );
		}
		return prp.findAll(spec, pageable);
   }
   public Page<Product> searchHome(String keyword,Pageable pageable){
	   Specification<Product> spec= Specification.where(null);
	   if(keyword != null && !keyword.isEmpty()) {
		   String kw= "%" + keyword.trim().toLowerCase() + "%";
		   spec=spec.and((root,q,cb) -> cb.like(cb.lower(root.get("name")),kw));
	   }
	   return prp.findAll(spec, pageable);
   }
   public Product insert(ProductDto productDto,MultipartFile avartarFile,MultipartFile[] imageFiles) {
	   Product product = new Product();
	   product.setId(null);
	   Category category= crp.findById(productDto.getCategoryId()).orElse(null);
	   product.setCategory(category);
	   product.setName(productDto.getName());
	   product.setCreateDate(productDto.getCreateDate());
	   product.setDetailDescription(productDto.getDetailDescription());
	   product.setShortDescription(productDto.getShortDescription());
	   product.setSeo(productDto.getSeo());
	   product.setStatus(productDto.getStatus() != null ? productDto.getStatus() : Boolean.TRUE);
	   product.setIsHot(productDto.getIsHot() != null ? productDto.getIsHot() : Boolean.FALSE);
	   product.setCreateDate(productDto.getCreateDate());
	   product.setUpdateDate(productDto.getUpdateDate());
	   if(productDto.getCreateById() != null && productDto.getCreateById() != 0) {
		   User user = urp.findById(productDto.getCreateById()).orElse(null);
		   product.setCreateBy(user);
	   }else {
		   product.setCreateBy(null);
	   }
	   if(productDto.getUpdateById() != null && productDto.getUpdateById() !=0) {
		   User user=urp.findById(productDto.getUpdateById()).orElse(null);
		   product.setUpdateBy(user);
	   }else {
		   product.setUpdateBy(null);
		   
	   }
	   if(productDto.getPrice() != null) {
		   product.setPrice(productDto.getPrice());
	   }else {
		   product.setPrice(BigDecimal.ZERO);
	   }
	   
	   if(productDto.getSaleprice() != null) {
		   product.setSaleprice(productDto.getSaleprice());
	   }else {
		   product.setSaleprice(BigDecimal.ZERO);
	   }
	   
	   if(isExistFile(avartarFile)) {
		   product.setAvatar("Product/Avatar/"+ avartarFile.getOriginalFilename());
		   String path= FOLDER_UPLOAD + "Product/Avatar/"+ avartarFile.getOriginalFilename();
		   File file= new File(path);
		   try {
			   avartarFile.transferTo(file);
		   } catch (IOException e) {
			   System.out.println(e.getMessage());
		}
	   }else {
		   product.setAvatar(null);
	   }
	   
	   if(isExistFiles(imageFiles)) {
		   for(MultipartFile imageFile : imageFiles) {
			   if(isExistFile(imageFile)) {
				   String path= FOLDER_UPLOAD + "Product/Image/"+ imageFile.getOriginalFilename();
				   File file= new File(path);
				   try {
					   imageFile.transferTo(file);
				   } catch (IOException e) {
					   System.out.println(e.getMessage());
				   }
				   ProductImage productimage= new ProductImage();
				   productimage.setId(null);
				   productimage.setCreateDate(LocalDate.now());
				   productimage.setTitle(imageFile.getOriginalFilename());
				   productimage.setPath("Product/Image/"+ imageFile.getOriginalFilename());
				   productimage.setStatus(Boolean.TRUE);
				   product.addRelationalProductImage(productimage);
			   }
		   }
	   }
	   return prp.save(product);
   }
   public Product update (ProductDto productDto,Integer id,MultipartFile avatarFile,MultipartFile[] imageFiles) throws IOException{
	   Product product= prp.findById(id).orElse(null);
	   if(productDto.getCategoryId() != null && productDto.getCategoryId() != 0) {
		   Category category= crp.findById(productDto.getCategoryId()).orElse(null);
		   product.setCategory(category);
	   }else {
		   product.setCategory(null);
	   }
	   product.setName(productDto.getName());
	   product.setDetailDescription(productDto.getDetailDescription());
	   product.setShortDescription(productDto.getShortDescription());
	   product.setCreateDate(productDto.getCreateDate());
	   product.setUpdateDate(productDto.getUpdateDate());
	   if(productDto.getCreateById() != null && productDto.getCreateById() != 0) {
		   User user=urp.findById(productDto.getCreateById()).orElse(null);
		   product.setCreateBy(user);
	   }else {
		   product.setCreateBy(null);
	   }
	   if(productDto.getUpdateById() != null && productDto.getUpdateById() != 0) {
		   User user=urp.findById(productDto.getUpdateById()).orElse(null);
		   product.setUpdateBy(user);
	   }else {
		   product.setUpdateBy(null);
	   }
	   if(productDto.getPrice() != null) {
		   product.setPrice(productDto.getPrice());
	   }else {
		   product.setPrice(null);
	   }
	   if(productDto.getSaleprice() != null) {
		   product.setSaleprice(productDto.getSaleprice());
	   }else {
		   product.setSaleprice(null);
	   }
	   product.setSeo(productDto.getSeo());
	   product.setStatus(productDto.getStatus() != null ? productDto.getStatus() : Boolean.TRUE);
	   product.setIsHot(productDto.getIsHot());
	   if(isExistFile(avatarFile)) {
		   if(product.getAvatar() != null) {
			   String path= FOLDER_UPLOAD + "Product/Avatar/" + product.getAvatar();
			   File file= new File(path);
			   file.delete();
		   }
		   product.setAvatar("Product/Avatar/" + avatarFile.getOriginalFilename());
		   String path= FOLDER_UPLOAD + "product/Avatar/" + avatarFile.getOriginalFilename();
		   File file= new File(path);
		   avatarFile.transferTo(file);
	   }
	   if(isExistFiles(imageFiles)) {
		   for(MultipartFile imageFile :imageFiles) {
			   if(isExistFile(imageFile)) {
				   String path= FOLDER_UPLOAD + "Product/Image/"+ imageFile.getOriginalFilename();
				   File file= new File(path);
				   try {
					   imageFile.transferTo(file);
				   } catch (IOException e) {
					   System.out.println(e.getMessage());
				   }
				   ProductImage productimage= new ProductImage();
				   productimage.setId(null);
				   productimage.setCreateDate(LocalDate.now());
				   productimage.setTitle(imageFile.getOriginalFilename());
				   productimage.setPath("Product/Image/"+ imageFile.getOriginalFilename());
				   productimage.setStatus(Boolean.TRUE);
				   product.addRelationalProductImage(productimage);
			   }
		   }
	   }
	   return prp.save(product);
   }
   public void DeleteProduct(Integer id) {
	   Product product=findById(id);
	   if(product == null) {
		   return;
	   }
	   product.setStatus(false);
	   prp.save(product);
   }
}
