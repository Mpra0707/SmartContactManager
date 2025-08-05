package com.smart.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.smart.dao.UserRepository;
import com.smart.entities.User;

public class UserDtailsServiceImple implements UserDetailsService{

	@Autowired
	private UserRepository repository;
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		User user =repository.getUserByUsername(username);
		
		if(user==null) {
			throw new UsernameNotFoundException("could not found user..");
		}
		
		CostomerUserDetail costomerUserDetail = new CostomerUserDetail(user);
		System.out.println("Granted Authority: ROLE_" + user.getRole());
		return costomerUserDetail;
	}

}
