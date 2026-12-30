package application;

import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.Arrays;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class PanelProfils extends JPanel {

    private GestionApplication application;

    private JTextField champPseudo;
    private JPasswordField champMotDePasse;

    public PanelProfils(GestionApplication application) {

        this.application = application;

        // Centrer le formulaire
        setLayout(new GridBagLayout());

        JPanel formulaire = new JPanel(
                new GridLayout(0, 1, 10, 10));

        formulaire.setBorder(
                BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // Titre
        JLabel titre = new JLabel(
                "Apprendre le Java",
                SwingConstants.CENTER);

        titre.setFont(new Font("Arial", Font.BOLD, 28));

        // Champs de saisie
        champPseudo = new JTextField(22);

        champMotDePasse = new JPasswordField(22);

        // Case à cocher pour afficher le mot de passe
        JCheckBox afficherMotDePasse =
                new JCheckBox("Afficher le mot de passe");

        char caractereMasque = champMotDePasse.getEchoChar();

        afficherMotDePasse.addActionListener(e -> {

            if (afficherMotDePasse.isSelected()) {

                champMotDePasse.setEchoChar((char) 0);

            } else {

                champMotDePasse.setEchoChar(caractereMasque);
            }
        });

        // Boutons
        JButton connexion = new JButton("Se connecter");

        JButton inscription = new JButton("Créer un compte");

        // Construction du formulaire
        formulaire.add(titre);

        formulaire.add(new JLabel("Pseudonyme :"));
        formulaire.add(champPseudo);

        formulaire.add(new JLabel("Mot de passe :"));
        formulaire.add(champMotDePasse);

        formulaire.add(afficherMotDePasse);

        formulaire.add(connexion);
        formulaire.add(inscription);

        add(formulaire);

        // Actions
        connexion.addActionListener(e -> {

            connecterProfil();

            if (application.getGestionProfils()
                    .getProfilActuel() != null) {

                afficherMotDePasse.setSelected(false);

                champMotDePasse.setEchoChar(caractereMasque);
            }
        });

        inscription.addActionListener(e -> creerProfil());

        // Connexion avec la touche Entrée
        champMotDePasse.addActionListener(
                e -> connexion.doClick());
    }

    // Création d'un compte
    private void creerProfil() {

        String pseudo = champPseudo.getText().trim();

        char[] motDePasse = champMotDePasse.getPassword();

        try {

            application.getGestionProfils()
                    .creerProfil(pseudo, motDePasse);

            application.sauvegarderDonnees();

            JOptionPane.showMessageDialog(
                    this,
                    "Compte créé avec succès !\n"
                    + "Vous pouvez maintenant vous connecter."
            );

            champMotDePasse.setText("");

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );

        } finally {

            Arrays.fill(motDePasse, '\0');
        }
    }

    // Connexion à un compte
    private void connecterProfil() {

        String pseudo = champPseudo.getText().trim();

        char[] motDePasse = champMotDePasse.getPassword();

        try {

            if (pseudo.isEmpty()) {

                throw new IllegalArgumentException(
                        "Veuillez saisir un pseudonyme.");
            }

            if (motDePasse.length < 4) {

                throw new IllegalArgumentException(
                        "Le mot de passe doit contenir "
                        + "au moins 4 caractères.");
            }

            boolean connexionReussie =
                    application.getGestionProfils()
                            .connecterProfil(pseudo, motDePasse);

            if (!connexionReussie) {

                throw new IllegalArgumentException(
                        "Pseudonyme ou mot de passe incorrect.");
            }

            champPseudo.setText("");
            champMotDePasse.setText("");

            application.getFenetre()
                    .afficherEcran("accueil");

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Erreur de connexion",
                    JOptionPane.ERROR_MESSAGE
            );

        } finally {

            Arrays.fill(motDePasse, '\0');
        }
    }
}