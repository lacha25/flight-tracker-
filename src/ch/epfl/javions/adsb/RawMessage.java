package ch.epfl.javions.adsb;
/*
 *  Author:     Mate
 *  Date:       10.03.22
 */

import ch.epfl.javions.ByteString;
import ch.epfl.javions.Crc24;
import ch.epfl.javions.Preconditions;
import ch.epfl.javions.aircraft.IcaoAddress;

public record RawMessage(long timeStampNs, ByteString bytes) {
    public final static int LENGTH = 14;
    public RawMessage{
        Preconditions.checkArgument(timeStampNs>=0 /*&& bytes.size() == LENGTH*/);
    }

    public static RawMessage of(long timeStampNs, byte[] bytes){
        if(new Crc24(Crc24.GENERATOR).crc(bytes) != 0)
            return null;
        else
            return new RawMessage(timeStampNs, new ByteString(bytes));
    }
    public static int size(byte byte0){
        int df = (Byte.toUnsignedInt(byte0)) >>> 3;
        return (df == 17) ? LENGTH : 0;
    }
    public static int typeCode(long payload){
        return (int) ((payload >> 32) & 0x1f);
    }
    public int downLinkFormat(){
        return ((bytes.byteAt(0) >> 3) & 0x1f);
    }
    public IcaoAddress icaoAddress(){
        byte[] icao = {(byte)((bytes.byteAt(1) & 0xff)), (byte)((bytes.byteAt(2) & 0xff)), (byte)((bytes.byteAt(3) & 0xff))};
        return new IcaoAddress(new ByteString(icao).toString());
    }
    public long payload(){
        long payload = bytes.bytesInRange(0,bytes.size());
        payload = payload  >>> 32;
        payload = payload  << 8;
        payload  = payload  >>> 56;
        return payload ;
    }
    public int typeCode(){
        return typeCode(payload());
    }
}