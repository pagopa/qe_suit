package it.pagopa.interop.web.infrastructure;

import java.util.regex.Pattern;

public final class SnackbarErrorText {
    private static final Pattern SUPPORT_FOOTER = Pattern.compile(
            "\\R\\h*" + Pattern.quote("Se il problema non si risolve, contatta l\u2019assistenza e indica il codice qui sotto.")
                    + "\\h*(?=\\R|\\z)");

    private SnackbarErrorText() {}

    public static String mainMessage(String text) {
        if (text == null) {
            return null;
        }
        var footer = SUPPORT_FOOTER.matcher(text);
        return footer.find() ? text.substring(0, footer.start()).stripTrailing() : text;
    }
}
