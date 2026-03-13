package vn.devpro.javaweb33_prj.configurer;

import java.io.IOException;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.WebAttributes;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class UrlAuthenticationSuccessHandler implements AuthenticationSuccessHandler{
  private RedirectStrategy RedirectStrategy = new DefaultRedirectStrategy();
  
 @Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) throws IOException, ServletException {
		// TODO Auto-generated method stub
		handle(request,response,authentication);
		clearAuthenticationAttributes(request);
	}
    protected void handle(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) throws IOException{
    	RequestCache requestCache= new HttpSessionRequestCache();
    	String targetUrl;
    	
    	if(response.isCommitted()) {
    		return;
    	}
    	SavedRequest savedRequest = requestCache.getRequest(request, response);
    	if(savedRequest != null) {
    		targetUrl = savedRequest.getRedirectUrl();
    	}else {
    		targetUrl = determineTargetUrl(authentication);
    	}
    	clearAuthenticationAttributes(request);
    	RedirectStrategy.sendRedirect(request, response, targetUrl);
    }
    protected String determineTargetUrl(final Authentication authentication)throws IllegalStateException{
    	final Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
    	Set<String> roles= authorities.stream().map(GrantedAuthority::getAuthority)
    			.collect(Collectors.toSet());
    	if(roles.contains("ADMIN")) {
    		return "/admin/home";
    		
    	}
    	if(roles.contains("STAFF")) {
    		return "/staff/product";
    	}
    	return "/index";
    }
    protected void clearAuthenticationAttributes(HttpServletRequest request) {
    	HttpSession session =request.getSession(false);
    	if(session == null) {
    		return;
    	}
    	session.removeAttribute(WebAttributes.AUTHENTICATION_EXCEPTION);
    }
  
}
