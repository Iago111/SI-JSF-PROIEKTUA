package bean.eredua;

import java.io.IOException;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;

import org.primefaces.event.SelectEvent;

import domain.Purchase;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named
@RequestScoped
public class NireErosketakBean implements Serializable {
	private static final long serialVersionUID = 1L;

	@Inject
	private LoginBean loginBean;

	@Inject
	private EskaintzakKontsultatuBean eskaintzakKontsultatuBean;

	private Purchase aukeratutakoErosketa;

	public List<Purchase> getErosketak() {
		if (loginBean == null || !loginBean.isLogeatuta()) {
			return Collections.emptyList();
		}
		return FacadeBean.getBusinessLogic().getPurchasesByBuyer(loginBean.getEmail());
	}

	public void onRowSelect(SelectEvent<Purchase> event) {
		Purchase purchase = event.getObject();
		if (purchase != null && purchase.getSale() != null) {
			eskaintzakKontsultatuBean.setAukeratutakoEskaintza(purchase.getSale());
			try {
				FacesContext.getCurrentInstance().getExternalContext().redirect("EskaintzaXehetasuna.xhtml");
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	public Purchase getAukeratutakoErosketa() {
		return aukeratutakoErosketa;
	}

	public void setAukeratutakoErosketa(Purchase aukeratutakoErosketa) {
		this.aukeratutakoErosketa = aukeratutakoErosketa;
	}
}