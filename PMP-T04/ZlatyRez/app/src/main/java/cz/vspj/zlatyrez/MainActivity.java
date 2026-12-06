package cz.vspj.zlatyrez;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.widget.*;
import android.text.InputType;
import androidx.core.content.FileProvider;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.nio.file.Files;
public class MainActivity extends Activity{
 private Ui u; private File csv;
 @Override public void onCreate(Bundle b){super.onCreate(b);File folder=new File(getFilesDir(),"exports");folder.mkdirs();csv=new File(folder,"mereni.csv");show();}
 private void show(){u=new Ui(this);u.title("Zlatý řez");u.text("Evidence měření • výška postavy / výška pupíku");
  EditText height=u.input("Výška postavy (cm)"),navel=u.input("Výška pupíku (cm)"),age=u.input("Věk");
  height.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);navel.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);age.setInputType(InputType.TYPE_CLASS_NUMBER);
  Spinner sex=u.spinner(new String[]{"Žena","Muž","Jiné / neuvedeno"});EditText note=u.input("Poznámka (nepovinná)");TextView result=u.text("Výsledek se zobrazí zde.");
  u.button("Vypočítat a uložit měření",()->{try{double h=parse(u.value(height)),n=parse(u.value(navel));int a=Integer.parseInt(u.value(age));if(a<0||a>130)throw new IllegalArgumentException("Neplatný věk.");double ratio=GoldenRatio.compute(h,n);String evaluation=GoldenRatio.evaluate(ratio);String now=LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));append(now,sex.getSelectedItem().toString(),a,h,n,ratio,evaluation,u.value(note));result.setText(String.format(Locale.forLanguageTag("cs-CZ"),"Poměr: %.3f\n%s\nUloženo: %s",ratio,evaluation,now));}catch(Exception e){u.toast("Chyba: "+e.getMessage());}});
  u.button("Historie měření",()->{try{u.toast(csv.exists()?Files.readAllLines(csv.toPath(),StandardCharsets.UTF_8).size()-1+" uložených měření":"Žádná měření");if(csv.exists())new android.app.AlertDialog.Builder(this).setTitle("Historie").setMessage(new String(Files.readAllBytes(csv.toPath()),StandardCharsets.UTF_8)).setPositiveButton("Zavřít",null).show();}catch(IOException e){u.toast("Nelze načíst historii.");}});
  u.button("Stáhnout CSV",()->{if(!csv.exists()){u.toast("Nejprve uložte měření.");return;}Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.setType("text/csv");i.addCategory(Intent.CATEGORY_OPENABLE);i.putExtra(Intent.EXTRA_TITLE,"mereni.csv");startActivityForResult(i,42);});
  u.button("Sdílet CSV (Disk / e-mail)",()->{if(!csv.exists()){u.toast("Nejprve uložte měření.");return;}Uri uri=FileProvider.getUriForFile(this,getPackageName()+".files",csv);Intent send=new Intent(Intent.ACTION_SEND);send.setType("text/csv");send.putExtra(Intent.EXTRA_STREAM,uri);send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(send,"Sdílet měření"));});
 }
 private double parse(String s){return Double.parseDouble(s.replace(',','.'));}
 private String escape(String s){return "\""+s.replace("\"","\"\"").replace("\n"," ").replace("\r"," ")+"\"";}
 private void append(String timestamp,String sex,int age,double h,double n,double ratio,String evaluation,String note)throws IOException{
  boolean header=!csv.exists()||csv.length()==0;try(Writer w=new OutputStreamWriter(new FileOutputStream(csv,true),StandardCharsets.UTF_8)){if(header)w.write("\uFEFFDatum a čas;Pohlaví;Věk;Výška postavy (cm);Výška pupíku (cm);Poměr;Zhodnocení;Poznámka\r\n");w.write(escape(timestamp)+";"+escape(sex)+";"+age+";"+h+";"+n+";"+ratio+";"+escape(evaluation)+";"+escape(note)+"\r\n");}}
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==42&&result==RESULT_OK&&data!=null){try(OutputStream out=getContentResolver().openOutputStream(data.getData())){Files.copy(csv.toPath(),out);u.toast("CSV uloženo.");}catch(IOException e){u.toast("Nelze uložit CSV.");}}}
}
