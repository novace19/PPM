package cz.vspj.banka;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.widget.*;
import android.text.InputType;
public class LoginActivity extends Activity {
 @Override public void onCreate(Bundle b) {
  super.onCreate(b);
  Ui u=new Ui(this); u.title("Vítejte v demo bance"); u.text("Výuková simulace – žádné skutečné platby. Demo účet: student / 1234");
  EditText login=u.input("Uživatelské jméno"), password=u.input("Heslo");
  password.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
  u.button("Přihlásit se",()->{
   if(login.getText().toString().trim().equals("student")&&password.getText().toString().equals("1234")){
    Intent i=new Intent(this,MainActivity.class);i.putExtra("account","student");startActivity(i);finish();
   }else u.toast("Neplatné přihlašovací údaje.");
  });
 }
}
