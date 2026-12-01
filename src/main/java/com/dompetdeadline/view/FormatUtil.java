package com.dompetdeadline.view;

import java.text.NumberFormat;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class FormatUtil {
    private static final Locale LOCALE_ID = new Locale("id", "ID");
    public static final DateTimeFormatter FORMAT_BULAN = DateTimeFormatter.ofPattern("MMMM yyyy", LOCALE_ID);

    private FormatUtil() {
    }

    public static String formatRupiah(long nominal) {
        NumberFormat nf = NumberFormat.getIntegerInstance(LOCALE_ID);
        if (nominal < 0) {
            return "-Rp " + nf.format(Math.abs(nominal));
        }
        return "Rp " + nf.format(nominal);
    }

    public static String formatRingkasRupiah(long nominal) {
        if (nominal >= 1_000_000L) {
            long juta = nominal / 1_000_000L;
            long sisaRatusRibu = (nominal % 1_000_000L) / 100_000L;
            return sisaRatusRibu > 0 ? "Rp " + juta + "," + sisaRatusRibu + "jt" : "Rp " + juta + "jt";
        }
        if (nominal >= 1_000L) {
            return "Rp " + (nominal / 1_000L) + "rb";
        }
        return "Rp " + nominal;
    }

    public static String formatBulan(YearMonth ym) {
        return ym.format(FORMAT_BULAN);
    }
}
