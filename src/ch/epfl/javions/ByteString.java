package ch.epfl.javions;/*
 *	Author:      Lancelot Charvillat
 *	Date:
 */

import java.util.Arrays;
import java.util.HexFormat;
import java.util.Objects;

public final class ByteString {
    private byte[] byteTab;

    public ByteString(byte[] bytes ){
        byteTab=bytes.clone();
    }
    public static ByteString ofHexadecimalString(String hexString){
        if(hexString.length()%2==1){
            throw new IllegalArgumentException("nombre hexa de longueur impair");
        }
        HexFormat hf = HexFormat.of().withUpperCase();
        byte[] bytes=hf.parseHex(hexString);
        return new ByteString(bytes);

    }
    public int size(){
        return byteTab.length;
    }
    public int byteAt(int index){
        if (index>=byteTab.length){
            throw new IndexOutOfBoundsException("index incorrect");
        }
        return byteTab[index] &0xFF;

    }
    public long bytesInRange(int fromIndex, int toIndex){
        long number=0;
        Objects.checkFromToIndex(fromIndex,toIndex,byteTab.length);
        for (int i =fromIndex;i<toIndex;++i){
            int octet=byteTab[i] & 0xFF;
            number=number<<8 | octet;
        }
        return number;


    }
    @Override
    public boolean equals(Object object) {
        if (object instanceof ByteString that) {
            if(Arrays.equals(that.byteTab,byteTab) ){
                return true;
            }
            else{
                return false;
            }
        } else {
            return false;

        }

    }
    @Override
    public int hashCode(){
        return Arrays.hashCode(byteTab);
    }

    @Override
    public String toString() {
        HexFormat hf = HexFormat.of().withUpperCase();
        return hf.formatHex(byteTab);

    }
}
