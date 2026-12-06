package cz.vspj.banka;
import java.math.BigDecimal;
import java.util.Locale;
public final class Money {
 public static long parse(String v) { return new BigDecimal(v.trim().replace(',','.')).movePointRight(2).longValueExact(); }
 public static String format(long c) { return String.format(Locale.forLanguageTag("cs-CZ"),"%,.2f Kč",c/100.0); }
 private Money(){}
}
