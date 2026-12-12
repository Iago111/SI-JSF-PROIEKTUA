package businessLogic;

import java.awt.Image;
import java.io.File;
import java.util.Date;
import java.util.List;

import java.awt.image.BufferedImage;

import dataAccess.HibernateDataAccess;
import domain.Purchase;
import domain.Sale;
import domain.Seller;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;

public class BLFacadeImplementation implements BLFacade {

		private final HibernateDataAccess dbManager;

	public BLFacadeImplementation() {
		this(new HibernateDataAccess());
	}

	public BLFacadeImplementation(HibernateDataAccess da) {
		System.out.println("Creating BLFacadeImplementation instance with HibernateDataAccess");
		dbManager = da;
	}

	@Override
	public Sale createSale(String title, String description, int status, float price, Date pubDate,
			String sellerEmail, File file)
			throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {
		return dbManager.createSale(title, description, status, price, pubDate, sellerEmail, file);
	}

	@Override
	public List<Sale> getSales(String desc) {
		return dbManager.getSales(desc);
	}
	
	@Override
	public List<Sale> getPublishedSales(String desc, Date pubDate) {
		return dbManager.getPublishedSales(desc, pubDate);
	}

	@Override
	public void initializeBD() {
		dbManager.initializeDB();
	}

	@Override
	public Image downloadImage(String imageName) {
		return dbManager.getFile(imageName);
	}

	public BufferedImage getFile(String fileName) {
		return dbManager.getFile(fileName);
	}

	@Override
	public Seller login(String email,String password) {
		return dbManager.login(email, password);
	}

	@Override
	public Seller register(String email, String name, String password) {
		return dbManager.registerSeller(email, name, password);
	}
	
	@Override
	public boolean delete(String email, Integer saleId){
		return dbManager.deleteSale(email, saleId);
	}
	
	@Override
	public Purchase buySale(String buyerEmail, Integer saleId) {
	    return dbManager.buySale(buyerEmail, saleId);
	}

	@Override
	public List<Purchase> getPurchasesByBuyer(String buyerEmail) {
	    return dbManager.getPurchasesByBuyer(buyerEmail);
	}	
}
