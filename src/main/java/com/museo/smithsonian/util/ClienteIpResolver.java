package com.museo.smithsonian.util;

import jakarta.servlet.http.HttpServletRequest;

public final class ClienteIpResolver {

    private ClienteIpResolver() {
    }

    public static String resolver(HttpServletRequest request) {
        boolean confiarEnProxy = Boolean.parseBoolean(
                System.getenv().getOrDefault(
                        "MUSEO_TRUST_FORWARDED_HEADERS",
                        "false"));

        if (confiarEnProxy) {
            String forwardedFor = request.getHeader("X-Forwarded-For");
            if (forwardedFor != null && !forwardedFor.isBlank()) {
                String primeraIp = forwardedFor.split(",")[0].trim();
                if (esDireccionIpValida(primeraIp)) {
                    return primeraIp;
                }
            }
        }

        return request.getRemoteAddr();
    }

    private static boolean esDireccionIpValida(String valor) {
        if (valor.length() > 45) {
            return false;
        }
        if (!valor.matches("[0-9A-Fa-f:.]+")) {
            return false;
        }
        return valor.contains(".") || valor.contains(":");
    }
}
