package vn.devpro.javaweb33_prj.controller;

import java.time.LocalDate;
import java.util.List;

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
@RequestMapping("/admin/role")
public class RoleController {
	@Autowired
	public RoleService rs;
	
	@Autowired
	public UserService us;
	
	@GetMapping({"","/"})
	public String viewAll(final Model model) {
   	 //yêu cầu dữ lieu từ DB(Gọi service)
   	 List<Role> roles = rs.findAll();
   	 model.addAttribute("listRoles",roles);
   	 model.addAttribute("roleDto", roles);
   	 return "administrator/role/role";
    }
	
	 @GetMapping({"/add"})
     public String addRole(Model model) {
    	 RoleDto roleDto=new RoleDto();
    	 List<Role> roles = rs.findAll();
    	 List<User> users=us.findAll();
    	 roleDto.setCreateDate(LocalDate.now());
       	 model.addAttribute("roleDto", roleDto);
       	 model.addAttribute("listUsers", users);
       	 return "administrator/role/addRole";
     }
	 
	 @PostMapping("/add/save")
     public String saveNewRole(final Model model,@Valid @ModelAttribute RoleDto roleDto,BindingResult result) {
    	 if(rs.existsByName(roleDto.getName())) {
    		 result.rejectValue("name", null,"the name is already used");
    	 }
    	 
    	 if(roleDto.getCreateById() ==null || roleDto.getCreateById() == 0) {
    		 result.rejectValue("createById", null,"the user create category is not chosen");
    	 }
    	 if(result.hasErrors()) {
        	 List<User> users= us.findAll();
        	 roleDto.setCreateDate(LocalDate.now());
        	 model.addAttribute("roleDto",roleDto);
        	 model.addAttribute("listUsers",users);
        	 return "administrator/role/addRole";
    	 }
    	
    	 roleDto.setUpdateDate(null);
    	 try {
    		 rs.insert(roleDto);
    	 }catch(Exception e){
    		 e.printStackTrace();
    		 List<User> users= us.findAll();
    		 roleDto.setCreateDate(LocalDate.now());
        	 model.addAttribute("roleDto",roleDto);
        	 model.addAttribute("listUsers",users);
        	 return "administrator/role/addRole";
    	 }
    	 return "redirect:/admin/role";
     }
	 
	 @GetMapping("/edit")
     public String editRole(final Model model,@RequestParam int id) {
    	 Role role =rs.findById(id);
    	 if(role == null) {
    		 return "redirect:/admin/role";
    	 }
    	 RoleDto roleDto = new RoleDto();
    	 roleDto.setName(role.getName());
         
    	 if(role.getCreateBy() != null) {
    		 roleDto.setCreateById(role.getCreateBy().getId());
    	 }
    	 
    	 if(role.getUpdateBy() != null) {
    		 roleDto.setUpdateById(role.getUpdateBy().getId());
    	 }
	 	 roleDto.setDescription(role.getDescription());
	 	 if(role.getCreateDate() != null) {
		 	 roleDto.setCreateDate(role.getCreateDate());
	 	 }
	 	 roleDto.setStatus(role.getStatus() != null ? role.getStatus() : Boolean.TRUE);
    	 model.addAttribute("roleDto",roleDto);
    	 model.addAttribute("role",role );
    	 List<User> users=us.findAll();
    	 model.addAttribute("listUsers",users);
    	 return "administrator/role/editRole";
     }
	 
	 @PostMapping("/edit/save")
     public String saveEditRole(final Model model,@RequestParam("id") Integer id,@Valid @ModelAttribute RoleDto roleDto,BindingResult result) {
		 Role role =rs.findById(id);
    	 if(role == null) {
    		 return "redirect:/admin/role";
    	 }
    	 if(!roleDto.getName().equalsIgnoreCase(role.getName()) && rs.existsByName(roleDto.getName())) {
    		 result.rejectValue("name", null,"the name is already used");
    	 }
    	 if(roleDto.getUpdateDate()==null) {
    		 result.rejectValue("updateDate", null,"the update date is not chosen");
    	 }
    	 
    	 
    	 if(roleDto.getUpdateById()==null || roleDto.getUpdateById() == 0) {
    		 result.rejectValue("updateById", null,"the user update is not chosen");
    	 }
    	 if(result.hasErrors()) {
    		 List<User> users= us.findAll();
    		 model.addAttribute("roleDto",roleDto);
    		 model.addAttribute("role", role);
    		 model.addAttribute("listUsers", users);
    		 return "administrator/role/editRole";
    	 }
    	 
    	 try {
    		 rs.update(id,roleDto);
    	 }catch(Exception e) {
    		 e.printStackTrace();
    		 List<User> users= us.findAll();
    		 model.addAttribute("roleDto",roleDto);
    		 model.addAttribute("listUsers", users);
    		 model.addAttribute("role", role);
    		 model.addAttribute("saveErrror", true);
    		 return "administrator/role/editRole";
    	 }
    	 return "redirect:/admin/role";
    }
	 
}
