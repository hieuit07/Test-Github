package vn.devpro.javaweb33_prj.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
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
public class UserService {
  private final UserRepository urp;
  
  private final RoleRepository rrp;
  
  @Autowired
  public RoleService rs;

  public UserService(UserRepository urp,RoleRepository rrp) {
	this.urp = urp;
	this.rrp = rrp;
  }
  public List<User> findAll() {
	return urp.findAll();
  }
  public Boolean existsByName(String username) {
	  return urp.existsByUsername(username);
  }
  public User findById(Integer id) {
	  return urp.findById(id).get();
}
  public User findByUsername(String username) {
	  return urp.findByUsername(username).get();
}
  public User findByUsernameAndStatus(String username,Boolean status) {
	  return urp.findByUsernameAndStatus(username, status).orElseThrow(() -> new UsernameNotFoundException("username not found with username: "+ username));
  }
  public User create(User user) {
	  return urp.save(user);
  }
  public User insert(UserDto userDto,List<Integer> roleids) {
		
		User user = new User();
		user.setId(null);
        
		user.setUsername(userDto.getUsername());;
		user.setAddress(userDto.getAddress());
		user.setFirstname(userDto.getFirstname());
		user.setLastname(userDto.getLastname());
		user.setEmail(userDto.getEmail());
		user.setMobile(userDto.getMobile());
		user.setDescription(userDto.getDescription());
		user.setPassword(userDto.getPassword());
		user.setStatus(userDto.getStatus() != null ? userDto.getStatus() : Boolean.TRUE);
		for (Integer id : roleids) {
             Role role = rrp.getReferenceById(id);
             user.addRelationalUserRole(role);
             rrp.save(role);
        }
		// Ngày: nếu muốn tự set tại DB/Entity thì dùng @PrePersist/@PreUpdate; tạm thời
		// xử lý đơn giản
		user.setCreateDate(userDto.getCreateDate());
		user.setUpdateDate(userDto.getUpdateDate());

      if(userDto.getCreateById() != null && userDto.getCreateById() != 0) {
      	User creator =urp.getReferenceById(userDto.getCreateById());
      	user.setCreateBy(creator);
      }else {
      	user.setCreateBy(null);
      }
		
		return urp.save(user);
	}
  
  public User update(Integer id,UserDto userDto) {
	   User user = findById(id);
	   
	   user.setAddress(userDto.getAddress());
	   user.setFirstname(userDto.getFirstname());
	   user.setLastname(userDto.getLastname());
	   user.setEmail(userDto.getEmail());
	   user.setMobile(userDto.getMobile());
	   user.setDescription(userDto.getDescription());
	   user.setUpdateDate(userDto.getUpdateDate());
	   if(userDto.getPassword() != null) {
	       user.setPassword(userDto.getPassword());
	   }
	   
	   if(userDto.getCreateById() != null && userDto.getCreateById() != 0) {
		   user.setCreateBy(urp.getReferenceById(userDto.getCreateById()));
	   }
	   if(userDto.getUpdateById() != null && userDto.getUpdateById() != 0) {
		  user.setUpdateBy(urp.getReferenceById(userDto.getUpdateById()));
	   }
	   
	   return urp.save(user); 
  }
}
