package ch.epfl.javions;/*
 *	Author:      Lancelot Charvillat
 *	Date:
 */

public final class Preconditions {
    private Preconditions() {}
    public static void checkArgument(boolean shouldBeTrue){
        if(!shouldBeTrue){
            throw new IllegalArgumentException();
        }
    }
}
