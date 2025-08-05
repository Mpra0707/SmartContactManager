package com.smart.controller;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.smart.dao.ContactRepository;
import com.smart.dao.UserRepository;
import com.smart.entities.Contact;
import com.smart.entities.User;
import com.smart.helper.Message;

@Controller
@RequestMapping("/user")
public class UserController {
	
	@Autowired
	private BCryptPasswordEncoder bCryptPasswordEncoder;
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private ContactRepository contactRepository;
	
	//method for adding common data to response
	@ModelAttribute
	public void addCommonData(Model model, Principal principal)
	{
		String username= principal.getName();
		System.out.println("username:"+username);
	
		 User user= userRepository.getUserByUsername(username);
		System.out.println("username"+user);
		
		model.addAttribute("user",user);
		
		
	}
	
	@RequestMapping("/index")
	public String dashboard(Model m , Principal principal)
	{
		
		return "normal/user_dashboard";
	}
	
	@GetMapping("/add-contact")
	public String addcontact(Model model)
	{
		model.addAttribute("title","add contact");
		model.addAttribute("contact", new Contact());
		return "normal/add_contact_form";
		
	}
	
	@PostMapping("/process-contact")
	public String processContact(@ModelAttribute Contact contact, @RequestParam("profileImage") MultipartFile file, 
			Principal principal, HttpSession session)
	{
		
		try {
		String name = principal.getName();
		User user = this.userRepository.getUserByUsername(name);
		
		
		
		if(file.isEmpty())
		{
			System.out.println("file is empty");
			contact.setImage("contact.jpg");
			
			
			
		}
		else {
			
			contact.setImage(file.getOriginalFilename());
			
			File file1= new ClassPathResource("static/image").getFile();
			Path path = Paths.get(file1.getAbsolutePath()+File.separator+file.getOriginalFilename());
			
			Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
			
			System.out.println("image is uploaded");
		}
		
		
		
		
		
		user.getContacts().add(contact);
		contact.setUser(user);
		this.userRepository.save(user);
		
		System.out.println("data"+contact);
		System.out.println("data added in DB");
		
		//print message
		session.setAttribute("message", new Message("Your contact is added..! add more", "success"));
		
		
		
		}catch (Exception e) {
			System.out.println(e.getMessage());
			
			session.setAttribute("message", new Message("something went wrong.! please try again", "danger"));

		}
		
		return "normal/add_contact_form";
	}
	
	// pagination
	@GetMapping("/show-contacts/{page}")
	public String showcontact(@PathVariable("page") Integer page ,Model m, Principal principal)
	{
		m.addAttribute("title", "show-contacts");
		
		String userName = principal.getName();
		User user = this.userRepository.getUserByUsername(userName);
		
		Pageable pageable = PageRequest.of(page, 5);
		
		Page<Contact> contacts= this.contactRepository.findContactsByUser(user.getId(), pageable);
		
		m.addAttribute("contacts", contacts);
		m.addAttribute("currentPage",page);
		m.addAttribute("totalPages",contacts.getTotalPages());
		
		
		
		return "normal/show_contacts";
	}
	
	@RequestMapping("/{cId}/contact")
	public String viewcontact(@PathVariable("cId") Integer cId, Model model, Principal principal)
	{
		Optional<Contact> optional = this.contactRepository.findById(cId);
		 Contact contact= optional.get();
		 
		   String username = principal.getName();
		 User user=  this.userRepository.getUserByUsername(username);
		   
		   if(user.getId()==contact.getUser().getId())
		   {
			   model.addAttribute("contact", contact);
		   }
		 
		 
		 
		 System.out.println("id"+cId);
		
		return "normal/view_contact";
	}
	
	@GetMapping("/delete/{cid}")
	public String deletecontact(@PathVariable("cid") Integer cId, Model model, HttpSession session, Principal principal)
	{
		Contact contact = this.contactRepository.findById(cId).get();
		
		
		System.out.println("contact"+contact.getcId());
		
		User user = this.userRepository.getUserByUsername(principal.getName());
		user.getContacts().remove(contact);
		this.userRepository.save(user);
		
		
		System.out.println("deleted");
		session.setAttribute( "message", new Message( "contact deleted successfully", "success"));
		
		return "redirect:/user/show-contacts/0";
	}
	//update contact
	
	@PostMapping("/update-contact/{cid}")
	public String updateContact(@PathVariable("cid") Integer cid, Model model)
	{
		Contact contact = this.contactRepository.findById(cid).get();
		
		model.addAttribute("title", "update-contat");
		
		model.addAttribute("contact", contact);
		
		return "normal/update_form";
	}
	
	
	//update handler
	
	@RequestMapping(value = "/process-update", method = RequestMethod.POST)
	public String updateHandler(@ModelAttribute Contact contact, @RequestParam("profileImage") MultipartFile file ,
			Model m,HttpSession session, Principal principal)
	{
		
		try {
			
			Contact oldimgdetail = this.contactRepository.findById(contact.getcId()).get();
			
			if(!file.isEmpty())
			{
				
				File deletefile= new ClassPathResource("static/image").getFile();
				File file3 = new File(deletefile, oldimgdetail.getImage());
				file3.delete();
				
				
				File file2= new ClassPathResource("static/image").getFile();
				Path path = Paths.get(file2.getAbsolutePath()+File.separator+file.getOriginalFilename());
				
				Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
				
				contact.setImage(file.getOriginalFilename());
				
			}
			else {
				contact.setImage(oldimgdetail.getImage());
			}
			
			User user = this.userRepository.getUserByUsername(principal.getName());
			
			contact.setUser(user);
			
			this.contactRepository.save(contact);
			
			
			session.setAttribute("message", new Message("your contact is updated","success"));
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		System.out.println(contact.getName());
		System.out.println(contact.getcId());
		return "redirect:/user/"+contact.getcId()+"/contact";
	}
	// your profile handler
	
	@GetMapping("/your-profile")
	public String yourprofile(Model model)
	{
		model.addAttribute("title", "your-profile");
		return "normal/profile";
	}
	
	// setting handler 
	
	@GetMapping("/settings")
	public String settingHandler()
	{
		return "normal/settings";
	}
	
	@PostMapping("/change-password")
	public String changePassword(@RequestParam("oldPassword") String oldPassword, @RequestParam("newPassword") String newPassword, Principal principal, HttpSession session)
	{
		  String username= principal.getName();
		   User curentUser= this.userRepository.getUserByUsername(username);
		   
		   
		   if(this.bCryptPasswordEncoder.matches(oldPassword,curentUser.getPassword()))
		   {
			   curentUser.setPassword(this.bCryptPasswordEncoder.encode(newPassword));
			   this.userRepository.save(curentUser);
			   
			   session.setAttribute("message", new Message("your password change successfully","success"));
		   }
		   
		   else {
			   session.setAttribute("message", new Message("please enter correct old password", "danger"));
			   
			   return "redirect:/user/index";
		   }
		
		
	      return "redirect:/user/index";	
	}
	
	

}
