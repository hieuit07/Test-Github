package vn.devpro.javaweb33_prj.service;

import java.util.List;

import org.springframework.stereotype.Service;

import vn.devpro.javaweb33_prj.model.OrderStatus;
import vn.devpro.javaweb33_prj.repository.OrderStatusRepository;

@Service
public class OrderStatusService {
   private final OrderStatusRepository ors;
   
   public OrderStatusService(OrderStatusRepository ors) {
	super();
	this.ors = ors;
}  
   public List<OrderStatus> findAll(){
	   return ors.findAll();
   }

   public OrderStatus findByName(String name) {
	   return ors.findByName(name);
   }
}
