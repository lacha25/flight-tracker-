package ch.epfl.javions.aircraft;/*
 *	Author:      Lancelot Charvillat
 *	Date:
 */

import ch.epfl.javions.Preconditions;
import java.io.*;
import java.util.zip.ZipFile;
import static java.nio.charset.StandardCharsets.UTF_8;

/**
 * base de donnée de tous les aeronef ( contenus dans un fichier dont le nom est passé en parametre)
 */
public final class AircraftDatabase {
    private final String file;

    public AircraftDatabase(String fileName) {
        Preconditions.checkArgument(!fileName.isEmpty());
        file = fileName;
    }

    /**
     * @param address
     * @return renvoie les données de l'aeronef dont l'adresse OACI à été passée en parametre
     * renvoie null si l'adresse OACI ne correspond à aucun des aeronefs dans le fichier
     */
    public AircraftData get(IcaoAddress address) {
        String fileZipped = getClass().getResource("/aircraft.zip").getFile();
        try (ZipFile zip = new ZipFile(fileZipped);
             InputStream fileInput = zip.getInputStream(zip.getEntry(file));
             Reader fileUnbffered = new InputStreamReader(fileInput, UTF_8);
             BufferedReader fileBuffered = new BufferedReader(fileUnbffered)) {
            String line = "";
            while ((line = fileBuffered.readLine()) != null) {
                String[] lineSplit = line.split(",");
                if((address.string()).compareTo(lineSplit[0])<0)
                    return null;
                if (line.startsWith(address.string())) {
                    return new AircraftData(
                            new AircraftRegistration(lineSplit[1]),
                            new AircraftTypeDesignator(lineSplit[2]),
                            lineSplit[3],
                            new AircraftDescription(lineSplit[4]),
                            WakeTurbulenceCategory.of(lineSplit[5]));
                }

            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return null;

    }
}
