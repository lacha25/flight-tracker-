package ch.epfl.javions.aircraft;/*
 *	Author:      Lancelot Charvillat
 *	Date:
 */

import ch.epfl.javions.Preconditions;

import java.io.*;
import java.util.Objects;
import java.util.zip.ZipFile;

import static java.nio.charset.StandardCharsets.UTF_8;

public final class AircraftDatabase {
    private String file;

    public AircraftDatabase(String fileName) {
        Preconditions.checkArgument(!fileName.isEmpty());
        file = fileName;
    }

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
