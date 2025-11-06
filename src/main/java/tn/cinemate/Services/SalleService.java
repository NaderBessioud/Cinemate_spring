package tn.cinemate.Services;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import tn.cinemate.DTO.SalleAndNbPlaces;
import tn.cinemate.Entities.Chaise;
import tn.cinemate.Entities.Cinema;
import tn.cinemate.Entities.Presentation;
import tn.cinemate.Entities.Salle;
import tn.cinemate.Repositories.ChaiseRepo;
import tn.cinemate.Repositories.CinemaRepo;
import tn.cinemate.Repositories.PresentationRepo;
import tn.cinemate.Repositories.SalleRepo;

@Service
public class SalleService {
	
	@Autowired
	private SalleRepo repo;
	
	@Autowired
	private CinemaRepo cinemaRepo;
	
	@Autowired
	private PresentationRepo presentationRepo;
	
	@Autowired
	private ChaiseRepo chaiseRepo;
	
	@Transactional
	public Salle addSalle(Salle salle) {
		Cinema c =cinemaRepo.findById(salle.getCinemas().getId()).get();
		List<Chaise> chaises = new ArrayList<Chaise>();
		salle.setCinemas(c);
		Salle s= repo.save(salle);
		c.getSalles().add(salle);
		cinemaRepo.save(c);
		int nbrows = s.getNbplaces()/13;
		
		for(int i=1;i<=nbrows;i++) {
			for(int j=1;j<=15;j++) {
				if(j != 3 && j != 13) {
					
					Chaise ch=new Chaise();
				
					String letter = String.valueOf((char)('A' + i - 1));
					ch.setRang(letter);
					ch.setNum(j);
					ch.setSallech(s);
					chaises.add(ch);
					chaiseRepo.save(ch);
				}
			}
			
		}
		
		int diff =s.getNbplaces()-chaises.size();
		
		if(s.getNbplaces()> chaises.size()) {
			int rang=nbrows;
			for(int k=1;k<=diff;k++) {
				if(k != 3 && k != 13) {
					Chaise ch =new Chaise();
					ch.setNum(k);
					
					String letter = String.valueOf((char)('A' + rang - 1));
					ch.setRang(letter);
					ch.setSallech(s);
					chaises.add(ch);
					chaiseRepo.save(ch);
				}
				else {
					diff+=1;
				}
				
			}
		}
		return s;
	}
	
	public Salle UpdateSalle(Salle salle) {
		return repo.save(salle);
	}
	
	public List<Salle> getAll(){
		return (List<Salle>) repo.findAll();
	}
	
	public List<Salle> getSallesByCinema(long idc){
		Cinema cin=cinemaRepo.findById(idc).get();
		return repo.findByCinemas(cin);
	}
	
	
	public Salle getSalleById(long ids) {
		return repo.findById(ids).get();
	}
	
	
	public List<Salle> getAvaibleSalleByCinema(long id,String datef, String time){
		List<Salle> result=new ArrayList<Salle>();
		Cinema c=cinemaRepo.findById(id).get();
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
		 for (Salle salle : c.getSalles()) {
			 if(presentationRepo.findBySallepresAndDate(salle,date).size() == 0) {
				 result.add(salle);
			 }
			 else {
					for (Presentation pres : presentationRepo.findByCinemaAndDate(id, date)) {
						int hourpres =Integer.parseInt(pres.getHeure().split(":")[0]);
						int minutepres =Integer.parseInt(pres.getHeure().split(":")[1]);
						 LocalTime presTime = LocalTime.of(hourpres, minutepres);
						 if(presTime.isAfter(inputTime)) {
							 result.add(pres.getSallepres());
							 
							 
						 }
					}
				 
			 }
			
		}
		
			
			
			
		
		return result;
		
	}
	
	
	
	public List<Salle> getAvaibleSalleByCinemaWithUpdate(long idp,long id,String datef, String time){
		List<Salle> result=new ArrayList<Salle>();
		Cinema c=cinemaRepo.findById(id).get();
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
		 for (Salle salle : c.getSalles()) {
			 if(presentationRepo.findBySallepresAndDate(salle,date).size() == 0) {
				 result.add(salle);
			 }
			 else {
					for (Presentation pres : presentationRepo.findByCinemaAndDate(id, date)) {
						if(pres.getId()!= idp) {
							int hourpres =Integer.parseInt(pres.getHeure().split(":")[0]);
							int minutepres =Integer.parseInt(pres.getHeure().split(":")[1]);
							 LocalTime presTime = LocalTime.of(hourpres, minutepres);
							 if(presTime.isAfter(inputTime)) {
								 result.add(pres.getSallepres());
								 
								 
							 }
						}
						else {
							result.add(pres.getSallepres());
						}
					}
				 
			 }
			
		}
		
			
			
			
		
		return result;
		
	}
	
	public SalleAndNbPlaces getSallesandNbByPres(long idp) {
		SalleAndNbPlaces result=new SalleAndNbPlaces();
		Presentation presentation=presentationRepo.findById(idp).get();
		result.setSalle(presentation.getSallepres());
		result.setNb(presentation.getNbpdispo());
		return result;
	}
	

}
