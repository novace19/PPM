import cz.vspj.banka.Money;
import cz.vspj.zlatyrez.GoldenRatio;
public class LogicCheck {
 static int count=0;
 static void check(boolean ok){if(!ok)throw new AssertionError();count++;}
 public static void main(String[] args) {
  check(Money.parse("12,50")==1250);
  check(Money.parse("0.01")==1);
  try {Money.parse("1.234");throw new AssertionError();}catch(ArithmeticException expected){count++;}
  check(Math.abs(GoldenRatio.compute(180,110)-180.0/110)<1e-10);
  check(GoldenRatio.evaluate(GoldenRatio.PHI).startsWith("Skvělé"));
  check(GoldenRatio.evaluate(GoldenRatio.PHI+0.03).startsWith("Skvělé"));
  check(GoldenRatio.evaluate(GoldenRatio.PHI+0.08).startsWith("Velmi"));
  check(GoldenRatio.evaluate(GoldenRatio.PHI+0.15).startsWith("Harmonie"));
  check(GoldenRatio.evaluate(GoldenRatio.PHI+0.16).startsWith("Zlatý"));
  try {GoldenRatio.compute(180,0);throw new AssertionError();}catch(IllegalArgumentException expected){count++;}
  try {GoldenRatio.compute(180,200);throw new AssertionError();}catch(IllegalArgumentException expected){count++;}
  System.out.println(count+" úspěšných kontrol.");
 }
}
