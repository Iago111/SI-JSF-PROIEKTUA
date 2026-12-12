package bean.eredua;

import java.io.Serializable;

import businessLogic.BLFacade;
import domain.Seller;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

@Named("loginBean")
@SessionScoped
public class LoginBean implements Serializable {
	private static final long serialVersionUID = 1L;

	private String email;
	private String izena;
	private String password;
	private boolean erregistroModua = false;
	private boolean logeatuta = false;

	public LoginBean() {
	}

	public String sartu() {
		if (email == null || email.trim().isEmpty() || password==null || password.trim().isEmpty()) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Email edo pasahitza sartu behar dira.", null));
			return null;
		}
		this.email = email.trim();
		Seller saltzailea = FacadeBean.getBusinessLogic().login(this.email, this.password);
		if (saltzailea == null) {
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Email edo pasahitza okerra. Erregistratu zaitez.", null));
			return null;
		}
		this.izena = saltzailea.getName();
		this.logeatuta = true;
		this.password=null;
		return "menua";
	}

	public String erregistratu() {
		if (email == null || email.trim().isEmpty() || izena == null || izena.trim().isEmpty() || password==null || password.trim().isEmpty()) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Emaila,izena eta pasahitza beharrezkoak dira.", null));
			return null;
		}
		this.email = email.trim();
		this.izena = izena.trim();
		Seller berria = FacadeBean.getBusinessLogic().register(this.email, this.izena, this.password);
		if (berria == null) {
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Email hori jada erregistratuta dago. Hasi saioa.", null));
			return null;
		}
		this.erregistroModua = false;
		this.logeatuta = true;
		this.password =null;
		return "menua";
	}
	
	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public void aldatuModua() {
		this.erregistroModua = !this.erregistroModua;
	}

	public String irten() {
		this.email = null;
		this.izena = null;
		this.password=null;
		this.erregistroModua = false;
		this.logeatuta = false;
		FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
		return "logout";
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getIzena() {
		return izena;
	}

	public void setIzena(String izena) {
		this.izena = izena;
	}

	public boolean isErregistroModua() {
		return erregistroModua;
	}

	public void setErregistroModua(boolean erregistroModua) {
		this.erregistroModua = erregistroModua;
	}

	public boolean isLogeatuta() {
		return logeatuta;
	}
}