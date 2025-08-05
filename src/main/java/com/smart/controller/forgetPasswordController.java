package com.smart.controller;

import java.util.Random;

import javax.mail.Session;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.smart.Service.EmailService;
import com.smart.dao.UserRepository;
import com.smart.entities.User;
import com.smart.helper.Message;

@Controller
public class forgetPasswordController {
	
	@Autowired
	private EmailService emailService;
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private BCryptPasswordEncoder bCryptPasswordEncoder;
	
	Random random = new Random(1000);
	
	
	@RequestMapping("/forgot")
	public String registerEmail()
	{
		return "/forget_Password_form";
	}
	
	@PostMapping("/send-otp")
	public String otp(@RequestParam("email") String email, HttpSession session) {
		
		int otp= random.nextInt(999999);
		System.out.println("otp"+otp);
		
		String subject="otp from scm";
		String message = "<h1>OTP ="+otp+" </h1>";
		String to = email;
		
		 boolean flag= this.emailService.sendEmail(message, subject, to);
		
		 if (flag) {
			session.setAttribute("myotp",otp);
			session.setAttribute("email", email);
			 
			 return "/verify_email";
		}
		 else {
		
			 session.setAttribute("message", "check your mail ID");
			 
			 return "/forget_Password_form";
		
		 }
	}
	
	//verify otp
	
	@PostMapping("/verify-otp")
	public String verifyotp(@RequestParam("otp") int otp, HttpSession session)
	{
		int myotp= (int)session.getAttribute("myotp");
		String email = (String)session.getAttribute("email");
		
		
		if(myotp==otp)
		{
			
		User user = this.userRepository.getUserByUsername(email);
		
		if(user==null)
		{
			session.setAttribute("message", "this email is not exist");
			
			return "/forget_Password_form";
		}else {
			return "/change_password";
			
		}
			
			
			
		}
		else {
			
			session.setAttribute("message", "please enter valid OTP..");
			return "/verify_email";
		}
		
	}
	
	@PostMapping("/change-password")
	public String changePassword(@RequestParam("newPassword") String newPassword, HttpSession session)
	{
		String email = (String)session.getAttribute("email");
		User user = this.userRepository.getUserByUsername(email);
		user.setPassword(bCryptPasswordEncoder.encode(newPassword));
		this.userRepository.save(user);
		
		return "redirect:/signin?change=password change successfully..";
	}

}
