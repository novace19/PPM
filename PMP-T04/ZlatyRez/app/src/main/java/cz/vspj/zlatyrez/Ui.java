package cz.vspj.zlatyrez;
import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.*;
import android.view.View;
import android.view.ViewGroup;
import android.text.InputType;
public class Ui {
 public final Activity a; public final LinearLayout root;
 public Ui(Activity a){this.a=a; ScrollView scroll=new ScrollView(a); root=new LinearLayout(a);root.setOrientation(1);root.setPadding(dp(20),dp(20),dp(20),dp(24));root.setBackgroundColor(Color.rgb(244,248,249));scroll.addView(root);a.setContentView(scroll);}
 public int dp(int n){return Math.round(n*a.getResources().getDisplayMetrics().density);}
 public TextView text(String s){TextView t=new TextView(a);t.setText(s);t.setTextSize(16);t.setTextColor(Color.rgb(18,48,71));t.setPadding(0,dp(8),0,dp(8));root.addView(t);return t;}
 public void title(String s){TextView t=text(s);t.setTextSize(27);t.setTypeface(null,Typeface.BOLD);}
 public EditText input(String hint){EditText e=new EditText(a);e.setHint(hint);e.setSingleLine(true);e.setTextSize(16);root.addView(e,new LinearLayout.LayoutParams(-1,-2));return e;}
 public Button button(String text,Runnable action){Button b=new Button(a);b.setText(text);b.setAllCaps(false);b.setOnClickListener(v->action.run());root.addView(b,new LinearLayout.LayoutParams(-1,-2));return b;}
 public void toast(String s){Toast.makeText(a,s,Toast.LENGTH_LONG).show();}
 public Spinner spinner(String[] values){Spinner s=new Spinner(a);ArrayAdapter<String> d=new ArrayAdapter<>(a,android.R.layout.simple_spinner_item,values);d.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);s.setAdapter(d);root.addView(s,new LinearLayout.LayoutParams(-1,dp(50)));return s;}
 public String value(EditText e){return e.getText().toString().trim();}
}
