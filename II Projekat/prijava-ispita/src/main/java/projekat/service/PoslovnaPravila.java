package projekat.service;

import java.math.BigDecimal;

public final class PoslovnaPravila {

    public static final int INDEKS = 358;

    public static final int C = INDEKS % 10;

    public static final BigDecimal NAKNADA = BigDecimal.valueOf(500 + C * 100);

    public static final int ROK_ZA_ODJAVU = 2 + C % 3;

    public static final int KAPACITET_SALE = 20 + C;

    public static final int MAKSIMALAN_BROJ_PRIJAVA = 6;

    // Sp precava kreiranje objekata ove klase.
    private PoslovnaPravila() {
    }
}