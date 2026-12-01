import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

public class CalculatorServer {
    public static class Calculator
    extends UnicastRemoteObject

    implements CalculatorService {

    public Calculator() throws RemoteException {
        super();
        }
            @Override
            public int add(int a, int b) throws RemoteException {
            System.out.println("Request received: " + a + " + " + b);
            return a + b;
        }
    }
    
    public static void main(String[] args) {
        try {
            Calculator service = new Calculator();
            // Start the registry on port 1099.
            Registry registry = LocateRegistry.createRegistry(1099);
            // Publish the remote object under this name.
            registry.rebind("CalculatorService", service);
            System.out.println("Calculator server is ready.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}