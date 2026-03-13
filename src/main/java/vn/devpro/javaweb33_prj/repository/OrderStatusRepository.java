package vn.devpro.javaweb33_prj.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import vn.devpro.javaweb33_prj.model.OrderStatus;
import vn.devpro.javaweb33_prj.model.SaleOrder;

public interface OrderStatusRepository extends JpaRepository<OrderStatus, Integer>{
    public OrderStatus findByName(String name);
    public List<OrderStatus> findAll();
}
