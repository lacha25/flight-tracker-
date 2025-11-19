package ch.epfl.javions.aircraft;
import ch.epfl.javions.Preconditions;
import java.io.*;
import java.util.Objects;
import java.util.zip.ZipFile;
import static java.nio.charset.StandardCharsets.UTF_8;

/**
 * base de donnée de tous les aeronef ( contenus dans un fichier dont le nom est passé en parametre)
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
 */
public final class AircraftDatabase {
    private final String file;

    /**
     * stocke l'addresse du fichier dans un attribut final de la classe
     * @param fileName addresse du fichier de la base de données
     * @throws IllegalArgumentException si le string passé en parametre est vide
     */
    public AircraftDatabase(String fileName) {

        file = Objects.requireNonNull(fileName);
    }

    /**
     *extrait le fichier correspondant au deux dernier chiffre de l'adresse OACI et recherche les données correspondant
     * à cette meme addresse dans ce fichier. Ces données sont ensuites regroupées dans un AircraftData .
     * @param address IcaoAddress qui est l'addresse OACI de l'aeronef
     * @return AircraftData qui correspond les données de l'aeronef dont l'adresse OACI à été passée en parametre
     * renvoie null si l'adresse OACI ne correspond à aucun des aeronefs dans le fichier
     */
    public AircraftData get(IcaoAddress address) throws IOException {
        String stringAddress=address.string();
        try (ZipFile zip = new ZipFile(file);
             InputStream fileInput = zip.getInputStream(zip.getEntry(stringAddress.
                     substring(stringAddress.length()-2)+".csv"));
             Reader fileUnbffered = new InputStreamReader(fileInput, UTF_8);
             BufferedReader fileBuffered = new BufferedReader(fileUnbffered)) {
            String line = "";
            while ((line = fileBuffered.readLine()) != null) {
                String[] lineSplit = line.split(",",-1);
                if((address.string()).compareTo(lineSplit[0])<0) {
                    return null;
                }
                if (line.startsWith(address.string())) {
                    return new AircraftData(
                            new AircraftRegistration(lineSplit[1]),
                            new AircraftTypeDesignator(lineSplit[2]),
                            lineSplit[3],
                            new AircraftDescription(lineSplit[4]),
                            WakeTurbulenceCategory.of(lineSplit[5]));
                }
            }
        }
        return null;

    }
}
