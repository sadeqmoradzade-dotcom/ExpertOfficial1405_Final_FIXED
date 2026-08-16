package ir.expert.official1405
import android.app.*;import android.content.*;import android.graphics.*;import android.graphics.pdf.PdfDocument
import android.os.*;import android.provider.MediaStore;import android.view.*;import android.widget.*;import java.io.*;import java.text.NumberFormat;import java.util.*

class MainActivity:Activity(){
 private lateinit var box:LinearLayout; private val p by lazy{getSharedPreferences("cases",0)}; private var current=""
 override fun onCreate(b:Bundle?){
    super.onCreate(b)
    showExperimentalSplash()
}
private fun showExperimentalSplash(){
    val layout=LinearLayout(this).apply{
        orientation=LinearLayout.VERTICAL
        gravity=Gravity.CENTER
        setPadding(28,28,28,28)
        setBackgroundColor(Color.rgb(244,246,248))
    }
    val title=TextView(this).apply{
        text="⚖️\\nدستیار کارشناس رسمی"
        textSize=28f
        gravity=Gravity.CENTER
        setTextColor(Color.rgb(23,50,77))
    }
    val badge=TextView(this).apply{
        text="نسخه آزمایشی"
        textSize=18f
        gravity=Gravity.CENTER
        setPadding(0,24,0,18)
    }
    val credit=TextView(this).apply{
        text="توسعه داده شده توسط صادق مرادزاده\\nمرکز کارشناسان رسمی دادگستری لرستان"
        textSize=15f
        gravity=Gravity.CENTER
    }
    layout.addView(title)
    layout.addView(badge)
    layout.addView(credit)
    setContentView(layout)
    android.os.Handler(mainLooper).postDelayed({home()},1800)
}
 private fun root(title:String):LinearLayout{val r=LinearLayout(this);r.orientation=LinearLayout.VERTICAL;r.setPadding(18,18,18,18)
  r.addView(TextView(this).apply{text=title;textSize=20f;setPadding(0,0,0,18)});box=LinearLayout(this);box.orientation=LinearLayout.VERTICAL;r.addView(box,LinearLayout.LayoutParams(-1,0,1f));return r}
 private fun B(t:String,f:()->Unit)=Button(this).apply{text=t;setOnClickListener{f()}}
 private fun home(){val r=root("⚖️ دستیار کارشناس رسمی\nتعرفه ۱۴۰۵");box.addView(B("💰 محاسبه حق‌الزحمه"){calc()});box.addView(B("📁 پرونده‌ها"){cases()});setContentView(r)}
 private fun calc(){val r=root("💰 محاسبه حق‌الزحمه");val v=EditText(this).apply{hint="ارزش موضوع (ریال)";inputType=2};val n=EditText(this).apply{hint="تعداد کارشناسان";inputType=2;setText("1")};val type=Spinner(this);type.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,listOf("تک‌نفره","هیأت هم‌رشته","هیأت چندرشته‌ای"));val out=TextView(this)
  box.addView(v);box.addView(type);box.addView(n);box.addView(B("محاسبه ماده ۱۱"){val x=v.text.toString().toDoubleOrNull()?:0.0;val base=if(x<=500000000)20000000.0 else minOf(1350000000.0,20000000+(x-500000000)*.004);val c=(n.text.toString().toIntOrNull()?:1).coerceAtLeast(1);val total=if(type.selectedItemPosition==1)base*c*.7 else base;out.text="ماده ۱۱\nپایه: ${money(base)} ریال\nنهایی: ${money(total)} ریال"});box.addView(out);box.addView(B("← بازگشت"){home()});setContentView(r)}
 private fun cases(){val r=root("📁 پرونده‌ها");box.addView(B("＋ پرونده جدید"){newCase()});val s=p.getStringSet("names",emptySet())?:emptySet();if(s.isEmpty())box.addView(TextView(this).apply{text="هنوز پرونده‌ای ثبت نشده است."});s.forEach{box.addView(B("📁 $it"){open(it)})};box.addView(B("← بازگشت"){home()});setContentView(r)}
 private fun newCase(){val e=EditText(this).apply{hint="نام/شماره پرونده"};AlertDialog.Builder(this).setTitle("پرونده جدید").setView(e).setPositiveButton("ایجاد"){_,_->val x=e.text.toString().ifBlank{"پرونده جدید"};val s=(p.getStringSet("names",emptySet())?:emptySet()).toMutableSet();s.add(x);p.edit().putStringSet("names",s).apply();open(x)}.setNegativeButton("لغو",null).show()}
 private fun open(name:String){current=name;val r=root("📁 $name");box.addView(B("📅 مهلت‌ها و تقویم"){deadline()});box.addView(B("📷 بازدید و مستندات"){visit()});box.addView(B("📄 اسکن اسناد"){startActivity(Intent(this,ScannerActivity::class.java))});box.addView(B("📝 نظریه کارشناسی"){theory()});box.addView(B("← بازگشت"){cases()});setContentView(r)}
 private fun deadline(){val r=root("📅 مهلت‌ها و تقویم");val t=TextView(this);t.text=p.getString("d_$current","مهلتی ثبت نشده");box.addView(t);box.addView(B("＋ ثبت مهلت"){val c=Calendar.getInstance();DatePickerDialog(this,{_,y,m,d->val x="%04d/%02d/%02d".format(y,m+1,d);p.edit().putString("d_$current",x).apply();t.text="مهلت: $x"},c.get(1),c.get(2),c.get(5)).show()});box.addView(B("← بازگشت"){open(current)});setContentView(r)}
 private fun visit(){val r=root("📷 بازدید و مستندات");box.addView(B("📷 ثبت عکس بازدید"){startActivity(Intent(MediaStore.ACTION_IMAGE_CAPTURE))});val e=EditText(this).apply{hint="شرح بازدید و مستندات";minLines=6};box.addView(e);box.addView(B("💾 ذخیره شرح"){p.edit().putString("v_$current",e.text.toString()).apply();Toast.makeText(this,"ذخیره شد",0).show()});box.addView(B("← بازگشت"){open(current)});setContentView(r)}
 private fun theory(){val r=root("📝 نظریه کارشناسی");val e=EditText(this).apply{hint="متن نظریه";gravity=Gravity.TOP;minLines=12;setText(p.getString("t_$current",""))};box.addView(e,LinearLayout.LayoutParams(-1,0,1f));box.addView(B("💾 ذخیره نظریه"){p.edit().putString("t_$current",e.text.toString()).apply();Toast.makeText(this,"ذخیره شد",0).show()});box.addView(B("← بازگشت"){open(current)});setContentView(r)}
 private fun money(x:Double)=NumberFormat.getInstance(Locale.US).format(x.toLong())
}
