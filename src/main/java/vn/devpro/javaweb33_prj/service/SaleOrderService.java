package vn.devpro.javaweb33_prj.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import vn.devpro.javaweb33_prj.model.OrderStatus;
import vn.devpro.javaweb33_prj.model.SaleOrder;
import vn.devpro.javaweb33_prj.repository.SaleOrderRepository;

@Service
public class SaleOrderService {
  private final SaleOrderRepository sRepo;
  
  
  public SaleOrderService(SaleOrderRepository sRepo) {
	super();
	this.sRepo = sRepo;
}
  public List<SaleOrder> findAll(){
	  return sRepo.findAll();
  }
  public SaleOrder findById(Integer id) {
	  return sRepo.findById(id).orElse(null);
  }
  
  public SaleOrder insert(SaleOrder saleOrder) {
	  return sRepo.save(saleOrder);
  }
  public Page<SaleOrder> findAll(int page,int size,String column,String direction){
	  Sort sort= direction.equalsIgnoreCase("desc") ? Sort.by(column).descending() : Sort.by(column).ascending();
	  Pageable pageable= PageRequest.of(page, size, sort);
	  return sRepo.findAll(pageable);
  }
  public Page<SaleOrder> search(String keyword,Integer orderStatusId,Boolean status,LocalDateTime fromDate,
		  LocalDateTime toDate,Pageable pageable){
	  Specification<SaleOrder> spec= Specification.where(null);
	  if(keyword != null && !keyword.trim().isEmpty()) {
		  String kw="%" +keyword.trim().toLowerCase() + "%";
		  spec=spec.and((root,q,cb) -> {
			  List<Predicate> ors = new ArrayList<>(); // Danh sach ket hop dieu kien tim kiem
		        ors.add(cb.like(cb.lower(root.get("customerName")), kw));
		        ors.add(cb.like(cb.lower(root.get("description")), kw));
		        ors.add(cb.like(cb.lower(root.get("customerMobile")), kw));
		        ors.add(cb.like(cb.lower(root.get("customerEmail")), kw));
		        ors.add(cb.like(cb.lower(root.get("customerAddress")), kw));
		        Join<SaleOrder, OrderStatus> os = root.join("orderStatus", JoinType.LEFT);
		        ors.add(cb.like(cb.lower(os.get("name")), kw));
		        return cb.or(ors.toArray(new Predicate[0]));
		  });
	  }
	  if(orderStatusId != null && orderStatusId != 0) {
		  spec= spec.and((root,q,cb) -> {
			  Join<SaleOrder, OrderStatus> os=root.join("orderStatus", JoinType.INNER);
			  return cb.equal(os.get("id"), orderStatusId);
		  });
	  }
	// Status
	  if (status != null) {
	      spec = spec.and((root, q, cb) -> cb.equal(root.get("status"), status));
	  }

	  if (fromDate != null) { // Lọc từ date
	      // Nếu có giờ thì dùng LocalDate và LocalDateTime
	      spec = spec.and((root, q, cb) -> cb.greaterThanOrEqualTo(
	              root.get("createDate"), fromDate));
	  }

	  if (toDate != null) { // đến date
	      spec = spec.and((root, q, cb) -> cb.lessThanOrEqualTo(
	              root.get("createDate"), toDate));
	  }

	  return sRepo.findAll(spec, pageable);
  }
}
