package tn.cinemate.Repositories;

import org.springframework.data.domain.Pageable;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import org.springframework.stereotype.Repository;

import tn.cinemate.DTO.FilmCatRevenue;
import tn.cinemate.DTO.FilmRevenue;
import tn.cinemate.Entities.Film;


@Repository
public interface FilmRepo extends JpaRepository<Film, Long> {
	List<Film> findByDatesortie(long datesortie);
	@Query("Select new tn.cinemate.DTO.FilmRevenue(f.titre,Count(r)) From Film f join f.presentations p join p.reservations r GROUP BY f.titre ORDER BY COUNT(r) DESC")
	List<FilmRevenue> getRevenueByFilm(Pageable pageable);
	
	@Query("Select new tn.cinemate.DTO.FilmCatRevenue(f.cat,Count(r)) From Film f join f.presentations p join p.reservations r GROUP BY f.cat")
	List<FilmCatRevenue> getRevenueByFilmCat();

}
