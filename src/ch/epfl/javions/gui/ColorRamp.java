package ch.epfl.javions.gui;
import ch.epfl.javions.Preconditions;
import javafx.scene.paint.Color;

import java.util.List;

/**
 * classe qui représente un dégradé de couleur
 * @author Lancelot Charvillat (361694)
 * @author Mateo Thonet (364160)
 */
public final class ColorRamp {

    /**
     *  liste des couleurs correspondant à la rampe de couleur plasma
     */
    public static final ColorRamp PLASMA = new ColorRamp(
            Color.valueOf("0x0d0887ff"), Color.valueOf("0x220690ff"),
            Color.valueOf("0x320597ff"), Color.valueOf("0x40049dff"),
            Color.valueOf("0x4e02a2ff"), Color.valueOf("0x5b01a5ff"),
            Color.valueOf("0x6800a8ff"), Color.valueOf("0x7501a8ff"),
            Color.valueOf("0x8104a7ff"), Color.valueOf("0x8d0ba5ff"),
            Color.valueOf("0x9814a0ff"), Color.valueOf("0xa31d9aff"),
            Color.valueOf("0xad2693ff"), Color.valueOf("0xb6308bff"),
            Color.valueOf("0xbf3984ff"), Color.valueOf("0xc7427cff"),
            Color.valueOf("0xcf4c74ff"), Color.valueOf("0xd6556dff"),
            Color.valueOf("0xdd5e66ff"), Color.valueOf("0xe3685fff"),
            Color.valueOf("0xe97258ff"), Color.valueOf("0xee7c51ff"),
            Color.valueOf("0xf3874aff"), Color.valueOf("0xf79243ff"),
            Color.valueOf("0xfa9d3bff"), Color.valueOf("0xfca935ff"),
            Color.valueOf("0xfdb52eff"), Color.valueOf("0xfdc229ff"),
            Color.valueOf("0xfccf25ff"), Color.valueOf("0xf9dd24ff"),
            Color.valueOf("0xf5eb27ff"), Color.valueOf("0xf0f921ff"));
    private final List<Color> colors;
    private final double interval;
    private final static int MIN_COLORS = 2;
    private final static int FIRST_COLOR = 0;
    private final static int LAST_COLOR = 1;
    private final static double INTERVAL_PERCENTAGE = 1.0;

    /**
     * construit une rampe de couleur avec les couleurs données en paramètre
     * @param colors Color, les couleurs de la rampe
     * @throws IllegalArgumentException si le tableau de couleurs est de taille inférieure à 2
     */
    public ColorRamp(Color... colors){
        Preconditions.checkArgument(colors.length>=MIN_COLORS);
        this.colors = List.of(colors);
        interval = INTERVAL_PERCENTAGE/(colors.length-1);
    }
    /**
     * retourne une couleur correspondant au nombre donné en paramètre en fonction de la distance entre 2
     * différentes couleurs
     * @param colorNumber double, le nombre auquel on veut associer une couleur de la rampe
     * @return Color, la couleur correspondant au nombre donné en paramètre
     */
    public Color at (double colorNumber){
        if(colorNumber<=FIRST_COLOR) return colors.get(FIRST_COLOR);
        if (colorNumber>= LAST_COLOR) return colors.get(colors.size()-1);
        var firstColorIndex = (int)(colorNumber/interval);
        var intervalsInColorNumber = firstColorIndex * interval;
        var distanceFromFirstColor = LAST_COLOR - (colorNumber - intervalsInColorNumber) / interval;
        return colors.get(firstColorIndex).interpolate(colors.get(firstColorIndex+1), distanceFromFirstColor);
    }
}