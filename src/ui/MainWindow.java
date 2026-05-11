package ui;

import dao.ClasseDAO;
import dao.CoursDAO;
import dao.EtudiantDAO;
import dao.PresenceDAO;
import dao.SeanceDAO;
import model.Classe;
import model.Cours;
import model.Etudiant;
import model.Professeur;
import model.Seance;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;

public class MainWindow extends JFrame {

    private final Professeur professeur;
    private final EtudiantDAO etudiantDAO;
    private final ClasseDAO classeDAO;
    private final CoursDAO coursDAO;
    private final SeanceDAO seanceDAO;
    private final PresenceDAO presenceDAO;

    private DefaultTableModel etudiantModel;
    private DefaultTableModel presenceModel;
    private JTextArea coursArea;
    private JTextArea rapportArea;
    private JTextField nomField;
    private JTextField prenomField;
    private JTextField emailField;
    private JTextField codeField;
    private JComboBox<Classe> classeBox;
    private JComboBox<Etudiant> etudiantBox;
    private JComboBox<Seance> seanceBox;
    private JComboBox<String> statutBox;

    public MainWindow(Professeur professeur) {
        this.professeur = professeur;
        this.etudiantDAO = new EtudiantDAO();
        this.classeDAO = new ClasseDAO();
        this.coursDAO = new CoursDAO();
        this.seanceDAO = new SeanceDAO();
        this.presenceDAO = new PresenceDAO();

        setTitle("Gestion des presences - " + professeur.getPrenom() + " " + professeur.getNom());
        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Etudiants", buildEtudiantsPanel());
        tabs.add("Presences", buildPresencesPanel());
        tabs.add("Cours", buildCoursPanel());
        tabs.add("Rapports", buildRapportsPanel());

        add(tabs);

        chargerEtudiants();
        chargerClasses();
        chargerCours();
        chargerSeances();
        chargerPresences();
        chargerRapport();
    }

    private JPanel buildEtudiantsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        etudiantModel = new DefaultTableModel(new String[]{"Code", "Nom", "Prenom", "Email"}, 0);
        JTable table = new JTable(etudiantModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));
        nomField = new JTextField();
        prenomField = new JTextField();
        emailField = new JTextField();
        codeField = new JTextField();
        classeBox = new JComboBox<>();

        form.add(new JLabel("Nom"));
        form.add(nomField);
        form.add(new JLabel("Prenom"));
        form.add(prenomField);
        form.add(new JLabel("Email"));
        form.add(emailField);
        form.add(new JLabel("Code etudiant"));
        form.add(codeField);
        form.add(new JLabel("Classe"));
        form.add(classeBox);

        JButton addButton = new JButton("Ajouter etudiant");
        addButton.addActionListener(event -> ajouterEtudiant());
        form.add(new JLabel(""));
        form.add(addButton);

        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildPresencesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        presenceModel = new DefaultTableModel(new String[]{"Code", "Etudiant", "Date", "Statut"}, 0);
        JTable table = new JTable(presenceModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        etudiantBox = new JComboBox<>();
        seanceBox = new JComboBox<>();
        statutBox = new JComboBox<>(new String[]{"Present", "Absent", "Retard", "Justifie"});

        form.add(new JLabel("Etudiant"));
        form.add(etudiantBox);
        form.add(new JLabel("Seance"));
        form.add(seanceBox);
        form.add(new JLabel("Statut"));
        form.add(statutBox);

        JButton saveButton = new JButton("Enregistrer presence");
        saveButton.addActionListener(event -> enregistrerPresence());
        form.add(new JLabel(""));
        form.add(saveButton);

        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildCoursPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        coursArea = new JTextArea();
        coursArea.setEditable(false);
        panel.add(new JScrollPane(coursArea), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildRapportsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        rapportArea = new JTextArea();
        rapportArea.setEditable(false);
        panel.add(new JScrollPane(rapportArea), BorderLayout.CENTER);
        return panel;
    }

    private void chargerEtudiants() {
        etudiantModel.setRowCount(0);
        etudiantBox.removeAllItems();

        List<Etudiant> etudiants = etudiantDAO.getAllEtudiants();
        for (Etudiant etudiant : etudiants) {
            etudiantModel.addRow(new Object[]{
                    etudiant.getCodeEtudiant(),
                    etudiant.getNom(),
                    etudiant.getPrenom(),
                    etudiant.getEmail()
            });
            etudiantBox.addItem(etudiant);
        }
    }

    private void chargerClasses() {
        classeBox.removeAllItems();
        List<Classe> classes = classeDAO.getAllClasses();
        for (Classe classe : classes) {
            classeBox.addItem(classe);
        }
    }

    private void chargerCours() {
        coursArea.setText("");
        List<Cours> coursList = coursDAO.getAllCours();
        for (Cours cours : coursList) {
            coursArea.append("Cours : " + cours.getNom() + "\n");
            coursArea.append("Jour : " + cours.getJour() + "\n");
            coursArea.append("Heure : " + cours.getHeure() + "\n");
            coursArea.append("--------------------------\n");
        }
    }

    private void chargerSeances() {
        seanceBox.removeAllItems();
        List<Seance> seances = seanceDAO.getAllSeances();
        for (Seance seance : seances) {
            seanceBox.addItem(seance);
        }
    }

    private void chargerPresences() {
        presenceModel.setRowCount(0);
        List<String[]> lignes = presenceDAO.getPresencesPourTable();
        for (String[] ligne : lignes) {
            presenceModel.addRow(ligne);
        }
    }

    private void chargerRapport() {
        rapportArea.setText("");
        List<Etudiant> etudiants = etudiantDAO.getAllEtudiants();

        for (Etudiant etudiant : etudiants) {
            rapportArea.append(etudiant.getPrenom() + " " + etudiant.getNom() + "\n");
            rapportArea.append("Code : " + etudiant.getCodeEtudiant() + "\n");
            rapportArea.append("--------------------------\n");
        }
    }

    private void ajouterEtudiant() {
        if (nomField.getText().trim().isEmpty()
                || prenomField.getText().trim().isEmpty()
                || codeField.getText().trim().isEmpty()
                || classeBox.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Remplis les champs importants.");
            return;
        }

        Classe classe = (Classe) classeBox.getSelectedItem();
        Etudiant etudiant = new Etudiant();
        etudiant.setNom(nomField.getText().trim());
        etudiant.setPrenom(prenomField.getText().trim());
        etudiant.setEmail(emailField.getText().trim());
        etudiant.setCodeEtudiant(codeField.getText().trim());
        etudiant.setIdClasse(classe.getIdClasse());

        etudiantDAO.addEtudiant(etudiant);
        chargerEtudiants();
        viderFormulaireEtudiant();
        JOptionPane.showMessageDialog(this, "Etudiant ajoute.");
    }

    private void enregistrerPresence() {
        Etudiant etudiant = (Etudiant) etudiantBox.getSelectedItem();
        Seance seance = (Seance) seanceBox.getSelectedItem();
        String statut = (String) statutBox.getSelectedItem();

        if (etudiant == null || seance == null || statut == null) {
            JOptionPane.showMessageDialog(this, "Choisis un etudiant, une seance et un statut.");
            return;
        }

        presenceDAO.addPresence(etudiant.getIdEtudiant(), seance.getIdSeance(), statut);
        chargerPresences();
        JOptionPane.showMessageDialog(this, "Presence enregistree.");
    }

    private void viderFormulaireEtudiant() {
        nomField.setText("");
        prenomField.setText("");
        emailField.setText("");
        codeField.setText("");
    }
}
