package utilisateurs;

import java.util.ArrayList;
import java.util.List;

public class GestionProfils {

    private List<ProfilUtilisateur> profils;

    private ProfilUtilisateur profilActuel;

    public GestionProfils() {

        profils = new ArrayList<>();
        profilActuel = null;
    }

    // Création d'un nouveau profil
    public ProfilUtilisateur creerProfil(
            String pseudo, char[] motDePasse) {

        if (pseudo == null || pseudo.isBlank()) {
            throw new IllegalArgumentException(
                    "Le pseudo ne peut pas être vide.");
        }

        pseudo = pseudo.trim();

        if (motDePasse == null || motDePasse.length < 4) {
            throw new IllegalArgumentException(
                    "Le mot de passe doit contenir au moins 4 caractères.");
        }

        if (rechercherProfil(pseudo) != null) {
            throw new IllegalArgumentException(
                    "Ce pseudo existe déjà.");
        }

        int nouvelId = 1;

        for (ProfilUtilisateur profil : profils) {

            if (profil.getId() >= nouvelId) {
                nouvelId = profil.getId() + 1;
            }
        }

        ProfilUtilisateur nouveauProfil =
                new ProfilUtilisateur(
                        nouvelId, pseudo, motDePasse);

        profils.add(nouveauProfil);

        return nouveauProfil;
    }

    // Recherche d'un profil par pseudonyme
    public ProfilUtilisateur rechercherProfil(String pseudo) {

        if (pseudo == null) {
            return null;
        }

        for (ProfilUtilisateur profil : profils) {

            if (profil.getPseudo().equalsIgnoreCase(
                    pseudo.trim())) {

                return profil;
            }
        }

        return null;
    }

    // Connexion avec pseudonyme et mot de passe
    public boolean connecterProfil(
            String pseudo, char[] motDePasse) {

        ProfilUtilisateur profil = rechercherProfil(pseudo);

        if (profil == null
                || !profil.verifierMotDePasse(motDePasse)) {

            return false;
        }

        profilActuel = profil;

        return true;
    }

    // Déconnexion
    public void deconnecterProfil() {

        profilActuel = null;
    }

    // Suppression d'un profil
    public boolean supprimerProfil(int id) {

        for (ProfilUtilisateur profil : profils) {

            if (profil.getId() == id) {

                if (profil == profilActuel) {
                    profilActuel = null;
                }

                profils.remove(profil);

                return true;
            }
        }

        return false;
    }

    // Ajout d'un profil chargé depuis le JSON
    public void ajouterProfil(ProfilUtilisateur profil) {

        if (profil == null) {
            return;
        }

        if (rechercherProfil(profil.getPseudo()) != null) {
            return;
        }

        profils.add(profil);
    }

    public ProfilUtilisateur getProfilActuel() {
        return profilActuel;
    }

    public List<ProfilUtilisateur> getProfils() {
        return new ArrayList<>(profils);
    }
}