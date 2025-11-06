package tn.cinemate.Services;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import java.net.URL;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import tn.cinemate.DTO.FcmTokenRequest;
import tn.cinemate.Entities.User;
import tn.cinemate.Entities.Usernotiftoken;
import tn.cinemate.Repositories.UserNotifRepo;
import tn.cinemate.Repositories.UserRepo;

@Service
public class NotifTokenService {
	
	@Autowired
	private UserNotifRepo notifRepo;
	
	@Autowired
	private UserRepo userrepo;
	
	@Transactional
	public void addToken(FcmTokenRequest tokenreq) {
		User user=userrepo.findById(tokenreq.getId()).get();
		if(notifRepo.existsByTokenAndUseridn(tokenreq.getToken(),user)) {
			Usernotiftoken token=notifRepo.findByTokenAndUseridn(tokenreq.getToken(),user);
			token.setActive(true);
			notifRepo.save(token);
			
		}
		else {
			
			Usernotiftoken newtoken=new Usernotiftoken();
			newtoken.setActive(true);
			newtoken.setToken(tokenreq.getToken());
			newtoken.setUseridn(user);
			newtoken=notifRepo.save(newtoken);
			user.getNotiftoken().add(newtoken);
			userrepo.save(user);
		}
	}
	
	public void InactivateFcmToken(FcmTokenRequest tokenreq) {
		User user=userrepo.findById(tokenreq.getId()).get();
		Usernotiftoken token=notifRepo.findByTokenAndUseridn(tokenreq.getToken(),user);
		token.setActive(false);
		notifRepo.save(token);

	}
	
	
	 public void sendNotificationToUser(String fcmToken, String title, String body) {
	        try {
	            Message message = Message.builder()
	                    .setToken(fcmToken)
	                    .setNotification(Notification.builder()
	                            .setTitle(title)
	                            .setBody(body)
	                            .build())
	                    .build();

	            String response = FirebaseMessaging.getInstance().send(message);
	            System.out.println("Notification envoyée avec succès : " + response);
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }
	
	
	public void sendNotificationToAllUserDevices(String title, String message,long id)  {
		User user=userrepo.findById(id).get();
		for (Usernotiftoken tok : notifRepo.findByUseridnAndActive(user, true)) {
			
				sendNotificationToUser(tok.getToken(), title, message);
		
		}
	}
	
	
	public void sendNotificationToAllUserd(String title, String message)  {
	
		for (Usernotiftoken tok : notifRepo.findAll()) {
			
				sendNotificationToUser(tok.getToken(), title, message);
		
		}
	}
	
	public void TestNotif() {
		sendNotificationToAllUserd("new Movie","hadha just test");
	}
 
 

	
	

}
