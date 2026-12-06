package cz.vspj.zlatyrez;
public final class GoldenRatio {
 public static final double PHI=(1+Math.sqrt(5))/2;
 public static double compute(double height,double navel){if(!Double.isFinite(height)||!Double.isFinite(navel)||height<=0||navel<=0||navel>height)throw new IllegalArgumentException("Zkontrolujte výšky – musí být kladné a pupík nesmí být výše než postava.");return height/navel;}
 public static String evaluate(double ratio){double d=Math.abs(ratio-PHI);if(d<=0.03+1e-12)return "Skvělé! Téměř ideál podle da Vinciho.";if(d<=0.08+1e-12)return "Velmi blízko ideálu zlatého řezu!";if(d<=0.15+1e-12)return "Harmonie s mírnou odchylkou.";return "Zlatý řez to není – a to je v pořádku.";}
 private GoldenRatio(){}
}
