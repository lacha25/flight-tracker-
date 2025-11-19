package ch.epfl.javions.gui;
import javafx.scene.image.Image;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
 * classe permettant de gérer les tuiles
 */
public final class TileManager {
    private static final int CACHE_SIZE=100;
    private static final float CACHE_LOAD_FACTOR=0.75f;
    private static final int MAX_ZOOM=19;
    private static final String IMAGE_FORMAT=".png";
    private static final String SERVER_ENCRYPTION="https:/";

    private static final String REQUEST_KEY = "User-Agent";
    private static final String REQUEST_VALUE = "Javions";
    private static final String SPLITERATOR="/";
    private final Map<TileId,Image> cache;
    private final Path path;
    private final String title;

    /**
     * construit un gestionnaire de tuiles à partir du chemin path et du titre title
     * @param path chemin vers le répertoire contenant les tuiles
     * @param title titre du serveur contenant les tuiles
     *
     */
    public TileManager(Path path, String title){
    cache=new LinkedHashMap<>(CACHE_SIZE,CACHE_LOAD_FACTOR,true);
    this.path=Objects.requireNonNull(path);
        this.title= Objects.requireNonNull(title);
    }

    /**
     * retourne l'image correspondant à la tuile id si elle est présente dans le cache ou sur le disque dur ou sur le serveur
     * et l'ajoute au cache si elle n'y est pas
     * @param id TileId correspondant à la tuile dont on veut l'image
     * @return Image correspondant à la tuile id ou null si l'image n'est pas trouvée dans le cache ou sur le disque dur
     * ou sur le serveur
     * @throws IOException si une erreur d'entrée/sortie survient
     */

    public Image imageForTileAt(TileId id)throws IOException{
        var image=cache.get(id);
        if(image!=null){
            cache.put(id,image);
            return image;
        }
        Path tilePath=path.resolve(Integer.toString(id.zoom())).resolve(Integer.toString(id.x)).
                resolve(id.y+IMAGE_FORMAT);
        if(Files.exists(tilePath)){
            image = new Image(Files.newInputStream(tilePath));
        cacheUpdate(id,image);
        return image;
        }
        URL u = new URL( String.join(SPLITERATOR, SERVER_ENCRYPTION,title, Integer.toString(id.zoom()),
                Integer.toString(id.x()), id.y() + IMAGE_FORMAT));
        URLConnection c = u.openConnection();
        c.setRequestProperty(REQUEST_KEY,REQUEST_VALUE);
       try( InputStream i = c.getInputStream()){
           byte[] bytes = i.readAllBytes();
           image=new Image(new ByteArrayInputStream(bytes));
           cacheUpdate(id,image);
           Files.createDirectories(tilePath.getParent());
           Files.write(tilePath, bytes);
      }
      return image;
    }

    //ajoute une image à la map et supprime la premiere entrée si la map est trop grande
    private void cacheUpdate(TileId id,Image image){
        cache.put(id,image);
        if(cache.size()>CACHE_SIZE){
            //supprime la premiere entrée de la map
            cache.remove(cache.keySet().iterator().next());
        }
    }
    /**
     * classe interne représentant l'identifiant d'une tuile
     * @param zoom zoom de la tuile
     * @param x index de la tuile
     * @param y index y de la tuile
     */
    public record TileId(int zoom,int x,int y){
        public static boolean isValid(int zoom,int x, int y ){
            var max=1<<zoom;
            return zoom<=MAX_ZOOM && zoom>=0 && x<max && y< max && y>=0 && x>=0;
        }
    }
}
