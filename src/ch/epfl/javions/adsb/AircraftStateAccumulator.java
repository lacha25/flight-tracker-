package ch.epfl.javions.adsb;


import ch.epfl.javions.GeoPos;


import java.util.Objects;

/**
 *Accumulateur d'état d'avion.
 *@param <T> le type d'état de l'avion.
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
 */
public final class AircraftStateAccumulator<T extends AircraftStateSetter> {
    private final T etat;
    private final AirbornePositionMessage[] lastMessage=new AirbornePositionMessage[2];

    private static final double  MAX_TIME_DIFFERENCE=1e10;
    /**
     Construit un accumulateur d'état d'avion.
     @param stateSetter le setteur d'état de l'avion.
     */
    public AircraftStateAccumulator(T stateSetter) {
        Objects.requireNonNull(stateSetter);
        etat = stateSetter;
    }
    /**
     Obtient le setteur d'état de l'avion.
     @return le setteur d'état de l'avion.
     */
    public T stateSetter() {
        return etat;
    }

    /**
     Met à jour l'état de l'avion en fonction du nouveau message et des derniers messages passés en paramètres(dernier
     message et message pair sont conservés).
     @param message le message de l'avion.
     @throws IllegalStateException dans le cas ou le message est une classe inconnue, cas qui ne peut theroiquement pas
     arriver
     */
    public void update(Message message){
        etat.setLastMessageTimeStampNs(message.timeStampNs());
        switch (message) {
            case AircraftIdentificationMessage aim -> {
                etat.setCategory(aim.category());
                etat.setCallSign(aim.callSign());
            }

            case AirbornePositionMessage apm -> {

            etat.setAltitude(apm.altitude());

                if(apm.parity()==1) {
                   setPositionIfEverythingOk(apm,false);
                    lastMessage[1] = apm;
                }
                else{
                    setPositionIfEverythingOk(apm,true);
                    lastMessage[0]=apm;
                    }
        }
          case AirborneVelocityMessage aim -> {
              etat.setVelocity(aim.speed());
              etat.setTrackOrHeading(aim.trackOrHeading());
          }

            default -> throw new IllegalStateException("Unexpected value: " + message);
        }

    }
    /*
     Vérifie si le dernier message de parité opposée a été envoyé moins de 10 secondes avant.
     avec apm le message de position de l'avion et message le dernier message de parité opposée.
     return vrai si le dernier message de parité opposée a été envoyé moins de 10 secondes avant, faux sinon.
     */
    private boolean isPositionOk(AirbornePositionMessage apm, AirbornePositionMessage message) {
        return message != null && apm.timeStampNs() - message.timeStampNs() <= MAX_TIME_DIFFERENCE;
    }
    /* verifie si la position est valide à l'aide de isPositionOk et dans le cas ou le GeoPos (calculé par
    decodePosition en fonction du message passé en paramètre et du précedent message pair/impair selon isEven)
    n'est pas null, mets à jour la position de l'avion
     */
    private void setPositionIfEverythingOk(AirbornePositionMessage currentMessage,boolean isEven) {
        if (isPositionOk(currentMessage, isEven?lastMessage[1]:lastMessage[0])) {
            GeoPos position= isEven

                    ? CprDecoder.decodePosition(currentMessage.x(), currentMessage.y(), lastMessage[1].x(),
                    lastMessage[1].y(), currentMessage.parity())

                    : CprDecoder.decodePosition(lastMessage[0].x(), lastMessage[0].y(),
                    currentMessage.x(), currentMessage.y(), currentMessage.parity());

                    if(position!=null){
                    etat.setPosition(position);}
        }
    }
}
