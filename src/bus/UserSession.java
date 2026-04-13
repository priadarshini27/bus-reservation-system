package bus;

public class UserSession {
    private static int uid;
    private static String uname;
    private static String email;

    public static void createSession(int userId, String userName, String userEmail) {
        uid = userId;
        uname = userName;
        email = userEmail;
    }

    public static int getUid() { return uid; }
    public static String getUname() { return uname; }
    public static String getEmail() { return email; }
    public static void clearSession() { uid = 0; uname = null; email = null; }
}