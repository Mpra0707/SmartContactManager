package com.smart.Service;

import java.util.Properties;

import javax.mail.Authenticator;
import javax.mail.PasswordAuthentication;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import javax.websocket.Session;

import org.springframework.stereotype.Service;

import com.smart.helper.Message;

@Service
public class EmailService {
	
	public boolean sendEmail(String message,String subject, String to)
	{
		boolean f = false;
		
		String from = "techsoftindia2018@gmail.com";
		
		String host="smtp.gmail.com";
		Properties properties = System.getProperties();
		System.out.println("properties"+properties );
		
		//host set
		
		properties.put("mail.smtp.host", host);
		properties.put("mail.smtp.port", "465");
		properties.put("mail.smtp.ssl.enable", "true");
		properties.put("mail.smtp.auth", "true");
		
		// step 1 get the session object
		
		 javax.mail.Session session =  javax.mail.Session.getInstance(properties, new Authenticator() {

			@Override
			protected PasswordAuthentication getPasswordAuthentication() {
				// TODO Auto-generated method stub
				return new PasswordAuthentication("prathameshmongle07@gmail.com", "jbpq xbis myoy jdry");
			}
			
			
		});
		 session.setDebug(true);
		 
		 //step 2compose the message
		 MimeMessage m = new MimeMessage(session);
		 
		 try {
			
			 // from email
			 m.setFrom();
			 
			 // adding recipent to message
			 m.addRecipient(javax.mail.Message.RecipientType.TO, new InternetAddress(to));
			 
		//	 adding subject to message
			 
			 m.setSubject(subject);
			 
			 // adding text to message
			// m.setText(message);
			 m.setContent(message, "text/html");
			 
			 // step 3
			 Transport.send(m);
			 
			 System.out.println("send success....");
			 
			 f=true;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return f;
		
	}

}
