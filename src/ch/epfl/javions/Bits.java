package ch.epfl.javions;/*
 *	Author:      Lancelot Charvillat
 *	Date:
 */

public class Bits {
    private Bits(){}
    public static int extractUInt(long value, int start, int size){
        if (size<0 || size>=32){
            throw new IllegalArgumentException("incorrect size for extraction ");
        }
        if(start+size<0 || start+size>=64){
            throw new IndexOutOfBoundsException("start & size of the extraction out of bounds ");
        }
        return (int)(((1 << size) - 1) & (value >> (start - 1)));
    }
    public static boolean testBit(long value, int index){
        if(index<0 || index>=64){
            throw new IndexOutOfBoundsException("index for testBit out of bounds ");
        }
        return (value & (1L << (index-1))) !=0;
    }
}
