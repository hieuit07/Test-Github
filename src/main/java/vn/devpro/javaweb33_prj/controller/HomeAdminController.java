package vn.devpro.javaweb33_prj.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/home")
public class HomeAdminController extends BaseController {
	
   @GetMapping({"","/"})
   public String home() {
	   return "administrator/index";
   }
   
}
