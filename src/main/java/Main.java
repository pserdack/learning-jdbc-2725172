import data.dao.ServiceDao;
import data.entity.Service;
import data.util.DatabaseUtils;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        DatabaseUtils.seedDatabase();

        ServiceDao serviceDao = new ServiceDao();
        List<Service> services = serviceDao.getAll();
        System.out.println("**** SERVICES ****");
        System.out.println("\n*** GET_ALL ***");
        services.forEach(System.out::println);
    }
}
