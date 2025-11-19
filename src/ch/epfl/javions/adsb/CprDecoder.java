package ch.epfl.javions.adsb;

import ch.epfl.javions.GeoPos;
import ch.epfl.javions.Preconditions;
import ch.epfl.javions.Units;
/**
 * CprDecoder
 *
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
 */
public final class CprDecoder {
    private final static double EVEN_LAT_ZONES=60;
    private final static double ODD_LAT_ZONES=59;
    private final static double EVEN_LAT_ZONES_WIDTH=1.0/EVEN_LAT_ZONES;// en tours
    private  static double latitudeEvenTurn,latitudeOddTurn,longitudeEvenTurn,longitudeOddTurn;

    /**
     *Constructeur privé car non instanciable
     */
    private CprDecoder(){}
    /**
     *calcule la longitude et la longitude de l'appareil en fonction des paramètres données
     * @param x0 longitute locale pair donnée
     * @param y0 latitude locale pair donnée
     * @param x1 longitude locale impair donnée
     * @param y1 latitude locale impair donnée
     * @param mostRecent message le plus recent (pair ou impair)
     * @return Geopos, la latitude et la longitude de l'appareil en t32,return null si la latitude est invalide
     * @throws IllegalArgumentException si la valeur passé en mostRecent est differente de 1 ou 0 ( pair ou impair)
     */
    public static GeoPos decodePosition(double x0, double y0, double x1, double y1, int mostRecent) {
        Preconditions.checkArgument(mostRecent == 1 | mostRecent == 0);

        decodeCoord(y0, y1, EVEN_LAT_ZONES, ODD_LAT_ZONES, 0);

        final double evenLongZones = Math.floor((2 * Math.PI) / (calculForEvenLongZones(latitudeEvenTurn)));
        final double oddLongZones = evenLongZones - 1;

        if (evenLongZones != Math.floor((2 * Math.PI) / (calculForEvenLongZones(latitudeOddTurn)))) {
            return null;
        }

        decodeCoord(x0, x1, evenLongZones, oddLongZones, 1);

        double latitudeTurn = fillMostRecentCoord(mostRecent, latitudeOddTurn, latitudeEvenTurn);
        double longitudeTurn = fillMostRecentCoord(mostRecent, longitudeOddTurn, longitudeEvenTurn);

        return newGeoPos(latitudeTurn, longitudeTurn);
    }

     /*
     calcul necessaire pour calculer la longitude
     retourne une partie du calcul pour le nombres de zones dans la longitudes. Si
      le contenu du acos est superieur à 1, EVEN_LONG_ZONES doit etre égal à 1 d'où le 2*PI
      */

    private static double calculForEvenLongZones(double latitude){
        double number=Math.acos(1-((1-(Math.cos(2*Math.PI*EVEN_LAT_ZONES_WIDTH)))
                /(Math.pow(Math.cos(Units.convertFrom(latitude,Units.Angle.TURN)),2))));
        return Double.isNaN(number) ? 2*Math.PI : number;
    }
    /*
     *decode les parametres données en longitude / latitude impair correspondante et
     * remplissent la variable correspondante
     * 0 pour latitude,1 pour longitude
     */
    private static void decodeCoord(double coordEven, double coordOdd,double zonesEven,double zonesOdd,int lat_or_long){
        double z1,z0,newCoordEven,newCoordOdd;
        double Z=Math.rint(coordEven*zonesOdd-coordOdd*zonesEven);
        z0=Z<0 ? Z+zonesEven : Z;
        z1=Z<0 ? Z+zonesOdd : Z;
        newCoordEven=(1 / zonesEven) * (z0 + coordEven);
        newCoordOdd=(1 / zonesOdd) * (z1 + coordOdd);
        if(lat_or_long==0) {
            latitudeEvenTurn = newCoordEven;
            latitudeOddTurn = newCoordOdd;
        }
        else {
            longitudeEvenTurn= zonesEven!=1 ? newCoordEven: coordEven;
            longitudeOddTurn= zonesEven!=1 ? newCoordOdd: coordOdd;
        }
    }

    /*
    recentre la coordonnée passée en paramètre pour pas qu'elle dépasse 1 demi tour
     */
    private static double recentrage(double coordTurn){
        return coordTurn >= 0.5 ? coordTurn - 1 : coordTurn;
    }

    /*
    retourne les coordonnées de l'avion la plus récente en fonction de mostRecent
     */
    private static double fillMostRecentCoord(int mostRecent,double coordOdd,double coordEven){
        return mostRecent==1 ? coordOdd : coordEven;
    }
    /*
    Verifie si la latitude est valide selon la fonction isValidLatitude de Geopos et renvoie
    une nouvelle instance de geopos en fonction
     */
    private static GeoPos newGeoPos(double latitude,double longitude){
        int latitudeT32=(int)Math.rint(Units.convert(recentrage(latitude),Units.Angle.TURN,Units.Angle.T32));
        int longitudeT32=(int)Math.rint(Units.convert(recentrage(longitude),Units.Angle.TURN,Units.Angle.T32));
        return GeoPos.isValidLatitudeT32(latitudeT32) ? new GeoPos(longitudeT32,latitudeT32) : null;
    }

}
