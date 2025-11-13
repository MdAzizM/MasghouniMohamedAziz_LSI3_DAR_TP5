package corbaServer;

import org.omg.CORBA.ORB;
import org.omg.PortableServer.POA;
import org.omg.PortableServer.POAHelper;
import Service.BanqueImpl;
import javax.naming.InitialContext;
import javax.naming.Context;
import java.util.Hashtable;

public class BanqueServer {
    public static void main(String[] args) {
        try {
            // 1. Initialiser l'ORB
            ORB orb = ORB.init(args, null);

            // 2. Initialiser l'adaptateur d'objets (POA)
            POA rootpoa = POAHelper.narrow(orb.resolve_initial_references("RootPOA"));
            rootpoa.the_POAManager().activate();

            // Créer le servant
            BanqueImpl banqueImpl = new BanqueImpl();

            // Enregistrer sa référence pour la rendre disponible dans l'ORB
            org.omg.CORBA.Object ref = rootpoa.servant_to_reference(banqueImpl);
            corbaBanque.IBanqueRemote href = corbaBanque.IBanqueRemoteHelper.narrow(ref);

            // 3. Configurer l'annuaire JNDI et enregistrer le servant
            // Utilisation de JNDI avec propriétés
            Hashtable<String, String> env = new Hashtable<>();
            env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.cosnaming.CNCtxFactory");
            env.put(Context.PROVIDER_URL, "iiop://localhost:2000");
            InitialContext initialContext = new InitialContext(env);

            // Bind the object to the naming service
            initialContext.rebind("BanqueRemote", href);

            System.out.println("BanqueServer prêt et en attente de requêtes...");

            // Mettre l'ORB en attente de requêtes des clients
            orb.run();

        } catch (Exception e) {
            System.err.println("ERREUR: " + e);
            e.printStackTrace(System.err);
        }
    }
}