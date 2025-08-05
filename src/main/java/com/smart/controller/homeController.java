package com.smart.controller;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.smart.dao.UserRepository;
import com.smart.entities.User;
import com.smart.helper.Message;

  

@Controller
public class homeController {
     @Autowired
	private BCryptPasswordEncoder passwordEncoder;
	
	
	@Autowired
	private UserRepository userRepository;
	
	@RequestMapping("/home")
	public String home(Model m)
	{
		m.addAttribute("title","home-smart contact manager");
		return "home";
	}
	
	@RequestMapping("/about")
	public String about(Model m)
	{
		m.addAttribute("title","home-smart contact manager");
		return "about";
	}
	
	@RequestMapping("/signup")
	public String signup(Model m)
	{
		m.addAttribute("title","signup-smart contact manager");
		m.addAttribute("user", new User());
		return "signup";
	}
	@PostMapping("/do_register")
	public String registerUser(@Valid @ModelAttribute("user") User user , BindingResult result1, @RequestParam(value = "agreement" , defaultValue = "false") boolean agreement, Model model, HttpSession session)
	{
		try {
			
			if(result1.hasErrors())
			{
				System.out.println("error"+result1.toString());
				model.addAttribute("user", user);
				return"signup";
			}
			
			if(!agreement)
			{
				System.out.println("you have not agreed term and condition");
				throw new Exception("you have not agreed term and condition");
			
			}
			
			
			
			user.setRole("ROLE_USER");
			user.setEnabled(true);
			user.setImageUrl("default.png");
			user.setPassword(passwordEncoder.encode(user.getPassword()));
			
			System.out.println("agreement"+agreement);
			System.out.println("User"+user);
			
			User result= userRepository.save(user);
			
			model.addAttribute("user", new User());
			session.setAttribute("message", new Message("successfully registered ", "alert-success"));
			return "signup";
		}catch (Exception e) {
          
			e.printStackTrace();
			model.addAttribute("user",user);
			session.setAttribute("message", new Message("something went wrong..!"+e.getMessage(), "alert-danger"));
			
			return "signup";
		}	
	}
	
	@GetMapping("/signin")
	public String customlogin(Model model)
	{
		model.addAttribute("title", "login page");
		return "login";
	}
	
}
