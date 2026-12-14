import static org.junit.Assert.*;

import com.mca.dashboard.service.Validation;
import com.mca.dashboard.util.PasswordUtil;
import org.junit.Test;

public class ValidationTest {
  @Test
  public void marks() {
    Validation.check("marks", "0");
    Validation.check("marks", "99.75");
    for (String s : new String[] {"-1", "100000", "0.001"})
      assertThrows(IllegalArgumentException.class, () -> Validation.check("marks", s));
  }

  @Test
  public void dates() {
    assertThrows(java.time.DateTimeException.class, () -> Validation.check("date", "2026-02-29"));
  }

  @Test
  public void contacts() {
    assertThrows(IllegalArgumentException.class, () -> Validation.check("email", "invalid"));
    Validation.check("phone", "+919876543210");
  }

  @Test
  public void credentials() {
    String value = java.util.UUID.randomUUID().toString();
    String h = PasswordUtil.hashPassword(value);
    assertTrue(PasswordUtil.verifyPassword(value, h));
    assertFalse(PasswordUtil.verifyPassword("wrong", h));
  }
}
