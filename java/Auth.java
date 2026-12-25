import com.sun.net.httpserver.*;

/** Basic login (user: admin). Disabled when no password is set. */
class Auth {
    private final BasicAuthenticator authenticator;

    Auth(String password) {
        authenticator = password.isEmpty() ? null : new BasicAuthenticator("PlateWatch") {
            public boolean checkCredentials(String u, String p) {
                return u.equals("admin") && p.equals(password);
            }
        };
    }

    BasicAuthenticator get() { return authenticator; }
}
