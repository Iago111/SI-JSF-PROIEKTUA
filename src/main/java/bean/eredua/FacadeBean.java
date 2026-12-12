package bean.eredua;

import businessLogic.BLFacade;
import businessLogic.BLFacadeImplementation;
import dataAccess.HibernateDataAccess;

public class FacadeBean {
    private static FacadeBean singleton = new FacadeBean();
    private static BLFacade facadeInterface;

    private FacadeBean() {
        try {
        	facadeInterface = new BLFacadeImplementation(new HibernateDataAccess());
            facadeInterface.initializeBD();
        } catch (Exception e) {
            System.out.println("FacadeBean: error al crear la lógica de negocio: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static synchronized BLFacade getBusinessLogic() {
        if (facadeInterface == null) {
            singleton = new FacadeBean();
        }
        return facadeInterface;
    }
}
