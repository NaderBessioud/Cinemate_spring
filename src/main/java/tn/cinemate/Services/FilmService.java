package tn.cinemate.Services;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import tn.cinemate.DTO.FilmCatRevenue;
import tn.cinemate.DTO.FilmRevenue;
import tn.cinemate.Entities.Film;
import tn.cinemate.Repositories.FilmRepo;
import tn.cinemate.Repositories.PresentationRepo;

@Service
public class FilmService {
	
	@Autowired
	private FilmRepo filmRepo;
	
	@Autowired
	private PresentationRepo presentationRepo;
	
	@Autowired
	private FileFTPService fileFTPService;
	
	@Autowired
	private NotifTokenService notifTokenService;
	
	public Film AddFilm(Film film) {
		notifTokenService.sendNotificationToAllUserd("new Movie", film.getTitre()+" is now available");
		return filmRepo.save(film);
	}
	
	public boolean DeleteFilm(long id) {
		Film f= filmRepo.findById(id).get();
		if(presentationRepo.existsByFilmpres(f)) {
			return false;
		}
		else {
			filmRepo.deleteById(id);
			return true;
		}
		
	}
	
	public Film UpdateFilm(Film film) {
		return filmRepo.save(film);
	}
	
	public List<Film> getAll(){
		List<Film> result = new ArrayList<Film>();
		for (Film film : filmRepo.findAll()) {
			try {
				film.setAffiche(fileFTPService.downloadImage(film.getAffiche()));
				film.setCover(fileFTPService.downloadImage(film.getCover()));
				result.add(film);
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
		}
		return result;
		 
	}
	
	public Film getFilmById(long id) {
		return filmRepo.findById(id).get();
	}
	
	public List<FilmRevenue> getTop5FilmRevenue(){
	
		return filmRepo.getRevenueByFilm(PageRequest.of(0, 5));
	}
	
	public List<FilmCatRevenue> getRevenuByFilmCat(){
		return filmRepo.getRevenueByFilmCat();
	}
	
	
	public Film getFilmByIdWithimage(long id) {
		Film res= filmRepo.findById(id).get();
		try {
			res.setAffiche(fileFTPService.downloadImage(res.getAffiche()));
			res.setCover(fileFTPService.downloadImage(res.getCover()));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return res;
	}
	
	


}
