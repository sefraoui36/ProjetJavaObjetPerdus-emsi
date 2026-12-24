package ma.emsi.objetsperdus.util;

public class ReferenceGenerator {
    public static String format(int numero) {
        return String.format("OBJ-%04d", numero);
    }
}
