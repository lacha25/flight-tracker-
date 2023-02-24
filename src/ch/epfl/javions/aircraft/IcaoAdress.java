package ch.epfl.javions.aircraft;

import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;

public record IcaoAdress(String string) {
    private final static Pattern OACIPattern = Pattern.compile("[0-9A-F]{6}");
    public IcaoAdress{
        Preconditions.checkArgument(!string.isEmpty());
        Preconditions.checkArgument(OACIPattern.matcher(string).matches());
    }

}
