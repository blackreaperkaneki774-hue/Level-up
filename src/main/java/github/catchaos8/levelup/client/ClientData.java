package github.catchaos8.levelup.client;

public class ClientData
{
    private static int level;
    private static double xp;
    private static double freepoints;
    private static int[] base;
    private static int[] limited;
    private static String username;
    
    public static void setLevel(final int level) {
        ClientData.level = level;
    }
    
    public static void setXp(final double xp) {
        ClientData.xp = xp;
    }
    
    public static void setFreepoints(final double freepoints) {
        ClientData.freepoints = freepoints;
    }
    
    public static void setBase(final int[] base) {
        ClientData.base = base;
    }
    
    public static void setLimited(final int[] limited) {
        ClientData.limited = limited;
    }
    
    public static void setUsername(final String username) {
        ClientData.username = username;
    }
    
    public static int getLevel() {
        return ClientData.level;
    }
    
    public static double getXp() {
        return ClientData.xp;
    }
    
    public static double getFreepoints() {
        return ClientData.freepoints;
    }
    
    public static int[] getBase() {
        return ClientData.base;
    }
    
    public static int[] getLimited() {
        return ClientData.limited;
    }
    
    public static String getUsername() {
        return ClientData.username;
    }
}
