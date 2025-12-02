package gui;
import javax.swing.*;
import gui.components.BarChart;

import javax.swing.table.DefaultTableModel;

import utils.FileUtils;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
public class Main {

	public static void main(String[] args) {
		// Pour une meilleure apparence
		SwingUtilities.invokeLater(() -> new Main().createUI());
	}
	public void createUI() {
		JFrame frame = new JFrame("Exemple JTable");
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setSize(900, 800);
		frame.setLocationRelativeTo(null);

		Container container = frame.getContentPane();
		container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));

		// Titre
		JLabel title = new JLabel("Liste des mesures effectuées par les capteurs");
		title.setFont(new Font("Times New Roman", Font.BOLD, 22));
		title.setAlignmentX(Component.CENTER_ALIGNMENT);
		title.setBorder(BorderFactory.createEmptyBorder(10, 0, 15, 0));
		container.add(title);

		// ---------- TABLEAU ----------
		String[] colonnes = {"ID", "VILLE", "DATE", "HEURE", "GAZ", "VALEUR"};
		DefaultTableModel model = new DefaultTableModel(colonnes, 0);
		ArrayList<String[]> capteurs = FileUtils.capteursGetter();

		// ---------- SECTION FILTRE ----------
		JPanel filterSection = new JPanel();
		filterSection.setLayout(new BoxLayout(filterSection, BoxLayout.X_AXIS));
		filterSection.setBorder(BorderFactory.createTitledBorder("Filtres"));
		filterSection.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

		// ----- LABEL + CHAMP SEUIL -----
		JPanel seuilPanel = new JPanel();
		seuilPanel.setLayout(new BoxLayout(seuilPanel, BoxLayout.Y_AXIS));
		seuilPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

		JLabel seuilLabel = new JLabel("Valeur seuil :");
		JTextField seuilValue = new JTextField();
		seuilValue.setMaximumSize(new Dimension(120, 25));

		seuilPanel.add(seuilLabel);
		seuilPanel.add(seuilValue);

		// ----- LABEL + LISTE DÉROULANTE CAPTEURS -----
		JPanel capteurPanel = new JPanel();
		capteurPanel.setLayout(new BoxLayout(capteurPanel, BoxLayout.Y_AXIS));
		capteurPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

		JLabel capteurLabel = new JLabel("Capteur :");

		JComboBox<String> combo = new JComboBox<>();
		combo.addItem("Tous les capteurs");
		for (String[] cap : capteurs) {
			combo.addItem(cap[0]); // ID du capteur
		}
		combo.setMaximumSize(new Dimension(150, 25));

		capteurPanel.add(capteurLabel);
		capteurPanel.add(combo);

		// ----- LABEL + LISTE DÉROULANTE Gaz -----
		JPanel gazPanel = new JPanel();
		gazPanel.setLayout(new BoxLayout(gazPanel, BoxLayout.Y_AXIS));
		gazPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

		JLabel gazLabel = new JLabel("Gaz :");

		JComboBox<String> comboGaz = new JComboBox<>();
		comboGaz.addItem("Tous les gaz");
		for (String[] cap : capteurs) {
			comboGaz.addItem(cap[3]); // ID du capteur
		}
		comboGaz.setMaximumSize(new Dimension(150, 25));

		gazPanel.add(gazLabel);
		gazPanel.add(comboGaz);

		// ----- HISTORIGRAMME -----
		JPanel chartPanel = new JPanel();
		chartPanel.setLayout(new BorderLayout());
		chartPanel.setPreferredSize(new Dimension(900, 250)); 
		chartPanel.setBorder(BorderFactory.createTitledBorder("Histogramme des mesures"));
		chartPanel.add(new JLabel("Veuillez sélectionner un capteur pour afficher l'histogramme."), BorderLayout.CENTER);

		// ----- BOUTON APPLIQUER -----
		JPanel applyPanel = new JPanel();
		applyPanel.setLayout(new BoxLayout(applyPanel, BoxLayout.Y_AXIS));
		applyPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

		JLabel applyLabel = new JLabel("Appliquer les filtres :");
		JButton apply = new JButton("Appliquer");

		apply.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {

				int seuil = 0;

				try {
					String texte = seuilValue.getText().trim();
					if (!texte.isEmpty()) {
						seuil = Integer.parseInt(texte);
					}
				} catch (NumberFormatException ex) {
					JOptionPane.showMessageDialog(frame,
							"Erreur : la valeur seuil doit être un entier !",
							"Valeur invalide",
							JOptionPane.ERROR_MESSAGE
							);
					return;
				}

				String villeId = (String) combo.getSelectedItem();
				String gazName = (String) comboGaz.getSelectedItem();
				// Mise à jour de l'histogramme si un capteur spécifique est choisi
				if (!villeId.equals("Tous les capteurs")) {
					updateChart(chartPanel, villeId);
				} else {
					chartPanel.removeAll();
					chartPanel.add(new JLabel("Veuillez sélectionner un capteur pour afficher l'histogramme."), BorderLayout.CENTER);
					chartPanel.revalidate();
					chartPanel.repaint();
				}

				boolean filtrerCapteur = true;
				boolean filtrerGaz = true;

				if (villeId == null || villeId.equals("Tous les capteurs")) {
					filtrerCapteur = false;
				}
				if (gazName == null || gazName.equals("Tous les gaz")) {
					filtrerGaz = false;
				}
				model.setRowCount(0); // on vide entièrement le tableau

				try (BufferedReader reader = new BufferedReader(
						new FileReader("C:\\Users\\Admin\\eclipse-workspace\\APP9\\data/valeurs.csv")
						)) {

					String line;
					while ((line = reader.readLine()) != null) {

						String[] values = line.split(";");
						if (values.length < 6) continue;

						String id = values[0];
						String jour = values[1];
						String mois = values[2];
						String annee = values[3];
						String heure = values[4];
						String valeur = values[5];

						int val;
						try {
							val = Integer.parseInt(valeur);
						} catch (NumberFormatException ex) {
							continue;
						}

						if (val < seuil) continue;

						if (filtrerCapteur && !id.equals(villeId)) continue;


						String ville = "--";
						String gaz = "--";

						for (String[] cap : capteurs) {
							if (cap[0].equals(id)) {
								ville = cap[1] + " -- " + cap[2];
								gaz = cap[3];
							}
						}
						if (filtrerGaz && !gaz.equals(gazName)) continue;

						String date = jour + "/" + mois + "/" + annee;

						model.addRow(new Object[]{
								id, ville, date, heure, gaz, valeur
						});
					}

				} catch (Exception ex) {
					ex.printStackTrace();
				}
			}
		});

		applyPanel.add(applyLabel);
		applyPanel.add(apply);

		// ----- BOUTON EXPORT -----
		JPanel exportPanel = new JPanel();
		exportPanel.setLayout(new BoxLayout(exportPanel, BoxLayout.Y_AXIS));
		exportPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

		JLabel exportLabel = new JLabel("Exporter résultat :");
		JButton exportBtn = new JButton("Exporter");

		exportBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {

				int seuil = 0;

				try {
					String texte = seuilValue.getText().trim();
					if (!texte.isEmpty()) {
						seuil = Integer.parseInt(texte);
					}
				} catch (NumberFormatException ex) {
					JOptionPane.showMessageDialog(frame,
							"Erreur : la valeur seuil doit être un entier !",
							"Valeur invalide",
							JOptionPane.ERROR_MESSAGE
							);
					return; // on arrête l'action
				}

				String villeId = (String) combo.getSelectedItem();
				String gaz = (String) comboGaz.getSelectedItem();

				if (villeId == null || villeId.equals("Tous les capteurs")) {
					villeId = "";
				}
				if (gaz == null || gaz.equals("Tous les gaz")) {
					gaz = "";
				}

				int result = FileUtils.exportData(capteurs, seuil, villeId, gaz);
				if(result == 0) {
					JOptionPane.showMessageDialog(frame,
							"Export réalisé avec succès !",
							"Succès",
							JOptionPane.INFORMATION_MESSAGE
							);
				}else {
					JOptionPane.showMessageDialog(frame,
							"Problème lors de l'export",
							"Echec",
							JOptionPane.INFORMATION_MESSAGE
							);
				}

			}
		});
		exportPanel.add(exportLabel);
		exportPanel.add(exportBtn);

		// Ajout de tous les panels dans la section filtre
		filterSection.add(seuilPanel);
		filterSection.add(capteurPanel);
		filterSection.add(gazPanel);
		filterSection.add(applyPanel);
		filterSection.add(exportPanel);

		container.add(filterSection);



		try (BufferedReader reader = new BufferedReader(
				new FileReader("C:\\Users\\Admin\\eclipse-workspace\\APP9\\data/valeurs.csv"))) {

			String line;
			while ((line = reader.readLine()) != null) {

				String[] values = line.split(";");

				String id = values[0];
				String jour = values[1];
				String mois = values[2];
				String annee = values[3];
				String heure = values[4];
				String valeur = values[5];

				String ville = "--";
				String gaz = "--";

				for (String[] cap : capteurs) {
					if (cap[0].equals(id)) {
						ville = cap[1] + " -- " + cap[2];
						gaz = cap[3];
					}
				}

				String date = jour + "/" + mois + "/" + annee;

				model.addRow(new Object[]{
						id, ville, date, heure, gaz, valeur
				});
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		container.add(chartPanel);

		JTable table = new JTable(model);
		JScrollPane scrollPane = new JScrollPane(table);
		scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		container.add(scrollPane);

		frame.setVisible(true);
	}

	private static void updateChart(JPanel chartPanel, String capteurId) {

		// On charge toutes les mesures pour ce capteur
		ArrayList<Integer> valeurs = new ArrayList<>();
		ArrayList<String> heures = new ArrayList<>();

		try (BufferedReader reader = new BufferedReader(
				new FileReader("C:\\Users\\Admin\\eclipse-workspace\\APP9\\data/valeurs.csv")
				)) {

			String line;
			while ((line = reader.readLine()) != null) {

				String[] values = line.split(";");
				if (values.length < 6) continue;

				String id = values[0];
				String heure = values[4];
				String valeur = values[5];

				if (!id.equals(capteurId)) continue;

				try {
					valeurs.add(Integer.parseInt(valeur));
					heures.add(heure);
				} catch (Exception ignored) {}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		if (valeurs.isEmpty()) {
			chartPanel.removeAll();
			chartPanel.add(new JLabel("Aucune donnée disponible pour ce capteur."), BorderLayout.CENTER);
			chartPanel.revalidate();
			chartPanel.repaint();
			return;
		}

		// Convertir en tableau
		int[] valArray = valeurs.stream().mapToInt(i -> i).toArray();
		String[] lblArray = heures.toArray(new String[0]);

		BarChart chart = new BarChart(valArray, lblArray);

		chartPanel.removeAll();
		chartPanel.add(chart, BorderLayout.CENTER);
		chartPanel.revalidate();
		chartPanel.repaint();
	}

}
