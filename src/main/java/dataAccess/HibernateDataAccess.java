package dataAccess;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.ResourceBundle;

import javax.imageio.ImageIO;

import configuration.UtilDate;
import domain.Purchase;
import domain.Sale;
import domain.Seller;
import eredua.JPAUtil;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.NoResultException;

public class HibernateDataAccess {

	private static final int baseSize = 160;
	private static final File imagesDir = new File(System.getProperty("user.home"), "market_images");

	public HibernateDataAccess() {
	}

	public void initializeDB() {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			Long count = em.createQuery("SELECT COUNT(s) FROM Seller s", Long.class).getSingleResult();
			if (count > 0) {
				em.getTransaction().rollback();
				return;
			}
			Seller seller1 = new Seller("seller1@gmail.com", "Aitor Fernandez","1234");
			Seller seller2 = new Seller("seller22@gmail.com", "Ane Gaztañaga","1234");
			Seller seller3 = new Seller("seller3@gmail.com", "Test Seller","1234");

			Date today = UtilDate.trim(new Date());

			seller1.addSale("futbol baloia", "oso polita, gutxi erabilita", 10, 2, today, null);
			seller1.addSale("salomon mendiko botak", "44 zenbakia, 3 ateraldi", 20, 2, today, null);
			seller1.addSale("samsung 42\" telebista", "berria, erabili gabe", 175, 1, today, null);

			seller2.addSale("imac 27", "7 urte, dena ondo dabil", 1, 200, today, null);
			seller2.addSale("iphone 17", "oso gutxi erabilita", 2, 400, today, null);
			seller2.addSale("orbea mendiko bizikleta", "29\" 10 urte, mantenua behar du", 3, 225, today, null);
			seller2.addSale("polar kilor erlojua", "Vantage M, ondo dago", 3, 30, today, null);

			seller3.addSale("sukaldeko mahaia", "1.8*0.8, 4 aulkiekin. Prezio finkoa", 3, 45, today, null);

			em.persist(seller1);
			em.persist(seller2);
			em.persist(seller3);
			em.getTransaction().commit();
			System.out.println("Db initialized");
		} catch (Exception e) {
			if (em.getTransaction().isActive()) em.getTransaction().rollback();
			e.printStackTrace();
		} finally {
			em.close();
		}
	}

	public Sale createSale(String title, String description, int status, float price, Date pubDate,
			String sellerEmail, File file)
			throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {

		System.out.println(">> HibernateDataAccess: createSale=> title= " + title + " seller=" + sellerEmail);
		ResourceBundle labels = ResourceBundle.getBundle("Etiquetas");
		if (title == null || description == null || pubDate == null || sellerEmail == null)
			throw new ParamNullException(labels.getString("DataAccess.ParamNullException"));
		if (pubDate.before(UtilDate.trim(new Date())))
			throw new MustBeLaterThanTodayException(labels.getString("DataAccess.ErrorSaleMustBeLaterThanToday"));

		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();

			Seller seller = em.find(Seller.class, sellerEmail);
			if (seller == null) {
				em.getTransaction().rollback();
			    throw new ParamNullException("Ez da existitzen saltzailerik email horrekin.");
			}
			if (seller.doesSaleExists(title)) {
				em.getTransaction().rollback();
				throw new SaleAlreadyExistException(labels.getString("DataAccess.SaleAlreadyExist"));
			}

			Sale sale = seller.addSale(title, description, status, price, pubDate, file);
			em.persist(sale);
			em.getTransaction().commit();
			System.out.println("sale stored " + sale);
			return sale;
		} catch (SaleAlreadyExistException e) {
			throw e;
		} catch (RuntimeException e) {
			if (em.getTransaction().isActive()) em.getTransaction().rollback();
			throw e;
		} finally {
			em.close();
		}
	}
	public boolean deleteSale(String email, Integer saleId) {
		if (email==null || saleId==null) {
			return false;
		}
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			Seller seller = em.find(Seller.class, email);
			if (seller == null) {
				em.getTransaction().rollback();
				return false;
			}
			Sale sale = em.find(Sale.class, saleId);
			if (sale == null || sale.isSold()) {
				em.getTransaction().rollback();
				return false;
			}
			if(sale.getSeller()==null || !sale.getSeller().getEmail().equals(email)) {
				em.getTransaction().rollback();
				return false;
			}
			
			seller.getSales().remove(sale);
			sale.setSeller(null);	
			if (sale.getFile() != null) {
			    new File(imagesDir, sale.getFile()).delete();
			}
			
			em.remove(sale);
			em.getTransaction().commit();
			return true;		
		}catch(RuntimeException e) {
			if (em.getTransaction().isActive()) em.getTransaction().rollback();
			throw e;
		}finally {
			em.close();
		}
	}
	public List<Sale> getSales(String desc) {
		System.out.println(">> HibernateDataAccess: getSales=> desc= " + desc);
		EntityManager em = JPAUtil.getEntityManager();
		try {
			TypedQuery<Sale> query = em.createQuery(
					"SELECT s FROM Sale s WHERE LOWER(s.description) LIKE :desc",
					Sale.class);
			query.setParameter("desc", "%" + (desc == null ? "" : desc.trim().toLowerCase()) + "%");
			return query.getResultList();
		} finally {
			em.close();
		}
	}

	public List<Sale> getPublishedSales(String desc, Date pubDate) {
		System.out.println(">> HibernateDataAccess: getPublishedSales=> desc= " + desc);
		EntityManager em = JPAUtil.getEntityManager();
		try {
			TypedQuery<Sale> query = em.createQuery(
					"SELECT s FROM Sale s WHERE s.title LIKE :desc AND s.pubDate <= :pubDate", Sale.class);
			query.setParameter("desc", "%" + desc + "%");
			query.setParameter("pubDate", pubDate);
			return query.getResultList();
		} finally {
			em.close();
		}
	}
	

	public Seller getSeller(String email) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			return em.find(Seller.class, email);
		} finally {
			em.close();
		}
	}
	
	public Seller login(String email, String password) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			TypedQuery<Seller> query = em.createQuery(
					"SELECT s FROM Seller s WHERE s.email = :email AND s.password = :password", Seller.class);
			query.setParameter("email", email);
			query.setParameter("password", password);
			return query.getSingleResult();
		} catch (NoResultException e) {
			return null;
		} finally {
			em.close();
		}
	}

	public Seller registerSeller(String email, String name,String password) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			if (em.find(Seller.class, email) != null) {
				em.getTransaction().rollback();
				return null;
			}
			Seller newSeller = new Seller(email, name, password);
			em.persist(newSeller);
			em.getTransaction().commit();
			return newSeller;
		} catch (RuntimeException e) {
			if (em.getTransaction().isActive()) em.getTransaction().rollback();
			throw e;
		} finally {
			em.close();
		}
	}
	
	public BufferedImage getFile(String fileName) {
		File file = new File(imagesDir, fileName);
		try {
			return rescale(ImageIO.read(file));
		} catch (IOException ex) {
			return null;
		}
	}

	public BufferedImage rescale(BufferedImage originalImage) {
		BufferedImage resizedImage = new BufferedImage(baseSize, baseSize, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = resizedImage.createGraphics();
		g.drawImage(originalImage, 0, 0, baseSize, baseSize, null);
		g.dispose();
		return resizedImage;
	}
	
	public Purchase buySale(String buyerEmail, Integer saleId) {
		if (buyerEmail == null || saleId == null) {
			return null;
		}
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			Seller buyer = em.find(Seller.class, buyerEmail);
			Sale sale = em.find(Sale.class, saleId);

			if (buyer == null || sale == null || sale.isSold()) {
				em.getTransaction().rollback();
				return null;
			}
			if (sale.getSeller() != null && sale.getSeller().getEmail().equals(buyerEmail)) {
				em.getTransaction().rollback();
				return null;
			}

			sale.setSold(true);
			Purchase purchase = new Purchase(buyer, sale, new Date());
			em.persist(purchase);
			em.getTransaction().commit();
			return purchase;
		} catch (RuntimeException e) {
			if (em.getTransaction().isActive()) em.getTransaction().rollback();
			throw e;
		} finally {
			em.close();
		}
	}
	
	public List<Purchase> getPurchasesByBuyer(String buyerEmail) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			TypedQuery<Purchase> query = em.createQuery(
					"SELECT p FROM Purchase p WHERE p.buyer.email = :email",
					Purchase.class);
			query.setParameter("email", buyerEmail);
			return query.getResultList();
		} finally {
			em.close();
		}
	}
}
