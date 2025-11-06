package tn.cinemate.Repositories;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import tn.cinemate.Entities.Chaise;
import tn.cinemate.Entities.Presentation;
import tn.cinemate.Entities.Reservation;
import tn.cinemate.Entities.User;

@Repository
public interface ReservationRepo extends CrudRepository<Reservation, Long> {
	
	boolean existsByChaiseresAndPresres(Chaise chaise, Presentation presentation);
	List<Reservation> findByPresres(Presentation presentation);
	List<Reservation> findByUserres(User user);
	boolean existsByUserres(User user);
	
    @Query("SELECT Count(r) FROM Reservation r Join r.presres p  WHERE FUNCTION('YEAR', p.date) = :year AND FUNCTION('MONTH', p.date) = :month")
    int CountByYearAndMonth(@Param("year") int year, @Param("month") int month);
    
    @Query("SELECT r FROM Reservation r Join r.presres p  WHERE FUNCTION('DAY', p.date) = :day")
    List<Reservation> ReservationByDay(@Param("day") int day);
    
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.presres.date BETWEEN :start AND :end")
    long countReservationsForPeriod(@Param("start") Date start, @Param("end") Date end);
    
    Reservation findByTicketurl(String ticketurl);
	

}
