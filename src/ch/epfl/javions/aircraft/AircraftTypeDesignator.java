package ch.epfl.javions.aircraft;

import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;

public record AircraftTypeDesignator(String string) {
    private final static Pattern DesignatorPattern = Pattern.compile("[A-Z0-9]{2,4}");
    public AircraftTypeDesignator{
        Preconditions.checkArgument(DesignatorPattern.matcher(string).matches() || string.isEmpty());
    }

}
