package cz.vspj.banka;
import android.app.*;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.*;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.widget.*;
import android.view.*;
import android.text.InputType;
import androidx.room.Room;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.cardview.widget.CardView;
import com.google.zxing.*;
import com.google.zxing.common.BitMatrix;
import java.time.LocalDate;
import java.util.*;
import java.io.*;

public class MainActivity extends Activity {
 private BankDatabase db; private BankDatabase.BankDao dao; private Ui u;
 private BankDatabase.Payment draft; private String pdfText="";
 private String user; private final String[] banks={"0100 – Komerční banka","0300 – ČSOB","0800 – Česká spořitelna","2010 – Fio banka","5500 – Raiffeisenbank"};
 @Override public void onCreate(Bundle state){super.onCreate(state);user=getIntent().getStringExtra("account");if(!"student".equals(user)){finish();return;} db=Room.databaseBuilder(this,BankDatabase.class,"demo-bank.db").allowMainThreadQueries().build();dao=db.dao();
  if(dao.account()==null){dao.insertAccount(new BankDatabase.Account());BankDatabase.Payment income=new BankDatabase.Payment();income.cents=2500000;income.account="DEMO";income.bank="0000";income.date=LocalDate.now().toString();income.message="Počáteční demo zůstatek";dao.insertPayment(income);}
  dashboard();
 }
 private void page(String title){u=new Ui(this);u.title(title);}
 private void dashboard(){page("Demo banka");u.text("Účet: "+user+" • pouze simulace");CardView c=new CardView(this);c.setRadius(u.dp(12));TextView balance=new TextView(this);balance.setText("Dostupný zůstatek\n"+Money.format(dao.account().balance));balance.setTextSize(25);balance.setPadding(u.dp(20),u.dp(20),u.dp(20),u.dp(20));c.addView(balance);u.root.addView(c);
  u.button("Nová platba",()->{draft=new BankDatabase.Payment();draft.date=LocalDate.now().toString();form();});u.button("QR kód (demo)",this::qr);u.button("Historie",this::history);u.button("Odhlásit se",()->{startActivity(new Intent(this,LoginActivity.class));finish();});
 }
 private void form(){page("Nová platba • 1/3");u.text("Vyberte uloženého příjemce nebo vyplňte údaje.");
  Spinner recipient=u.spinner(new String[]{"Nový příjemce","Demo nájem","Demo energie"});
  EditText account=u.input("Číslo účtu");Spinner bank=u.spinner(banks);
  EditText amount=u.input("Částka v Kč");amount.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
  EditText vs=u.input("Variabilní symbol"),ss=u.input("Specifický symbol"),ks=u.input("Konstantní symbol"),msg=u.input("Zpráva pro příjemce"),own=u.input("Zpráva pro odesílatele");
  if(draft.account!=null){account.setText(draft.account);for(int i=0;i<banks.length;i++)if(banks[i].startsWith(draft.bank))bank.setSelection(i);amount.setText(java.math.BigDecimal.valueOf(draft.cents,2).toPlainString());vs.setText(draft.vs);ss.setText(draft.ss);ks.setText(draft.ks);msg.setText(draft.message);own.setText(draft.ownMessage);}
  u.button("Použít příjemce",()->{int i=recipient.getSelectedItemPosition();if(i>0){account.setText(i==1?"123456789":"987654321");bank.setSelection(i==1?3:2);}});
  u.button("Zkopírovat zprávu",()->own.setText(msg.getText()));
  Button date=u.button("Splatnost: "+draft.date,()->{});date.setOnClickListener(v->pickDate(draft.date,d->{draft.date=d;date.setText("Splatnost: "+d);}));
  u.button("Pokračovat",()->{try{
    if(!u.value(account).matches("[0-9]{1,16}"))throw new IllegalArgumentException("Neplatné číslo účtu.");
    for(EditText f:new EditText[]{vs,ss,ks})if(!u.value(f).matches("[0-9]{0,10}"))throw new IllegalArgumentException("Symbol musí být číslice.");
    long cents=Money.parse(u.value(amount));if(cents<=0||cents>dao.account().balance)throw new IllegalArgumentException("Částka musí být kladná a dostupná.");
    draft.account=u.value(account);draft.bank=banks[bank.getSelectedItemPosition()].substring(0,4);draft.cents=cents;draft.vs=u.value(vs);draft.ss=u.value(ss);draft.ks=u.value(ks);draft.message=u.value(msg);draft.ownMessage=u.value(own);recap();
   }catch(RuntimeException e){u.toast(e instanceof IllegalArgumentException && !(e instanceof NumberFormatException)?e.getMessage():"Zadejte platnou částku (max. 2 desetinná místa).");}});
  u.button("Zrušit",this::dashboard);
 }
 interface DateAction{void set(String date);}
 private void pickDate(String iso,DateAction action){LocalDate d=LocalDate.parse(iso);new DatePickerDialog(this,(v,y,m,day)->action.set(LocalDate.of(y,m+1,day).toString()),d.getYear(),d.getMonthValue()-1,d.getDayOfMonth()).show();}
 private String details(BankDatabase.Payment p){return "Účet: "+p.account+"/"+p.bank+"\nČástka: "+Money.format(Math.abs(p.cents))+"\nVS: "+p.vs+"  SS: "+p.ss+"  KS: "+p.ks+"\nPříjemce: "+p.message+"\nOdesílatel: "+p.ownMessage+"\nSplatnost: "+p.date;}
 private void recap(){page("Rekapitulace • 2/3");u.text(details(draft));u.button("Upravit údaje",this::form);u.button("Potvrdit demo platbu",()->{if(dao.pay(draft)){page("Platba odeslána • 3/3");u.text("Simulovaná platba uložena do historie.\n"+details(draft)+"\nNový zůstatek: "+Money.format(dao.account().balance));u.button("Stáhnout PDF",()->export(details(draft)));u.button("Zpět na přehled",this::dashboard);}else {u.toast("Nedostatek prostředků.");form();}});}
 private void qr(){page("QR kód • demo účet");u.text("QR obsahuje pouze demonstrativní identifikátor; nejde o bankovní platební příkaz.");try{BitMatrix matrix=new MultiFormatWriter().encode("DEMO-BANK:student",BarcodeFormat.QR_CODE,320,320);Bitmap bitmap=Bitmap.createBitmap(320,320,Bitmap.Config.ARGB_8888);for(int y=0;y<320;y++)for(int x=0;x<320;x++)bitmap.setPixel(x,y,matrix.get(x,y)?Color.BLACK:Color.WHITE);ImageView im=new ImageView(this);im.setImageBitmap(bitmap);u.root.addView(im,new LinearLayout.LayoutParams(-1,u.dp(260)));}catch(Exception e){u.toast("QR se nepodařilo vytvořit.");}u.button("Zpět",this::dashboard);}
 private void history(){page("Historie plateb");EditText from=u.input("Od (RRRR-MM-DD)"),to=u.input("Do (RRRR-MM-DD)");from.setText(LocalDate.now().minusMonths(1).toString());to.setText(LocalDate.now().toString());
  u.button("Vybrat datum od",()->{try{pickDate(u.value(from),from::setText);}catch(Exception e){u.toast("Neplatné datum");}});u.button("Vybrat datum do",()->{try{pickDate(u.value(to),to::setText);}catch(Exception e){u.toast("Neplatné datum");}});
  Spinner kind=u.spinner(new String[]{"Všechny","Příchozí","Odchozí"});TextView total=u.text("");
  RecyclerView list=new RecyclerView(this);list.setLayoutManager(new LinearLayoutManager(this));list.setNestedScrollingEnabled(false);u.root.addView(list,new LinearLayout.LayoutParams(-1,-2));
  Runnable filter=()->{try{LocalDate start=LocalDate.parse(u.value(from)),end=LocalDate.parse(u.value(to));if(start.isAfter(end))throw new IllegalArgumentException();List<BankDatabase.Payment> rows=new ArrayList<>();long sum=0;StringBuilder report=new StringBuilder("Historie "+start+" – "+end+"\n");for(BankDatabase.Payment p:dao.all()){LocalDate dt=LocalDate.parse(p.date);if(dt.isBefore(start)||dt.isAfter(end)||kind.getSelectedItemPosition()==1&&p.cents<0||kind.getSelectedItemPosition()==2&&p.cents>0)continue;rows.add(p);sum+=p.cents;report.append(p.date+" "+Money.format(p.cents)+" "+p.message+"\n");}total.setText("Součet: "+Money.format(sum));list.setAdapter(new Payments(rows));pdfText=report+"Součet: "+Money.format(sum);}catch(RuntimeException e){u.toast("Zkontrolujte data od/do.");}};
  u.button("Filtrovat",filter);u.button("Stáhnout PDF",()->{filter.run();export(pdfText);});u.button("Zpět",this::dashboard);filter.run();
 }
 class Payments extends RecyclerView.Adapter<Payments.Holder>{
  List<BankDatabase.Payment> rows;Payments(List<BankDatabase.Payment> r){rows=r;}
  class Holder extends RecyclerView.ViewHolder{TextView t;Holder(TextView t){super(t);this.t=t;}}
  public Holder onCreateViewHolder(ViewGroup parent,int type){TextView t=new TextView(MainActivity.this);t.setTextSize(16);t.setPadding(10,18,10,18);return new Holder(t);}
  public void onBindViewHolder(Holder h,int i){BankDatabase.Payment p=rows.get(i);h.t.setText(p.date+"   "+Money.format(p.cents)+"\n"+p.message+" ("+p.account+")");}
  public int getItemCount(){return rows.size();}
 }
 private void export(String text){pdfText=text;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.setType("application/pdf");i.addCategory(Intent.CATEGORY_OPENABLE);i.putExtra(Intent.EXTRA_TITLE,"demo-vypis.pdf");startActivityForResult(i,41);}
 @Override protected void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);
  if(request!=41||result!=RESULT_OK||data==null)return;
  PdfDocument pdf=new PdfDocument();
  try(OutputStream out=getContentResolver().openOutputStream(data.getData())){
   Paint paint=new Paint();paint.setTextSize(13);
   List<String> lines=new ArrayList<>();
   for(String line:("Školní simulace banky\n"+pdfText).split("\n")) {
    while(line.length()>75){lines.add(line.substring(0,75));line=line.substring(75);}
    lines.add(line);
   }
   int page=0;
   for(int i=0;i<lines.size();){
    PdfDocument.Page p=pdf.startPage(new PdfDocument.PageInfo.Builder(595,842,++page).create());
    int y=40;
    while(i<lines.size()&&y<790){p.getCanvas().drawText(lines.get(i++),30,y,paint);y+=20;}
    pdf.finishPage(p);
   }
   pdf.writeTo(out);u.toast("PDF uloženo.");
  }catch(Exception e){u.toast("Nelze uložit PDF.");}
  finally{pdf.close();}
 }
}
