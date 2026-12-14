import java.io.Console;
import java.util.Arrays;
import org.mindrot.jbcrypt.BCrypt;

public class GenerateBcryptHash {
  public static void main(String[] args) {
    Console console = System.console();
    if (console == null) {
      System.out.println("Run from interactive PowerShell.");
      return;
    }

    char[] password = console.readPassword("Enter NEW account password: ");
    try {
      if (password == null
          || password.length < 8
          || new String(password).isBlank()
          || new String(password).getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
        System.out.println("Use 8 or more characters and at most 72 UTF-8 bytes.");
        return;
      }
      String hash = BCrypt.hashpw(new String(password), BCrypt.gensalt(12));
      System.out.println("Generated BCrypt hash (keep private):");
      System.out.println(hash);
    } finally {
      if (password != null) Arrays.fill(password, '\0');
    }
  }
}
