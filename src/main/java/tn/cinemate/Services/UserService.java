package tn.cinemate.Services;

import java.io.IOException;
import java.util.Calendar;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import tn.cinemate.Entities.User;
import tn.cinemate.Repositories.UserRepo;

@Service
public class UserService {
	@Autowired
	private UserRepo repo;

	@Autowired
	private  PasswordEncoder encoder;
	
	@Autowired
	private FileFTPService fileFTPService;
	
	public UserDetailsService userDetailService() {
		return new UserDetailsService() {
			
			@Override
			public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
				// TODO Auto-generated method stub
				 return   repo.findByEmail(username).orElseThrow(()-> new UsernameNotFoundException("user not found"));
			}
		};
	}
	
	  public long getLastMonthNbUser() {
   	   Calendar cal = Calendar.getInstance();

   	    
   	    cal.add(Calendar.MONTH, -1); // go to last month
   	    cal.set(Calendar.DAY_OF_MONTH, 1);
   	    cal.set(Calendar.HOUR_OF_DAY, 0);
   	    cal.set(Calendar.MINUTE, 0);
   	    cal.set(Calendar.SECOND, 0);
   	    cal.set(Calendar.MILLISECOND, 0);
   	    Date startOfLastMonth = cal.getTime();
   	    
   	    cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
   	    // Optional: set to end of day, but if you store only date, it's not necessary
   	    cal.set(Calendar.HOUR_OF_DAY, 0);
   	    cal.set(Calendar.MINUTE, 0);
   	    cal.set(Calendar.SECOND, 0);
   	    cal.set(Calendar.MILLISECOND, 0);
   	    Date endOfLastMonth = cal.getTime();
   	    long last= repo.countUserForPeriod(startOfLastMonth, endOfLastMonth);
   	    
   	   cal.add(Calendar.MONTH, -2); // go to last month
  	    cal.set(Calendar.DAY_OF_MONTH, 1);
  	   
  	     startOfLastMonth = cal.getTime();
  	    
  	    cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
  	   
  	     endOfLastMonth = cal.getTime();
  	     
  	   return last -repo.countUserForPeriod(startOfLastMonth, endOfLastMonth);

   }
	  

	  public User getUserById(long id) {
		  User u=repo.findById(id).get();
		  try {
			u.setImage(fileFTPService.downloadImage(u.getImage()));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		  return u ;
	  }
	  
	  public User updateUser(User user) {
		  User u=repo.findById(user.getId()).get();
		  
		  u.setNom(user.getNom());
		  u.setCin(user.getCin());
		  u.setEmail(user.getEmail());
		  if(user.getImage() != "") {
			  u.setImage(user.getImage());
		  }
		  u.setPhone(user.getPhone());
		  return repo.save(u);
	  }
	  
	  public boolean CheckOldPAss(long idu, String pass) {
		  User u=repo.findById(idu).get();
		  return encoder.matches(pass, u.getPassword());
		
	  }
	  
	  public User updatePass(long idu,String pass) {
		  User user=repo.findById(idu).get();
		  user.setPassword(encoder.encode(pass));
		  return repo.save(user);
		  
		  
	  }

	
	

}
