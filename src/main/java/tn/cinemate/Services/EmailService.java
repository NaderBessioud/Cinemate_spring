package tn.cinemate.Services;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {
	
	 @Autowired
	    private JavaMailSender mailSender;

	    public void sendEmailWithAttachment(String toEmail,String movietitle,Date date,String hour, byte[] pdfBytes) {
	        try {
	            SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", Locale.FRENCH);
	            String formattedDate = sdf.format(date);
	            MimeMessage message = mailSender.createMimeMessage();
	            MimeMessageHelper helper = new MimeMessageHelper(message, true); 

	            helper.setFrom("naderbessioud98@gmail.com");
	            helper.setTo(toEmail);
	            helper.setSubject("Cinemate ticket");
	            helper.setText("Here is your ticket for "+movietitle+" on "+formattedDate+ " at "+hour );

	            // Add PDF attachment
	            helper.addAttachment("ticket.png", new ByteArrayResource(pdfBytes));
	            System.out.println("Sending email to "+toEmail);
	            mailSender.send(message);
	          
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }
}
