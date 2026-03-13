package vn.devpro.javaweb33_prj.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import vn.devpro.javaweb33_prj.model.SaleOrder;

public interface SaleOrderRepository extends JpaRepository<SaleOrder, Integer>,JpaSpecificationExecutor<SaleOrder>{
   Optional<SaleOrder> findById(Integer id);
   public List<SaleOrder> findAll();
}
