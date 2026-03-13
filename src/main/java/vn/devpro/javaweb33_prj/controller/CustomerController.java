package vn.devpro.javaweb33_prj.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpSession;
import vn.devpro.javaweb33_prj.Dto.Cart;
import vn.devpro.javaweb33_prj.Dto.CartItem;
import vn.devpro.javaweb33_prj.model.OrderStatus;
import vn.devpro.javaweb33_prj.model.Product;
import vn.devpro.javaweb33_prj.model.ProductImage;
import vn.devpro.javaweb33_prj.model.SaleOrder;
import vn.devpro.javaweb33_prj.model.SaleOrderProduct;
import vn.devpro.javaweb33_prj.model.User;
import vn.devpro.javaweb33_prj.service.CategoryService;
import vn.devpro.javaweb33_prj.service.OrderStatusService;
import vn.devpro.javaweb33_prj.service.ProductImageService;
import vn.devpro.javaweb33_prj.service.ProductService;
import vn.devpro.javaweb33_prj.service.SaleOrderService;
import vn.devpro.javaweb33_prj.service.UserService;

@Controller
public class CustomerController extends BaseController{
	  @Autowired
	  private ProductService ps;
	  
	  @Autowired
	  private UserService us;
	  @Autowired 
	  private ProductImageService pis;
	  @Autowired
	  private CategoryService cs;
	  
	  @Autowired
	  private OrderStatusService os;
	  @Autowired
	  private SaleOrderService ss;
	  @GetMapping("/hello")
	  @ResponseBody
	  public String hello() {
	      return "Hi";
	  }
    @GetMapping("/index")
    public String home(Model model,@RequestParam(defaultValue = "0") Integer page,@RequestParam(defaultValue = "5") int size, 
    		@RequestParam(defaultValue = "createDate") String column,@RequestParam(defaultValue = "desc") String direction,
    		@RequestParam(required = false) String keyword) {
    	 Sort.Direction dir= direction.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
    	 PageRequest pageable= PageRequest.of(page, size,Sort.by(dir,column));
    	 Page<Product> productPage= ps.searchHome(keyword,pageable);
    	 model.addAttribute("title", "Trang khách hàng");
    	 model.addAttribute("products", productPage.getContent());
    	 model.addAttribute("productPage", productPage);
    	 model.addAttribute("keyword",keyword);
    	 model.addAttribute("size", size);
    	 model.addAttribute("column", column);
    	 model.addAttribute("page", page);
    	 model.addAttribute("direction", direction);
    	 return "customer/index";
    }
    @GetMapping("/product")
    public String productDetail(Model model,@RequestParam Integer id) {
    	Product product= ps.findById(id);
    	if(product == null) {
    		return "redirect:/index";
    	}
    	List<ProductImage> productImages= pis.findAllByProductId(id);
    	model.addAttribute("productImages", productImages);
    	model.addAttribute("product", product);
    	return "customer/product";
    }
    @PostMapping("/cart/add")
    @ResponseBody
    public Map<String, Object> addToCart(@RequestParam Integer productId,@RequestParam(defaultValue = "1") Integer addQuantity,@RequestParam String name,
    		HttpSession session){
    	Cart cart=getCart(session);
    	Product p= ps.findById(productId);
    	int index= cart.findById(productId);
    	if(index == -1) {
    		CartItem Item= new CartItem(p.getId(),p.getName(),addQuantity,p.getSaleprice().doubleValue() > 0 ? p.getSaleprice() : p.getPrice(),p.getAvatar());
    		cart.getItems().add(Item);
    	}else {
    		int oldQantity= cart.getItems().get(index).getQuantity();
    		cart.getItems().get(index).setQuantity(oldQantity + addQuantity);
    	}
    	Map<String, Object> res= new HashMap<String, Object>();
    	res.put("success", true);
    	res.put("totalProducts", cart.getTotalProducts());
    	res.put("totalCartPrice", cart.getTotalCartPrice());
    	return res;
    }
    
    @GetMapping("/cart")
    public String cartView(Model model,HttpSession session) {
    	Cart cart= getCart(session);
    	BigDecimal totalCartPrice = BigDecimal.ZERO;
    	String message= "Your cart is empty";
    	if(cart.getTotalProducts() >0) {
    		totalCartPrice=cart.getTotalCartPrice();
    		message= "Your cart has "+ cart.getTotalProducts() +" items";
    	}
    	model.addAttribute("totalCartPrice", totalCartPrice);
    	model.addAttribute("message", message);
    	model.addAttribute("cart", cart);
    	User loginedUser = us.findById(3);
    	model.addAttribute("loginedUser",loginedUser);
    	return "customer/cart";
    }
    
