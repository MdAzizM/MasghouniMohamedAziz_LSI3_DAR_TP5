package Service;

import corbaBanque.Compte;
import corbaBanque.IBanqueRemotePOA;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class BanqueImpl extends IBanqueRemotePOA {
    private ConcurrentHashMap<Long, Compte> comptes = new ConcurrentHashMap<>();
    private long nextCode = 1;

    @Override
    public void creerCompte(Compte cpte) {
        cpte.code = Math.toIntExact(nextCode++); // Assign a new unique code
        comptes.put((long) cpte.code, cpte);
        System.out.println("Compte créé: Code=" + cpte.code + ", Solde=" + cpte.solde);
    }

    @Override
    public void verser(float mt, int code) {

    }

    @Override
    public void retirer(float mt, int code) {

    }

    @Override
    public Compte getCompte(int code) {
        return null;
    }
    public void verser(float mt, long code) {
        Compte c = comptes.get(code);
        if (c != null) {
            c.solde += mt;
            System.out.println("Versement de " + mt + "€ sur compte " + code + ". Nouveau solde: " + c.solde);
        } else {
            System.out.println("Compte " + code + " non trouvé.");
        }
    }

    public void retirer(float mt, long code) {
        Compte c = comptes.get(code);
        if (c != null && c.solde >= mt) {
            c.solde -= mt;
            System.out.println("Retrait de " + mt + "€ du compte " + code + ". Nouveau solde: " + c.solde);
        } else if (c != null) {
            System.out.println("Fonds insuffisants pour compte " + code + ". Solde actuel: " + c.solde);
        } else {
            System.out.println("Compte " + code + " non trouvé.");
        }
    }


    public Compte getCompte(long code) {
        Compte c = comptes.get(code);
        if (c != null) {
            System.out.println("Consultation compte " + code + ": Solde=" + c.solde);
            // Return the found account
            return c;
        } else {
            System.out.println("Compte " + code + " non trouvé.");
            // Create and return a "not found" Compte object
            Compte notFoundCompte = new Compte();
            notFoundCompte.code = -1; // Indicate account not found with a special code
            notFoundCompte.solde = 0.0f;
            return notFoundCompte;
            // A more robust solution would be to define a custom exception in IDL
            // e.g., exception CompteNotFound {};
            // and then throw CompteNotFound here.
        }
    }

    @Override
    public Compte[] getComptes() {
        List<Compte> allComptes = new ArrayList<>(comptes.values());
        System.out.println("Liste de tous les comptes consultée.");
        return allComptes.toArray(new Compte[0]);
    }

    @Override
    public double conversion(float mt) {
        // Simple conversion rate for example
        double dinarTunisien = mt * 3.3; // Example rate: 1 Euro = 3.3 TND
        System.out.println("Conversion de " + mt + "€ en " + dinarTunisien + " DT.");
        return dinarTunisien;
    }
}