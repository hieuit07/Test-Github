package vn.devpro.javaweb33_prj.controller;

import java.lang.ProcessBuilder.Redirect;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import vn.devpro.javaweb33_prj.Dto.UserDto;
import vn.devpro.javaweb33_prj.model.Role;
import vn.devpro.javaweb33_prj.model.User;
import vn.devpro.javaweb33_prj.service.RoleService;
import vn.devpro.javaweb33_prj.service.UserService;

@Controller
public class LoginController {
   @GetMapping("/login")
   public String loginPage() {
	   return "login";
   }
   
   @GetMapping("/signup")
   public String signAccount(final Model model) {
	   UserDto userDto= new UserDto();
	   model.addAttribute("userDto",userDto);
	   return "signup";
   }
   @Autowired
   private RoleService roleSer;
   
   @Autowired
   private UserService userSer;
   
   @RequestMapping(value = "/register", method = RequestMethod.POST)
   public String register(@ModelAttribute UserDto userDto) {
	   User user= new User();
	   user.setId(null);
	   user.setUsername(userDto.getUsername());
	   user.setPassword(new BCryptPasswordEncoder(4).encode(userDto.getPassword()));
	   user.setEmail(userDto.getEmail());
	   user.setMobile(userDto.getMobile());
	   Role role = roleSer.findByName("CUSTOMER");
	   user.addRelationalUserRole(role);
	   userSer.create(user);
	   return "redirect:/login";
   }
}
