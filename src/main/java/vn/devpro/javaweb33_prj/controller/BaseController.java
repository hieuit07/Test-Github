package vn.devpro.javaweb33_prj.controller;

import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpSession;
import vn.devpro.javaweb33_prj.Dto.Cart;
import vn.devpro.javaweb33_prj.model.User;

@Controller
public class BaseController {
	
    @ModelAttribute("title")
    public String title() {
    	return "Devpro javaWeb33 Application";
    }
    public Cart getCart(HttpSession session) {
    	Cart cart= (Cart) session.getAttribute("CART");
    	if(cart == null) {
    		cart= new Cart();
    		session.setAttribute("CART", cart);
    	}
    	return cart;
    }
    @ModelAttribute("loginedUser")
    public User getLoginedUser() {
    	Object loginedUser= SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    	if(loginedUser != null && loginedUser instanceof UserDetails) {
    		User user = (User)loginedUser;
    		return user;
    	}
    	return new User();
    }
    @ModelAttribute("isLogined")
    public boolean isLogined() {
    	Object loginedUser = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    	if(loginedUser != null && loginedUser instanceof UserDetails) {
    		return true;
    	}
    	return false;
    }
    @ModelAttribute("totalProducts")
    public Integer totalProducts(HttpSession session) {
    	Cart cart = getCart(session);
    	if(cart== null) {
    		return 0;
    	}
    	return cart.getTotalProducts();
    }
    @ModelAttribute("loginUsered")
    public User loginUsered() {
    	return new User();
    }
}
