package ch.epfl.javions.adsb;

import ch.epfl.javions.Bits;
import ch.epfl.javions.Preconditions;
import ch.epfl.javions.Units;
import ch.epfl.javions.aircraft.IcaoAddress;

import java.util.Objects;

import static ch.epfl.javions.Bits.extractUInt;
import static ch.epfl.javions.Bits.testBit;
import static java.lang.Math.PI;

/**
 * Message ADS-B de vitesse du vol
 * @param timeStampNs, long, l'horodatage du message en nanosecondes depuis une origine donnée
 * @param icaoAddress, IcaoAdress, l'adresse OACI de l'expéditeur du message
 * @param speed, double, la vitesse de l'aéronef
 * @param trackOrHeading, double, la direction de déplacement de l'aéronef
 * AirborneVelocityMessage
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
 */
public record AirborneVelocityMessage(long timeStampNs, IcaoAddress icaoAddress,
                                      double speed, double trackOrHeading)implements Message{
    private final static double HDG_DIV = 1<<10;
    private final static int ST_START = 48;
    private final static int ST_SIZE = 3;
    private final static int ST_INTERPRETED_START = 21;
    private final static int ST_INTERPRETED_SIZE = 22;
    private final static int ST_1 = 1;
    private final static int ST_2 =2;
    private final static int ST_3=3;
    private final static int ST_4=4;
    private final static int VNS_START = 0;
    private final static int VNS_SIZE = 10;
    private final static int VEW_START = 11;
    private final static int VEW_SIZE = VNS_SIZE;
    private final static int AS_START = 0;
    private final static int AS_SIZE= 10;
    private final static int SH_START = 21;
    private final static int SH_SIZE = 1;
    private final static int DEW_START = 21;

    private final static int DNS_START = 10;
    private final static int HDG_START = 11;
    private final static int HDG_SIZE = 10;



    /**
     *
     * @throws NullPointerException, Exception, lancée si icaoAddress est nul
     * @throws IllegalArgumentException, Exception, lancée si timeStampNs, speed, ou trackOrHeading sont négatifs
     */
    public AirborneVelocityMessage{
        Objects.requireNonNull(icaoAddress);
        Preconditions.checkArgument(timeStampNs>=0);
        Preconditions.checkArgument(speed >= 0);
        Preconditions.checkArgument(trackOrHeading>=0);
    }

    /**
     * Construit un message de vitesse de vol ADS-B à partir du message brut donné
     * @param rawMessage, RawMessage, le message brut donné
     * @return AirborneVelocityMessage, le message de vitesse de vol ADS-B construit à partir du message brut donné
     */
    public static AirborneVelocityMessage of(RawMessage rawMessage){
        int ST = extractUInt(rawMessage.payload(), ST_START,ST_SIZE);
        int STInterpretation = extractUInt(rawMessage.payload(), ST_INTERPRETED_START,ST_INTERPRETED_SIZE);
        double speed = speed(ST, STInterpretation);
        double trackOrHeading = trackOrHeading(ST, STInterpretation);
        if (Double.isNaN(speed) || Double.isNaN(trackOrHeading))
            return null;
        return new AirborneVelocityMessage(rawMessage.timeStampNs(), rawMessage.icaoAddress(), speed, trackOrHeading);
    }

    /**
     * Retourne la vitesse de l'aéronef, sol ou air, en fonction du sous-type du message
     * @param ST, int, sous-type du message
     * @param STInterpretation, interprétation du sous-type, air ou sol
     * @return double, la vitesse de l'aéronef, sol ou air, en fonction du sous-type du message
     */
    private static double speed(int ST, int STInterpretation){
        if (ST == ST_1 || ST == ST_2){
            int vns = extractUInt(STInterpretation, VNS_START,VNS_SIZE) - 1;
            int vew = extractUInt(STInterpretation,VEW_START,VEW_SIZE) - 1;
            if (vns + 1 == 0 || vew + 1 == 0)
                return Double.NaN;
            if (ST == ST_1)
                return Units.convertFrom(Math.hypot(vns, vew), Units.Speed.KNOT);
            else
                return Units.convertFrom(Math.hypot(vns, vew), 4*Units.Speed.KNOT);
        }
        else if (ST == ST_3 || ST == ST_4){
            int as = extractUInt(STInterpretation, AS_START,AS_SIZE) - 1;
            if (as + 1 == 0)
                return Double.NaN;
            if(ST == ST_3) {
                return Units.convertFrom(as, Units.Speed.KNOT);
            }
            else
                return Units.convertFrom(as,4*Units.Speed.KNOT);
        }
        return Double.NaN;
    }

    /**
     * Retourne l'orientation ou le cap de l'aéronef, en fonction du sous-type du message
     * @param ST, int, sous-type du message
     * @param STInterpretation, int, interprétation du sous-type du message
     * @return double, l'orientation ou le cap de l'aéronef, en fonction du sous-type du message
     */
    private static double trackOrHeading(int ST, int STInterpretation){
        if (ST == ST_1 || ST == ST_2){
            int vns = extractUInt(STInterpretation, VNS_START,VNS_SIZE) - 1;
            int vew = extractUInt(STInterpretation,VEW_START,VEW_SIZE) - 1;
            double trackOrHeading = Math.atan2( Bits.testBit(STInterpretation,DEW_START) ? -vew : vew,
                    Bits.testBit(STInterpretation, DNS_START) ?-vns : vns);
            if (trackOrHeading < 0)
                trackOrHeading += 2 * PI;
            return trackOrHeading;
        }
        else if (ST == ST_3 || ST == ST_4){
            int sh = extractUInt(STInterpretation,SH_START,SH_SIZE);
            if(testBit(sh,0)){
                return Units.convertFrom(extractUInt(STInterpretation, HDG_START,HDG_SIZE)/HDG_DIV,
                        Units.Angle.TURN);
            }
            else
                return Double.NaN;
        }
        return Double.NaN;
    }
}
