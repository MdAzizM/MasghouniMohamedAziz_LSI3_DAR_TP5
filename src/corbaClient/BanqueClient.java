package corbaClient;

import corbaBanque.Compte;
import corbaBanque.IBanqueRemote;
import corbaBanque.IBanqueRemoteHelper;

import org.omg.CORBA.ORB;
import org.omg.CosNaming.NamingContextExt;
import org.omg.CosNaming.NamingContextExtHelper;

import javax.naming.InitialContext;
import javax.naming.Context;
import java.util.Hashtable;

public class BanqueClient {
    public static void main(String[] args) {
        try {
            // Récupérer les propriétés de l'annuaire JNDI (via jndi.properties ou Hashtable)
            Hashtable<String, String> env = new Hashtable<>();
            env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.cosnaming.CNCtxFactory");
            env.put(Context.PROVIDER_URL, "iiop://localhost:2000");
            InitialContext initialContext = new InitialContext(env);

            // 1. Initialiser l'ORB
            ORB orb = ORB.init(args, null);

            // 2. Récupérer la référence de l'objet distant
            // 3. Convertir la référence vers le type IBanqueRemote (le Stub)
            IBanqueRemote banqueStub = IBanqueRemoteHelper.narrow((org.omg.CORBA.Object) initialContext.lookup("BanqueRemote"));

            System.out.println("Client connecté au service bancaire.");

            // 4. Appeler à distance les méthodes du service bancaire via le Stub

            // Créer un compte
            Compte nouveauCompte1 = new Compte();
            nouveauCompte1.solde = 100.0f;
            banqueStub.creerCompte(nouveauCompte1);
            long codeCompte1 = nouveauCompte1.code; // Le code est attribué par le serveur

            Compte nouveauCompte2 = new Compte();
            nouveauCompte2.solde = 500.0f;
            banqueStub.creerCompte(nouveauCompte2);
            long codeCompte2 = nouveauCompte2.code;

            // Verser de l'argent
            banqueStub.verser(50.0f, (int) codeCompte1);

            // Retirer de l'argent
            banqueStub.retirer(20.0f, (int) codeCompte1);
            banqueStub.retirer(600.0f, (int) codeCompte2); // Tentative de retrait insuffisant

            // Consulter un compte
            Compte compteConsulte = banqueStub.getCompte((int) codeCompte1);
            if (compteConsulte.code != -1) { // Check the special code
                System.out.println("Solde du compte " + compteConsulte.code + ": " + compteConsulte.solde);
            } else {
                System.out.println("La consultation du compte " + codeCompte1 + " a retourné un compte non trouvé.");
            }

            // Let's also test a non-existent account to provoke the error condition
            Compte nonExistentCompte = banqueStub.getCompte(9999); // Assuming 9999L doesn't exist
            if (nonExistentCompte.code != -1) {
                System.out.println("Solde du compte inexistant 9999: " + nonExistentCompte.code + ": " + nonExistentCompte.solde);
            } else {
                System.out.println("La consultation du compte inexistant 9999 a retourné un compte non trouvé, comme attendu.");
            }

            // Consulter tous les comptes
            Compte[] tousLesComptes = banqueStub.getComptes();
            System.out.println("--- Tous les comptes ---");
            for (Compte c : tousLesComptes) {
                System.out.println("Code: " + c.code + ", Solde: " + c.solde);
            }

            // Effectuer une conversion
            double montantConverti = banqueStub.conversion(75.0f);
            System.out.println("75 Euros = " + montantConverti + " DT");

        } catch (Exception e) {
            System.err.println("ERREUR: " + e);
            e.printStackTrace(System.err);
        }
    }
}