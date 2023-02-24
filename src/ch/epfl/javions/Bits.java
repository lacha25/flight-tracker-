package ch.epfl.javions;/*
 *	Author:      Lancelot Charvillat
 *	Date:
 */

import static ch.epfl.javions.Preconditions.checkArgument;
import static java.util.Objects.*;

public class Bits {
    private Bits(){}
    public static int extractUInt(long value, int start, int size){
        checkArgument (!(size<=0 || size>=32));
        checkFromIndexSize(start,size,64);
        return (int)((((1 << size)-1 )) & (value >> start ));
    }
    public static boolean testBit(long value, int index){
        checkIndex(index,64);
        return (value & (1L << index)) !=0;
    }
}
