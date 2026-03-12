package ru.privatenull.util;

public class ColorUtil {

    public static String colorize(String text) {
        if (text == null) return "";
        char[] b = text.toCharArray();
        StringBuilder sb = new StringBuilder(b.length);
        for (int i = 0; i < b.length - 1; i++) {
            if (b[i] == '&' && "0123456789AaBbCcDdEeFfKkLlMmNnOoRr".indexOf(b[i + 1]) > -1) {
                sb.append('\u00a7');
                i++;
                sb.append(b[i]);
            } else {
                sb.append(b[i]);
            }
        }
        if (b.length > 0) sb.append(b[b.length - 1]);
        return sb.toString();
    }
}
