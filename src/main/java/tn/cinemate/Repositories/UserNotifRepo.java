package tn.cinemate.Repositories;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;



import tn.cinemate.Entities.User;
import tn.cinemate.Entities.Usernotiftoken;

@Repository
public interface UserNotifRepo extends CrudRepository<Usernotiftoken, Long> {
	
	boolean existsByTokenAndUseridn(String token,User useridn);
	Usernotiftoken findByTokenAndUseridn(String token,User useridn);
	
	List<Usernotiftoken> findByUseridnAndActive(User useridn,boolean active);

}