    @PostMapping("/cart/update-quantity")
    @ResponseBody
    public Map<String, Object> updateQuantity(@RequestParam Integer productId, @RequestParam Integer quantity,HttpSession session){
    	Map<String, Object> res = new HashMap<String, Object>();
    	Cart cart= getCart(session);
    	if(cart == null) {
    		res.put("success", false);
    		res.put("message", "cart is null");
    		return res;
    	}
    	int index= cart.findById(productId);
    	if(index == -1) {
    		res.put("success", false);
    		res.put("message", "product not found in cart");
    		return res;
    	}
    	cart.getItems().get(index).setQuantity(quantity);
    	res.put("success", true);
    	res.put("productId", productId);
    	res.put("totalProducts", cart.getTotalProducts());
    	res.put("totalCartPrice", cart.getTotalCartPrice());
    	res.put("totalPrice", cart.getItems().get(index).getTotalPrice());
    	return res;
    }
    @PostMapping("/cart/checkout")
    @ResponseBody
    public Map<String,Object> checkout(@RequestParam String name,@RequestParam String email,@RequestParam String mobile,@RequestParam String address,
    		HttpSession session){
    	Map<String,Object> res= new HashMap<String, Object>();
    	if(name== null || name.trim().isEmpty()) {
    		res.put("success", false);
    		res.put("message", "Bạn chưa nhập tên");
    		return res;
    	}
    	if(mobile == null || mobile.trim().length() < 10) {
    		res.put("success", false);
    		res.put("message", "Bạn chưa nhập đúng số điện thoại");
    		return res;
    	}
    	Cart cart= getCart(session);
    	if(cart == null) {
    		res.put("success", false);
    		res.put("message", "Giỏ hàng rỗng ,không thể đặt");
    		return res;
    	}
    	if(cart.getItems() == null || cart.getItems().size() <= 0) {
    		res.put("success", false);
    		res.put("message", "Giỏ hàng rỗng ,không thể đặt");
    		return res;
    	}
    	SaleOrder saleOrder = new SaleOrder();
    	String code= mobile+ "_"+ new Date().getTime();
    	saleOrder.setId(null);
    	saleOrder.setCode(code);
    	saleOrder.setCreateDate(LocalDate.now());
    	saleOrder.setCustomerName(name);
    	saleOrder.setCustomerMobile(mobile);
    	saleOrder.setCustomerAddress(address);
    	saleOrder.setCustomerEmail(email);
    	saleOrder.setStatus(Boolean.TRUE);
    	saleOrder.setTotal(cart.getTotalCartPrice());
    	
    	OrderStatus orderStatus = os.findByName("Chờ xử lý");
    	if(orderStatus == null) {
    		res.put("success", false);
    		res.put("message", "Co Loi Khi tao don hang");
    		return res;
    	}
    	saleOrder.setOrderstatus(orderStatus);
    	
    	User user = loginUsered();
    	if(user.getUsername() == null || user.getUsername().trim().isEmpty()) {
    		user = us.findByUsername("customer");
    	}
    	saleOrder.setUserCreate(user);
    	for(CartItem cartItem : cart.getItems()) {
    		SaleOrderProduct product= new SaleOrderProduct();
    		product.setId(null);
    		product.setName(cartItem.getName());
    		product.setPrice(cartItem.getPrice());
    		product.setQuantity(cartItem.getQuantity());
    		product.setCreateDate(LocalDate.now());
    		product.setStatus(Boolean.TRUE);
    		Product dbProduct=ps.findById(cartItem.getProductId());
    		if(dbProduct == null) {
    			res.put("success", false);
        		res.put("message", "Co Loi Khi tao don hang");
        		return res;
    		}
    		product.setProduct(dbProduct);
    		product.setSaleOrder(saleOrder);
    		saleOrder.addRelationalSaleOrderProduct(product);
    	}
    	ss.insert(saleOrder);
    	
    	cart= new Cart();
    	session.setAttribute("CART", cart);
    	
    	res.put("success", true);
		res.put("message", "Ban Da Dat Hang Thanh Cong");
		return res;
    	
    }
}
