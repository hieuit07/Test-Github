package vn.devpro.javaweb33_prj.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletRequest;
import vn.devpro.javaweb33_prj.model.SaleOrder;
import vn.devpro.javaweb33_prj.service.OrderStatusService;
import vn.devpro.javaweb33_prj.service.SaleOrderService;

@Controller
@RequestMapping("/admin/order")
public class SaleOrderController {
   @Autowired
   private OrderStatusService os;
   
   @Autowired
   private SaleOrderService osv;
   
   @GetMapping("")
   public String Home(Model model,HttpServletRequest request,@RequestParam(defaultValue = "0") int page,
		   @RequestParam(defaultValue = "5") int size,@RequestParam(defaultValue = "createDate") String column,
		   @RequestParam(defaultValue = "desc") String direction,@RequestParam(required = false) String keyword,@RequestParam(required = false) Integer orderStatusId,
		   @RequestParam(required = false) String status,@RequestParam(required = false) LocalDate fromDate,@RequestParam(required = false) LocalDate toDate) {
	      Boolean statusBool =null;
		  if("true".equalsIgnoreCase(status)) {
			  statusBool=Boolean.TRUE;
		  }
		  if("false".equalsIgnoreCase(status)) {
			  statusBool=Boolean.FALSE;
		  }
		  if(fromDate != null && toDate != null && fromDate.compareTo(toDate) > 0) {
			  LocalDate d = fromDate;
			  fromDate= toDate;
			  toDate=d;
		  }
		  LocalDateTime fromInclusive = null;
	      LocalDateTime toInclusive= null;
		  if(toDate != null) {
			  toInclusive= toDate.atTime(LocalTime.MAX);
		  }
		  if(fromDate != null) {
			  fromInclusive= fromDate.atStartOfDay();
		  }
		  Sort.Direction dir= direction.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
		  PageRequest pageable= PageRequest.of(page, size,Sort.by(dir,column));
		  Page<SaleOrder> ordersPage = osv.search(
			        keyword,
			        orderStatusId == null ? 0 : orderStatusId,
			        statusBool,
			        fromInclusive,
			        toInclusive,
			        pageable);

			model.addAttribute("orders", ordersPage.getContent());
			model.addAttribute("ordersPage", ordersPage);

			model.addAttribute("currentPage", page);
			model.addAttribute("pageSize", size);
			model.addAttribute("column", column);
			model.addAttribute("direction", direction);
			model.addAttribute("orderStatusId", orderStatusId);
			model.addAttribute("keyword", keyword);
			model.addAttribute("fromDate", fromDate);
			model.addAttribute("toDate", toDate);
			model.addAttribute("status", status);

			model.addAttribute("orderStatuses", os.findAll());

			model.addAttribute("nextDir", "asc".equalsIgnoreCase(direction) ? "desc" : "asc");
			model.addAttribute("requestURI", request.getRequestURI()); // Lay URL hien tai
			return "administrator/order/order";
   }
}
