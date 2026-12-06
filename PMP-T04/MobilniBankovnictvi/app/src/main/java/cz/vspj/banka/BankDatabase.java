package cz.vspj.banka;
import androidx.room.*;
import java.util.List;

@Database(entities={BankDatabase.Account.class,BankDatabase.Payment.class},version=1,exportSchema=false)
public abstract class BankDatabase extends RoomDatabase {
 @Entity public static class Account {
  @PrimaryKey public int id=1;
  public long balance=2500000;
 }
 @Entity public static class Payment {
  @PrimaryKey(autoGenerate=true) public long id;
  public long cents;
  public String account,bank,vs,ss,ks,message,ownMessage,date;
 }
 @Dao public interface BankDao {
  @Query("SELECT * FROM Account WHERE id=1") Account account();
  @Insert void insertAccount(Account a);
  @Update void updateAccount(Account a);
  @Insert long insertPayment(Payment p);
  @Query("SELECT * FROM Payment ORDER BY date DESC,id DESC") List<Payment> all();
  @Transaction default boolean pay(Payment p) {
   Account a=account();
   if(p.cents<=0 || p.cents>a.balance) return false;
   a.balance-=p.cents; updateAccount(a); p.cents=-p.cents; insertPayment(p); return true;
  }
 }
 public abstract BankDao dao();
}
