package vn.devpro.javaweb33_prj.controller;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.validation.Valid;
import vn.devpro.javaweb33_prj.Dto.RoleDto;
import vn.devpro.javaweb33_prj.Dto.UserDto;
import vn.devpro.javaweb33_prj.model.Role;
import vn.devpro.javaweb33_prj.model.User;
import vn.devpro.javaweb33_prj.service.RoleService;
import vn.devpro.javaweb33_prj.service.UserService;

@Controller
@RequestMapping("/admin/user")
public class UserController {
	@Autowired
	public UserService us;
	
	@Autowired
	public RoleService rs;
	
	@GetMapping({"","/"})
	public String viewAll(final Model model) {
   	 //yêu cầu dữ lieu từ DB(Gọi service)
   	 List<User> users = us.findAll();
   	 model.addAttribute("listUsers",users);
   	 return "administrator/user/user";
    }
	 @GetMapping({"/add"})
     public String addUser(Model model) {
    	 UserDto userDto=new UserDto();
    	 List<User> users= us.findAll();
    	 List<Role> roles=rs.findAll();
    	 userDto.setCreateDate(LocalDate.now());
    	 model.addAttribute("userDto",userDto);
    	 model.addAttribute("roles", roles);
    	 model.addAttribute("listUsers",users);
    	 return "administrator/user/add";
     }
	 
	 @PostMapping("/add/save")
     public String saveNewUser(final Model model,@Valid @ModelAttribute UserDto userDto,BindingResult result,@RequestParam("roleIds") List<Integer> roleids) {
    	 if(us.existsByName(userDto.getUsername())) {
    		 result.rejectValue("username", null,"the username is already used");
    	 }
    	 if(userDto.getPassword() == null || userDto.getPassword().isBlank()) {
			 result.rejectValue("username", null,"Tên đăng nhập ko đc để trống");
    	 }
    	 if(userDto.getPassword() == null || userDto.getPassword().isBlank()) {
			 result.rejectValue("password", "error.userDto","Mật khẩu ko đc để trống");
    	 }
         if(roleids == null) {
        	 result.rejectValue("roles", null,"Quyền ko được để trống");
         }
    	 String regexp="^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[!@#$%^&*()_+=-]).{6,}$";
		 if(!userDto.getPassword().matches(regexp)) {
			 result.rejectValue("password", "error.userDto","Mật khẩu phải có chữ hoa, chữ thường, chữ số, ký tự đặc biệt và tối thiểu 6 ký tự");
		 }
    	 if(userDto.getCreateDate() == null) {
    		 result.rejectValue("createDate", null,"the create date is not chosen");
    	 }
    	 if(userDto.getCreateById() ==null || userDto.getCreateById() == 0) {
    		 result.rejectValue("createById", null,"the user create User is not chosen");
    	 }
    	 if(userDto.getFirstname() == null || userDto.getFirstname().isBlank()) {
    		 result.rejectValue("firstname", null,"họ không được để trống");
    	 }
    	 if(userDto.getLastname() == null || userDto.getLastname().isBlank()){
    		 result.rejectValue("lastname", null,"tên không được để trống");
    	 }
    	 if(userDto.getEmail() == null || userDto.getEmail().isBlank()){
    		 result.rejectValue("email", null,"email không được để trống");
    	 }
    	 if(userDto.getMobile() == null || userDto.getMobile().isBlank()) {
    		 result.rejectValue("mobile", null,"sdt không được để trống");
    	 }
//    	 for (Integer id : roleids) {
//             Role role = rs.findById(id);
//             RoleDto roleDto = new RoleDto();
//        	 roleDto.setName(role.getName());
//        	 roleDto.setCreateById(role.getCreateBy().getId());
//        	 roleDto.setUpdateById(role.getUpdateBy().getId());
//    	 	 roleDto.setDescription(role.getDescription());
//    	 	 roleDto.setCreateDate(role.getCreateDate());
//    	 	 roleDto.setStatus(role.getStatus() != null ? role.getStatus() : Boolean.TRUE);
//             userDto.addRelationalUserRole(roleDto);
//         }
    	 if(result.hasErrors()) {
        	 List<User> users= us.findAll();
        	 userDto.setCreateDate(LocalDate.now());
        	 model.addAttribute("userDto",userDto);
        	 model.addAttribute("listUsers",users);
        	 return "administrator/user/add";
    	 }
    	
//    	 userDto.setUpdateDate(null);
    	 try {
    		 us.insert(userDto,roleids);
    	 }catch(Exception e){
    		 e.printStackTrace();
    		 List<User> users= us.findAll();
        	 userDto.setCreateDate(LocalDate.now());
        	 model.addAttribute("userDto",userDto);
        	 model.addAttribute("listUsers",users);
        	 return "administrator/user/add";
    	 }
    	 return "redirect:/admin/user";
     }
	 
