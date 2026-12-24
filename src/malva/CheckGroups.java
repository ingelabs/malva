package malva;

import java.awt.AWTError;
import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;

/**
 * Prints the test groups that cannot run in this environment, one per
 * line, as "group|reason". Used by scripts/suite.
 */
public class CheckGroups {
  private static void unavailable(String group, String reason) {
    System.out.println(group + "|" + reason);
  }

  private static void checkDisplay() {
    // Avoid initialising the toolkit if the display group is already
    // skipped.
    String skipped = System.getenv("SUITE_SKIP_GROUPS");
    if (skipped != null
        && (" " + skipped.replace(',', ' ') + " ").indexOf(" display ") >= 0)
      return;

    // DISPLAY must exist on X11 platforms; do not check it on macOS and
    // Windows. Check it before loading the toolkit, as the GTK peers in
    // GNU Classpath exit the VM if they cannot open the display.
    String os = System.getProperty("os.name");
    if (!os.startsWith("Mac") && !os.startsWith("Windows")) {
      String display = System.getenv("DISPLAY");
      if (display == null || display.length() == 0) {
        unavailable("display", "DISPLAY is not set");
        return;
      }
    }
    if (GraphicsEnvironment.isHeadless()) {
      unavailable("display", "AWT is headless");
      return;
    }
    try {
      Toolkit.getDefaultToolkit();
    } catch (AWTError e) {
      unavailable("display", "AWT toolkit not available (" + e.getMessage() + ")");
    }
  }

  public static void main(String[] args) {
    if (System.getProperty("gnu.classpath.version") == null)
      unavailable("classpath", "requires GNU Classpath");
    if (!"JamVM".equals(System.getProperty("java.vm.name")))
      unavailable("jamvm", "requires JamVM");
    checkDisplay();

    // The AWT toolkit may leave threads running
    System.exit(0);
  }
}
