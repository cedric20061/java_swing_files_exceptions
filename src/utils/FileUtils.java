package utils;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class FileUtils {
	public static ArrayList<String[]> capteursGetter(){
		String line;
		FileReader fileReader;
		BufferedReader reader;
		ArrayList<String[]> capteurs = new ArrayList<>();

		try {
			fileReader = new FileReader("C:\\Users\\Admin\\eclipse-workspace\\APP9\\data/capteurs.csv");
			reader = new BufferedReader(fileReader);
			while((line = reader.readLine()) != null) {
				capteurs.add(line.split(";"));
			}
			reader.close();
		} catch (Exception e) {
			System.out.println("Erreur lecture capteurs.csv !");
			return null;
		}
		return capteurs;
	}
	public static int exportData(ArrayList<String[]>capteurs, int seuil, String villeId, String gaz) {

	    // Sécurité : seuil jamais négatif
	    if (seuil < 0) seuil = 0;

	    // Sécurité : si villeId vide → pas de filtre capteur
	    boolean filtrerCapteur = (villeId != null && !villeId.isBlank());
	    boolean filtrerGaz = (gaz != null && !gaz.isBlank());
	    String timestampIso = LocalDateTime.now()
	            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH-mm-ss"));

	    String filename = "C:\\Users\\Admin\\eclipse-workspace\\APP9\\data\\backups\\sauvegarde_"
	            + (villeId.isBlank() ? "ALL" : villeId)
	            + "_" + (gaz.isBlank() ? "AllGAZ": gaz)
	            + "_" + seuil + "_"
	            + timestampIso + ".txt";

	    try (
	        FileWriter fw = new FileWriter(filename);
	        BufferedReader reader = new BufferedReader(
	            new FileReader("C:\\Users\\Admin\\eclipse-workspace\\APP9\\data\\valeurs.csv")
	        )
	    ) {
	        String line;
	        while ((line = reader.readLine()) != null) {

	            String[] data = line.split(";");
	            if (data.length < 6) continue; // sécurité anti-ligne mal formée

	            // Sécurité parse
	            int valeur;
	            try {
	                valeur = Integer.parseInt(data[5]);
	            } catch (NumberFormatException ex) {
	                continue; // Skip si donnée corrompue
	            }

	            boolean okSeuil = valeur >= seuil;
	            boolean okCapteur = !filtrerCapteur || villeId.equals(data[0]);
	            String gazName = "";
	            for (String[] cap : capteurs) {
					if (cap[0].equals(data[0])) {
						gazName = cap[3];
					}
				}
	            boolean okGaz = !filtrerGaz || gaz.equals(gazName);
	            if (okSeuil && okCapteur && okGaz) {
	                fw.write(line + "\n");
	            }
	        }

	    } catch (IOException e) {
	        System.out.println("Erreur lors de la création du fichier !");
	        e.printStackTrace();
	        return 1;
	    }
	    return 0;
	}

}
