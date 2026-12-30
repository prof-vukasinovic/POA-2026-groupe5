package utilisateurs;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.security.GeneralSecurityException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class ProfilUtilisateur {

    private int id;
    private String pseudo;

    private String sel;
    private String empreinteMotDePasse;

    private int scoreTotal;
    private int nombreQCMEffectues;

    public ProfilUtilisateur(int id, String pseudo, char[] motDePasse) {

        if (pseudo == null || pseudo.isBlank()) {
            throw new IllegalArgumentException(
                "Le pseudo ne peut pas être vide."
            );
        }

        if (motDePasse == null || motDePasse.length < 4) {
            throw new IllegalArgumentException(
                "Le mot de passe doit contenir au moins 4 caractères."
            );
        }

        this.id = id;
        this.pseudo = pseudo.trim();
        this.scoreTotal = 0;
        this.nombreQCMEffectues = 0;

        byte[] selAleatoire = new byte[16];
        new SecureRandom().nextBytes(selAleatoire);

        this.sel = Base64.getEncoder()
                .encodeToString(selAleatoire);

        this.empreinteMotDePasse = Base64.getEncoder()
                .encodeToString(calculerEmpreinte(
                        motDePasse, selAleatoire));
    }

    private static byte[] calculerEmpreinte(
            char[] motDePasse, byte[] sel) {

        PBEKeySpec spec = new PBEKeySpec(
                motDePasse, sel, 600000, 256);

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256");

            return factory.generateSecret(spec).getEncoded();

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(
                    "Erreur de protection du mot de passe.", e);

        } finally {
            spec.clearPassword();
        }
    }

    public boolean verifierMotDePasse(char[] motDePasse) {

        if (motDePasse == null || motDePasse.length < 4
                || sel == null || empreinteMotDePasse == null) {
            return false;
        }

        byte[] selDecode = Base64.getDecoder().decode(sel);

        byte[] empreinteAttendue = Base64.getDecoder()
                .decode(empreinteMotDePasse);

        byte[] empreinteSaisie =
                calculerEmpreinte(motDePasse, selDecode);

        return MessageDigest.isEqual(
                empreinteAttendue, empreinteSaisie);
    }

    public int getId() {
        return id;
    }

    public String getPseudo() {
        return pseudo;
    }

    public int getScoreTotal() {
        return scoreTotal;
    }

    public int getNombreQCMEffectues() {
        return nombreQCMEffectues;
    }

    public void ajouterResultat(int score) {
        this.scoreTotal += score;
        this.nombreQCMEffectues++;
    }

    public void setPseudo(String pseudo) {

        if (pseudo == null || pseudo.isBlank()) {
            throw new IllegalArgumentException(
                    "Le pseudo ne peut pas être vide.");
        }

        this.pseudo = pseudo.trim();
    }

    @Override
    public String toString() {
        return pseudo;
    }
}