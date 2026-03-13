package vn.devpro.javaweb33_prj.service;

import java.util.List;

import org.springframework.stereotype.Service;

import vn.devpro.javaweb33_prj.Dto.CategoryDto;
import vn.devpro.javaweb33_prj.Dto.RoleDto;
import vn.devpro.javaweb33_prj.Dto.UserDto;
import vn.devpro.javaweb33_prj.model.Category;
import vn.devpro.javaweb33_prj.model.Role;
import vn.devpro.javaweb33_prj.model.User;
import vn.devpro.javaweb33_prj.repository.RoleRepository;
import vn.devpro.javaweb33_prj.repository.UserRepository;

@Service
public class RoleService {
	  private final RoleRepository rrp;
	  private final UserRepository urp;
	  public RoleService(RoleRepository rrp,UserRepository urp) {
		this.rrp = rrp;
		this.urp= urp;
	  }
	  public List<Role> findAll() {
			return rrp.findAll();
	  }
	  public Boolean existsByName(String name) {
		  return rrp.existsByName(name);
	   }
	   public Role findById(Integer id) {
		  return rrp.findById(id).get();
	}
	   public Role findByName(String name) {
		   return rrp.findByName(name);
	   }
	   public Role insert(RoleDto roleDto) {
			
			Role role = new Role();
			role.setId(null);

			role.setName(roleDto.getName());
			role.setDescription(roleDto.getDescription());
			role.setStatus(roleDto.getStatus() != null ? roleDto.getStatus() : Boolean.TRUE);

			// Ngày: nếu muốn tự set tại DB/Entity thì dùng @PrePersist/@PreUpdate; tạm thời
			// xử lý đơn giản
			role.setCreateDate(roleDto.getCreateDate());
			role.setUpdateDate(roleDto.getUpdateDate());
	        if(roleDto.getCreateById() != null && roleDto.getCreateById() != 0) {
	        	User creator =urp.getReferenceById(roleDto.getCreateById());
	        	role.setCreateBy(creator);
	        }else {
	        	role.setCreateBy(null);
	        }
			
			return rrp.save(role);
		}
	   
	   public Role update(Integer id,RoleDto roleDto) {
		   Role role = findById(id);
           
		   role.setName(roleDto.getName());
		   role.setDescription(roleDto.getDescription());
		   role.setUpdateDate(roleDto.getUpdateDate());
		   if(roleDto.getCreateById() != null && roleDto.getCreateById() != 0) {
			   role.setCreateBy(urp.getReferenceById(roleDto.getCreateById()));
		   }
		   if(roleDto.getUpdateById() != null && roleDto.getUpdateById() != 0) {
			  role.setUpdateBy(urp.getReferenceById(roleDto.getUpdateById()));
		   }
		   
		   return rrp.save(role); 
	  }
}
