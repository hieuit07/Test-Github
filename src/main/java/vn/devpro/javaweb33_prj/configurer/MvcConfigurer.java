package vn.devpro.javaweb33_prj.configurer;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import vn.devpro.javaweb33_prj.Dto.Jw33Constant;

@Configuration
public class MvcConfigurer implements WebMvcConfigurer, Jw33Constant{
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		
		registry.addResourceHandler("/UploadFiles/**").addResourceLocations(
				"file:" + FOLDER_UPLOAD);
	}
}