package tn.cinemate.Repositories;

import java.util.Date;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import tn.cinemate.Entities.User;

public interface UserRepo extends CrudRepository<User, Long> {
	
	Optional<User> findByEmail(String email);
	boolean existsByEmail(String email);
	
	boolean existsByCin(String cin);
	
	 @Query("SELECT COUNT(u) FROM User u WHERE u.dateofsignup BETWEEN :start AND :end")
	    long countUserForPeriod(@Param("start") Date start, @Param("end") Date end);

}