	 @GetMapping("/edit")
     public String editCategory(final Model model,@RequestParam int id) {
    	 User user =us.findById(id);
    	 List<Role> roles=rs.findAll();
    	 if(user == null) {
    		 return "redirect:/admin/user";
    	 }
    	 UserDto userDto = new UserDto();
    	 userDto.setUsername(user.getUsername());
         
    	 if(user.getCreateBy() != null) {
    		 userDto.setCreateById(user.getCreateBy().getId());
    	 }
    	 
    	 if(user.getUpdateBy() != null) {
    		 userDto.setUpdateById(user.getUpdateBy().getId());
    	 }
    	 userDto.setAddress(user.getAddress());
	 	 userDto.setFirstname(user.getFirstname());
	 	 userDto.setLastname(user.getLastname());
	 	 userDto.setEmail(user.getEmail());
	 	 userDto.setMobile(user.getMobile());
	 	 userDto.setDescription(user.getDescription());
	 	 userDto.setPassword(user.getPassword());
	 	 userDto.setRoles(user.getRoles());
	 	 if(user.getCreateDate() != null) {
		 	 userDto.setCreateDate(user.getCreateDate());
	 	 }
	 	 userDto.setStatus(user.getStatus() != null ? user.getStatus() : Boolean.TRUE);
    	 model.addAttribute("userDto",userDto);
    	 model.addAttribute("user", user);
    	 List<User> users=us.findAll();
    	 model.addAttribute("roles", roles);
    	 model.addAttribute("listUsers", users);
    	 return "administrator/user/editUser";
     }
	 
	 @PostMapping("/edit/save")
     public String saveEditCategory(final Model model,@RequestParam("id") Integer id,@Valid @ModelAttribute UserDto userDto,BindingResult result) {
		 User user =us.findById(id);
    	 if(user == null) {
    		 return "redirect:/admin/user";
    	 }
    	 if(userDto.getFirstname() == null || userDto.getFirstname().isBlank()) {
    		 result.rejectValue("firstname", null,"họ không được để trống");
    	 }
    	 if(userDto.getLastname() == null || userDto.getLastname().isBlank()){
    		 result.rejectValue("lastname", null,"tên không được để trống");
    	 }
    	 if(userDto.getEmail() == null || userDto.getEmail().isBlank()){
    		 result.rejectValue("email", null,"email không được để trống");
    	 }
    	 if(userDto.getMobile() == null || userDto.getMobile().isBlank()) {
    		 result.rejectValue("mobile", null,"sdt không được để trống");
    	 }
    	 if(!userDto.getUsername().equalsIgnoreCase(user.getUsername()) && us.existsByName(userDto.getUsername())) {
    		 result.rejectValue("username", null,"the name is already used");
    	 }
    	 if(userDto.getUpdateDate()==null) {
    		 result.rejectValue("updateDate", null,"the update date is not chosen");
    	 }
    	 
    	 
    	 if(userDto.getUpdateById()==null || userDto.getUpdateById() == 0) {
    		 result.rejectValue("updateById", null,"the user update is not chosen");
    	 }
    	 if(result.hasErrors()) {
    		 List<User> users= us.findAll();
    		 model.addAttribute("userDto",userDto);
    		 model.addAttribute("user", user);
    		 model.addAttribute("listUsers", users);
    		 return "administrator/user/editUser";
    	 }
    	 
    	 try {
    		 us.update(id,userDto);
    	 }catch(Exception e) {
    		 e.printStackTrace();
    		 List<User> users= us.findAll();
    		 model.addAttribute("userDto",userDto);
    		 model.addAttribute("listUsers", users);
    		 model.addAttribute("saveErrror", true);
    		 return "administrator/user/editUser";
    	 }
    	 return "redirect:/admin/user";
    }
}
