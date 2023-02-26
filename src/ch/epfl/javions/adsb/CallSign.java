package ch.epfl.javions.adsb;

import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;

public record CallSign(String string ) {
        private final static Pattern CallSignPattern = Pattern.compile("[A-Z0-9 ]{0,8}");
        public CallSign{
            Preconditions.checkArgument(!string.isEmpty());
            Preconditions.checkArgument(CallSignPattern.matcher(string).matches());
        }


}
