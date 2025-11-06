package tn.cinemate.Repositories;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import tn.cinemate.Entities.Film;
import tn.cinemate.Entities.Presentation;
import tn.cinemate.Entities.Salle;

@Repository
public interface PresentationRepo extends CrudRepository<Presentation, Long> {
	boolean existsByFilmpres(Film film);
	@Query("SELECT COUNT(p) > 0 FROM Presentation p WHERE p.sallepres.cinemas.id = :cinemaId")
	boolean existsByCinema(@Param("cinemaId") Long cinemaId);
	List<Presentation> findBySallepresAndDate(Salle salle,Date date);
	
	@Query("SELECT p FROM Presentation p WHERE p.sallepres.cinemas.id = :cinemaId AND p.date = :date")
	List<Presentation> findByCinemaAndDate(@Param("cinemaId") Long cinemaId, @Param("date") Date date);
	
	List<Presentation> findByFilmpres(Film filmpres);
	List<Presentation> findByFilmpresAndDate(Film filmpres,Date date);
	List<Presentation> findByDate(Date date);
	
	 @Query("SELECT COUNT(p) FROM Presentation p WHERE p.date BETWEEN :start AND :end")
	    long countPresentaionForPeriod(@Param("start") Date start, @Param("end") Date end);
	

}
