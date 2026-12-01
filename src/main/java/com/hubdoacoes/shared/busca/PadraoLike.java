package com.hubdoacoes.shared.busca;

public final class PadraoLike {

    public static final char ESCAPE = '!';

    private PadraoLike() {
    }

    public static String contendo(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        String escapado = texto.trim().toLowerCase()
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
        return "%" + escapado + "%";
    }
}
