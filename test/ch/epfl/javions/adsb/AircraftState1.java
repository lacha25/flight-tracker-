package ch.epfl.javions.adsb;/*
 *	Author:      Lancelot Charvillat
 *	Date:
 */

import ch.epfl.javions.GeoPos;

class AircraftState1 implements AircraftStateSetter {
    @Override
    public void setLastMessageTimeStampNs(long timeStampNs) {
     //   System.out.println("timeStampNs : " + timeStampNs);
    }

    @Override
    public void setCategory(int category) {
     //   System.out.println("Category : " + category);
    }

    @Override
    public void setCallSign(CallSign callSign) {

        //System.out.println("callSign : " + callSign);
    }

    @Override
    public void setAltitude(double altitude) {

        //System.out.println("Altitude : " + altitude);
    }

    @Override
    public void setVelocity(double velocity) {

        //System.out.println("Velocity : " + velocity);
    }

    @Override
    public void setTrackOrHeading(double trackOrHeading) {
     //   System.out.println("trackOrHeading : " + trackOrHeading);
    }

    @Override
    public void setPosition(GeoPos position) {
        System.out.println("position : " + position);
    }


}