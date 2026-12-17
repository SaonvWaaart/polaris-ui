package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;

/** Masked editor. Clipboard copy/cut are intentionally disabled; Java Strings are not secure-memory containers. */
public class PasswordField extends TextField {public PasswordField(){this("");}public PasswordField(String s){super(s);password=true;}}
