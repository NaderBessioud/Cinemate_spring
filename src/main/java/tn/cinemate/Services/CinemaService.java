package tn.cinemate.Services;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import tn.cinemate.DTO.CinemaAndSalle;
import tn.cinemate.DTO.FilmRevenue;
import tn.cinemate.Entities.Cinema;
import tn.cinemate.Entities.Presentation;
import tn.cinemate.Entities.Salle;
import tn.cinemate.Repositories.CinemaRepo;
import tn.cinemate.Repositories.PresentationRepo;

@Service
public class CinemaService {
	@Autowired
	private CinemaRepo cinemaRepo;
	
	@Autowired
	private PresentationRepo presentationRepo;
	
	@Autowired
	private FileFTPService fileFTPService;
	
	
	
	
	public Cinema addCinema(Cinema cinema) {
		return cinemaRepo.save(cinema);
	}
	
	public Cinema UpdateCinema(Cinema cinema) {
		return cinemaRepo.save(cinema);
	}
	
	public List<Cinema> getAll(){
		List<Cinema> result = new ArrayList<Cinema>();
		for (Cinema cinema : cinemaRepo.findAll()) {
			try {
				cinema.setImage(fileFTPService.downloadImage(cinema.getImage()));
				result.add(cinema);
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		return result;
	}
	
	public Cinema getCinemaById(long id) {
		return cinemaRepo.findById(id).get();
	}
	
	public boolean deleteCinema(long id) {
		if(presentationRepo.existsByCinema(id)) {
			return false;
		}
		else {
			cinemaRepo.deleteById(id);
			return true;
		}
	}
	
	public List<Cinema> getAvaibleCinemas(String datef, String time){
		List<Cinema> result=new ArrayList<Cinema>();
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
	
		     Date date=new Date();
			try {
				date = sdf.parse(datef);
				
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		if(!(time.contains(":"))){
			time=time+":00";
		}
		int hour =Integer.parseInt(time.split(":")[0]);
		int minute =Integer.parseInt(time.split(":")[1]);
		 LocalTime inputTime = LocalTime.of(hour, minute);
		 inputTime=inputTime.plusHours(3);
		for (Cinema cinema : cinemaRepo.findAll()) {
			if(presentationRepo.findByCinemaAndDate(cinema.getId(), date).size() == 0) {
				result.add(cinema);
			}
			else {
				for (Presentation pres : presentationRepo.findByCinemaAndDate(cinema.getId(), date)) {
					
					int hourpres =Integer.parseInt(pres.getHeure().split(":")[0]);
					int minutepres =Integer.parseInt(pres.getHeure().split(":")[1]);
					 LocalTime presTime = LocalTime.of(hourpres, minutepres);
					 if(presTime.isAfter(inputTime) && (!result.contains(cinema))) {
						 result.add(cinema);
						 
						 
					 }
				}
				
			}
		
				
			
		}
		
		return result;
		
	}
	
	
	public List<Cinema> getAvaibleCinemasWithUpdate(long idp,String datef, String time){
		List<Cinema> result=new ArrayList<Cinema>();
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
	
		     Date date=new Date();
			try {
				date = sdf.parse(datef);
				
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		if(!(time.contains(":"))){
			time=time+":00";
		}
		int hour =Integer.parseInt(time.split(":")[0]);
		int minute =Integer.parseInt(time.split(":")[1]);
		 LocalTime inputTime = LocalTime.of(hour, minute);
		 inputTime=inputTime.plusHours(3);
		for (Cinema cinema : cinemaRepo.findAll()) {
			if(presentationRepo.findByCinemaAndDate(cinema.getId(), date).size() == 0) {
				result.add(cinema);
			}
			else {
				for (Presentation pres : presentationRepo.findByCinemaAndDate(cinema.getId(), date)) {
					
					if(pres.getId()!= idp) {
						int hourpres =Integer.parseInt(pres.getHeure().split(":")[0]);
						int minutepres =Integer.parseInt(pres.getHeure().split(":")[1]);
						 LocalTime presTime = LocalTime.of(hourpres, minutepres);
						 if(presTime.isAfter(inputTime) && (!result.contains(cinema))) {
							 result.add(cinema);
							 
							 
						 }
					}
					else {
						result.add(cinema);
					}
				}
				
			}
		
				
			
		}
		
		return result;
		
	}
	
	public List<FilmRevenue> getTop5CinemaRevenue(){
		return cinemaRepo.getRevenueByCinema(PageRequest.of(0, 5));
	}
	
	
	
	
	
	
	
	

}
