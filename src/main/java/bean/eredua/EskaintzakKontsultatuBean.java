package bean.eredua;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import javax.imageio.ImageIO;

import org.primefaces.event.SelectEvent;

import businessLogic.BLFacade;
import domain.Purchase;
import domain.Sale;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("eskaintzakKontsultatuBean")
@SessionScoped
public class EskaintzakKontsultatuBean implements Serializable {
	private static final long serialVersionUID = 1L;

	private String bilaketaTestua = "";
	private Date argitaratzeData;
	private boolean bakarrikArgitaratuak = false;
	private List<Sale> eskaintzak;
	private Sale aukeratutakoEskaintza;
	
	@Inject
	private LoginBean loginBean;
	
	public EskaintzakKontsultatuBean() {
	}

	@PostConstruct
	public void init() {
		bilatu();
	}
	
	public void bilatu() {
		try {
			BLFacade facade = FacadeBean.getBusinessLogic();
			String filtroa = (bilaketaTestua != null) ? bilaketaTestua.trim() : "";

			if (bakarrikArgitaratuak && argitaratzeData != null) {
				eskaintzak = facade.getPublishedSales(filtroa, argitaratzeData);
			} else {
				eskaintzak = facade.getSales(filtroa);
			}

			if (eskaintzak == null) {
				eskaintzak = new ArrayList<>();
			}
		} catch (Exception e) {
			eskaintzak = new ArrayList<>();
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea eskaintzak bilatzean: " + e.getMessage(), null));
			e.printStackTrace();
		}
	}
	
	public void bilatuDeskribapena() {
			try {
				BLFacade facade = FacadeBean.getBusinessLogic();
				String filtroa = (bilaketaTestua != null) ? bilaketaTestua.trim() : "";

				if (bakarrikArgitaratuak && argitaratzeData != null) {
					eskaintzak = facade.getSales(filtroa);
				}

				if (eskaintzak == null) {
					eskaintzak = new ArrayList<>();
				}
			} catch (Exception e) {
				eskaintzak = new ArrayList<>();
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea eskaintzak bilatzean: " + e.getMessage(), null));
				e.printStackTrace();
			}
	}
	
	public void garbitu() {
		this.bilaketaTestua = "";
		this.argitaratzeData = null;
		this.bakarrikArgitaratuak = false;
		bilatu();
	}

	public void onRowSelect(SelectEvent<Sale> event) {
		this.aukeratutakoEskaintza = event.getObject();
		try {
			FacesContext.getCurrentInstance().getExternalContext().redirect("EskaintzaXehetasuna.xhtml");
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public String itxiXehetasuna() {
		this.aukeratutakoEskaintza = null;
		return "EskaintzakKontsultatu";
	}

	public String getEgoeraTestua(int status) {
		switch (status) {
		case 1:
			return "Oso ona";
		case 2:
			return "Ona";
		case 3:
			return "Nahikoa";
		case 4:
			return "Txarra";
		case 5:
			return "Oso txarra";
		default:
			return "Ezezaguna (" + status + ")";
		}
	}

	public String getIrudiaBase64(String fileName) {
		if (fileName == null || fileName.isEmpty()) {
			return null;
		}
		try {
			BufferedImage img = null;
			File diskFile = new File(new File(System.getProperty("user.home"), "market_images"), fileName);
			if (diskFile.exists()) {
				img = ImageIO.read(diskFile);
			}
			if (img == null) {
				BLFacade facade = FacadeBean.getBusinessLogic();
				if (facade instanceof businessLogic.BLFacadeImplementation) {
					img = ((businessLogic.BLFacadeImplementation) facade).getFile(fileName);
				}
			}
			if (img != null) {
				ByteArrayOutputStream baos = new ByteArrayOutputStream();
				ImageIO.write(img, "png", baos);
				return "data:image/png;base64," + Base64.getEncoder().encodeToString(baos.toByteArray());
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	// Getters y Setters
	public String getBilaketaTestua() {
		return bilaketaTestua;
	}

	public void setBilaketaTestua(String bilaketaTestua) {
		this.bilaketaTestua = bilaketaTestua;
	}

	public Date getArgitaratzeData() {
		return argitaratzeData;
	}

	public void setArgitaratzeData(Date argitaratzeData) {
		this.argitaratzeData = argitaratzeData;
	}

	public boolean isBakarrikArgitaratuak() {
		return bakarrikArgitaratuak;
	}

	public void setBakarrikArgitaratuak(boolean bakarrikArgitaratuak) {
		this.bakarrikArgitaratuak = bakarrikArgitaratuak;
	}

	public List<Sale> getEskaintzak() {
		return eskaintzak;
	}

	public void setEskaintzak(List<Sale> eskaintzak) {
		this.eskaintzak = eskaintzak;
	}

	public Sale getAukeratutakoEskaintza() {
		return aukeratutakoEskaintza;
	}

	public void setAukeratutakoEskaintza(Sale aukeratutakoEskaintza) {
		this.aukeratutakoEskaintza = aukeratutakoEskaintza;
	}
	public String getAukeratutakoEgoeraTestua() {
		if (aukeratutakoEskaintza == null) {
			return "";
		}
		return getEgoeraTestua(aukeratutakoEskaintza.getStatus());
	}

	public String getAukeratutakoSaltzaileEmaila() {
		if (aukeratutakoEskaintza == null || aukeratutakoEskaintza.getSeller() == null) {
			return "";
		}
		return aukeratutakoEskaintza.getSeller().getEmail();
	}

	public String getAukeratutakoIrudiaBase64() {
		if (aukeratutakoEskaintza == null) {
			return null;
		}
		return getIrudiaBase64(aukeratutakoEskaintza.getFile());
	}
	public void ezabatu(String email, Integer produktuId) {
		if(FacadeBean.getBusinessLogic().delete(email, produktuId)) {
			eskaintzak.removeIf(x -> x.getSaleNumber() != null && x.getSaleNumber().equals(produktuId));
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Eskaintza ezabatuta.", null));
		}else {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ezin da eskaintza ezabatu.", null));
		}
	}
	
	public String erosi() {
	    if (aukeratutakoEskaintza == null) {
	        return null;
	    }
	    Purchase purchase = FacadeBean.getBusinessLogic().buySale(loginBean.getEmail(),
	            aukeratutakoEskaintza.getSaleNumber());
	    if (purchase != null) {
	        aukeratutakoEskaintza.setSold(true);
	        FacesContext.getCurrentInstance().addMessage(null,
	                new FacesMessage(FacesMessage.SEVERITY_INFO, "Erosketa behar bezala burutu da!", null));
	        return null;
	    } else {
	        FacesContext.getCurrentInstance().addMessage(null,
	                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ezin izan da eskaintza erosi.", null));
	        return null;
	    }
	}
	
	public String erosi(Sale sale) {
	    this.aukeratutakoEskaintza = sale;
	    return erosi();
	}
}