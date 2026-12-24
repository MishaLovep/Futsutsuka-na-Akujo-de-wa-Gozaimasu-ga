package br.akujo.gates;

import java.util.Locale;

/** O código é o endereço do e4mc sem o final, que é sempre igual. */
public final class Code {
    private static final String TAIL = ".e4mc.link";

    public static String of(String address) { return address.endsWith(TAIL) ? address.substring(0, address.length() - TAIL.length()) : address; }

    /** Endereço a partir do que a pessoa digitou ou colou; vazio quando não serve. */
    public static String address(String typed) {
        String s = typed.strip().toLowerCase(Locale.ROOT).replaceFirst("^[a-z]+://", "").replaceAll("\\s+|/+$", "");
        if (!s.matches("[a-z0-9.:-]{3,120}") || s.startsWith(".") || s.endsWith(".") || s.contains("..")) return "";
        if (s.endsWith(TAIL) || s.contains(":") || s.equals("localhost") || s.matches("\\d{1,3}(\\.\\d{1,3}){3}")) return s; // endereço inteiro, útil em rede local
        return s + TAIL;
    }
    private Code() {}
}
