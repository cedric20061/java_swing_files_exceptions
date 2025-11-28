package console;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;

import utils.FileUtils;

public class Main {

	public static void main(String[] args) {
		ArrayList<String[]> capteurs = FileUtils.capteursGetter();
		Scanner sc = new Scanner(System.in);

		while (true) {
			System.out.println("\n================= MENU PRINCIPAL =================");
			System.out.println("1 - Afficher toutes les mesures");
			System.out.println("2 - Afficher les mesures d’un capteur");
			System.out.println("3 - Quitter");
			System.out.print("Votre choix : ");

			int choix = sc.nextInt();
			sc.nextLine();

			switch(choix) {
			case 1:
				afficherToutesMesures(capteurs, "C:\\Users\\Admin\\eclipse-workspace\\APP9\\data/valeurs.csv");
				break;

			case 2:
				afficherParCapteur(capteurs, "C:\\Users\\Admin\\eclipse-workspace\\APP9\\data/valeurs.csv", sc);
				break;

			case 3:
				System.out.println("Au revoir !");
				return;

			default:
				System.out.println("Choix invalide !");
			}
		}
	}
	public static void afficherToutesMesures(ArrayList<String[]> capteurs, String pathMeasures) {

		System.out.printf("%-10s %-40s %-12s %-8s %-30s %-8s\n",
				"ID", "VILLE", "DATE", "HEURE", "GAZ", "VALEUR");
		System.out.println("-----------------------------------------------------------------------------------------------------------------");

		try  {
			BufferedReader reader = new BufferedReader(new FileReader(pathMeasures));
			String line;
			while ((line = reader.readLine()) != null) {
				String[] data = line.split(";");

				String id = data[0];
				String jour = data[1];
				String mois = data[2];
				String annee = data[3];
				String heure = data[4];
				String valeur = data[5];

				String ville = "--";
				String gaz = "--";

				for (String[] cap : capteurs) {
					if (cap[0].equals(id)) {
						ville = cap[1] + " -- " + cap[2];
						gaz = cap[3];
					}
				}

				String date = jour + "/" + mois + "/" + annee;

				System.out.printf("%-10s %-40s %-12s %-8s %-30s %-8s\n",
						id, ville, date, heure + "h", gaz, valeur);
			}
			reader.close();

		} catch (IOException e) {
			System.out.println("Erreur de lecture du fichier measures !");
		}
	}

	public static void afficherParCapteur(ArrayList<String[]> capteurs, String pathMeasures, Scanner sc) {

		System.out.println("\n===== LISTE DES CAPTEURS =====");
		for (int i = 0; i < capteurs.size(); i++) {
			System.out.println((i + 1) + " - " + capteurs.get(i)[0]);
		}

		System.out.print("Sélectionnez le numéro du capteur : ");
		int choix = sc.nextInt();
		sc.nextLine();

		if (choix < 1 || choix > capteurs.size()) {
			System.out.println("Numéro invalide !");
			return;
		}

		String idChoisi = capteurs.get(choix - 1)[0];
		String gaz = capteurs.get(choix - 1)[3];

		// Demander seuil
		System.out.print("Voulez-vous entrer une valeur seuil ? (O/N) : ");
		String rep = sc.nextLine().trim().toUpperCase();

		Integer seuil = null;
		if (rep.equals("O")) {
			System.out.print("Entrez la valeur seuil : ");
			seuil = sc.nextInt();
			sc.nextLine();
		}

		// Demander sauvegarde
		System.out.print("Voulez-vous sauvegarder les résultats dans un fichier ? (O/N) : ");
		String save = sc.nextLine().trim().toUpperCase();
		System.out.println("\n===== MESURES DU CAPTEUR " + idChoisi + " =====");

		double somme = 0;
		int count = 0;

		FileWriter fw = null;
		String filename = null;

		// Si sauvegarde demandée, on ouvre tout de suite le fichier
		if (save.equals("O")) {
			String timestampIso = LocalDateTime.now()
					.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH-mm-ss"));

			filename = "C:\\Users\\Admin\\eclipse-workspace\\APP9\\data\\backups\\sauvegarde_"
					+ idChoisi + "_" + timestampIso + ".txt";

			try {
				fw = new FileWriter(filename); // fichier ouvert UNE seule fois
			} catch (IOException e) {
				System.out.println("Erreur lors de la création du fichier !");
				fw = null;
			}
		}

		try (BufferedReader reader = new BufferedReader(new FileReader(pathMeasures))) {
			String line;

			while ((line = reader.readLine()) != null) {
				String[] m = line.split(";");

				if (!m[0].equals(idChoisi)) continue;

				int valeur = Integer.parseInt(m[5]);

				if (seuil != null && valeur < seuil) continue;

				String date = m[1] + "/" + m[2] + "/" + m[3];

				String ligne = String.format("%-10s %-12s %-8s %-8s\n",
						idChoisi, date, m[4] + "h", m[5]);

				System.out.print(ligne);

				// sauvegarde au fil de l'eau
				if (fw != null) {
					fw.write(line + "\n");
				}

				somme += valeur;
				count++;
			}

		} catch (IOException e) {
			System.out.println("Erreur de lecture du fichier measures !");
		}

		// fermeture du fichier si ouvert
		if (fw != null) {
			try {
				fw.close();
				if (count > 0) {
					System.out.println("Données sauvegardées dans : " + filename);
				}
			} catch (IOException e) {
				System.out.println("Erreur lors de la fermeture du fichier !");
			}
		}

		// Calcul moyenne
		if (count > 0) {
			double moyenne = somme / count;
			System.out.println("\nMoyenne des valeurs : " + moyenne);
		} else {
			System.out.println("Aucune mesure trouvée.");
		}

	}


}
