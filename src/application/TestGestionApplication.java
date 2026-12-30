package application;

import utilisateurs.ProfilUtilisateur;
import scores.Score;

public class TestGestionApplication {


    	public static void main(String[] args) {

    	    GestionApplication app = new GestionApplication();

    	    System.out.println("=== TEST DU RECHARGEMENT ===");

    	    System.out.println("Nombre de profils chargés : "
    	            + app.getGestionProfils().getProfils().size());

    	    System.out.println("Nombre de scores chargés : "
    	            + app.getGestionScores().getTousLesScores().size());

    	    ProfilUtilisateur kevin =
    	            app.getGestionProfils().rechercherProfil("Kevin");

    	    if (kevin != null) {
    	        System.out.println("Profil Kevin retrouvé !");
    	        System.out.println("Nombre de QCM : "
    	                + app.getGestionScores().getNombreQCM(kevin.getId()));
    	    } else {
    	        System.out.println("Profil Kevin introuvable !");
    	    }
    }
}