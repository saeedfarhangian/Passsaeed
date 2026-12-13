package com.saeed.passwordgenerator;

import android.app.Activity;
import android.os.Bundle;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.security.SecureRandom;

public class MainActivity extends Activity {
    private final SecureRandom random = new SecureRandom();
    private EditText lengthInput;
    private CheckBox upper, lower, digits, symbols, exclude;
    private EditText output;
    private TextView strength;
    private static final String UPPER = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghijkmnopqrstuvwxyz";
    private static final String DIGITS = "23456789";
    private static final String SYMBOLS = "!@#$%^&*()-_=+[]{}:,.?";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(13, 17, 25));
        getWindow().setNavigationBarColor(Color.rgb(13, 17, 25));
        buildUi();
        generate();
    }

    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(radius); return d;
    }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }
    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l;
    }
    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.rgb(13,17,25));
        LinearLayout page = column(); page.setPadding(22, 28, 22, 28);
        scroll.addView(page);
        page.addView(text("SAEED", 13, Color.rgb(88,166,255), true));
        TextView title = text("Password Generator", 27, Color.WHITE, true);
        title.setPadding(0,4,0,4); page.addView(title);
        page.addView(text("ساخت رمز عبور تصادفی و امن؛ کاملاً آفلاین", 14, 0xFFADB8C8, false));

        LinearLayout panel = column(); panel.setPadding(18,18,18,18);
        panel.setBackground(bg(0xFF1B2432, 22));
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(-1,-2); pp.topMargin=22;
        page.addView(panel, pp);

        panel.addView(text("طول رمز عبور", 16, Color.WHITE, true));
        lengthInput = new EditText(this); lengthInput.setSingleLine(true);
        lengthInput.setText("20"); lengthInput.setTextColor(Color.WHITE); lengthInput.setTextSize(18);
        lengthInput.setInputType(2); lengthInput.setHint("بین 8 تا 64"); lengthInput.setHintTextColor(0xFF8290A3);
        lengthInput.setPadding(14,8,14,8); lengthInput.setBackground(bg(0xFF101722, 12));
        LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(-1,-2); ep.topMargin=10;
        panel.addView(lengthInput, ep);

        panel.addView(text("نوع کاراکترها", 16, Color.WHITE, true));
        upper = check("حروف بزرگ A-Z", true);
        lower = check("حروف کوچک a-z", true);
        digits = check("اعداد 0-9", true);
        symbols = check("نمادها مثل ! @ # $ %", true);
        exclude = check("حذف کاراکترهای مشابه (0/O و 1/l)", true);
        panel.addView(upper); panel.addView(lower); panel.addView(digits); panel.addView(symbols);
        panel.addView(exclude);

        Button make = button("تولید رمز جدید");
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1,56); bp.topMargin=16;
        panel.addView(make,bp); make.setOnClickListener(v -> generate());

        TextView outLabel = text("رمز تولیدشده", 16, Color.WHITE, true);
        LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(-1,-2); olp.topMargin=22;
        page.addView(outLabel,olp);
        output = new EditText(this); output.setTextColor(Color.WHITE); output.setTextSize(17);
        output.setTypeface(Typeface.MONOSPACE); output.setPadding(14,14,14,14);
        output.setBackground(bg(0xFF1B2432,14)); output.setFocusable(false);
        LinearLayout.LayoutParams op = new LinearLayout.LayoutParams(-1,-2); op.topMargin=10;
        page.addView(output,op);

        strength = text("",14,0xFF58D68D,true);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1,-2); sp.topMargin=10;
        page.addView(strength,sp);

        Button copy = button("کپی رمز");
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1,52); cp.topMargin=14;
        page.addView(copy,cp);
        copy.setOnClickListener(v -> {
            String value=output.getText().toString();
            if (!value.isEmpty()) {
                ClipboardManager cm=(ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE);
                cm.setPrimaryClip(ClipData.newPlainText("Generated password",value));
                Toast.makeText(this,"رمز کپی شد",Toast.LENGTH_SHORT).show();
            }
        });
        page.addView(text("نکته امنیتی: رمزها در برنامه ذخیره یا به اینترنت ارسال نمی‌شوند. برای هر حساب، رمز جداگانه بسازید و از احراز هویت دومرحله‌ای استفاده کنید.",13,0xFFADB8C8,false));
    }
    private CheckBox check(String label, boolean checked) {
        CheckBox c=new CheckBox(this); c.setText(label); c.setTextColor(0xFFE8EDF5);
        c.setTextSize(14); c.setChecked(checked); c.setButtonTintList(android.content.res.ColorStateList.valueOf(0xFF58A6FF));
        return c;
    }
    private Button button(String label) {
        Button b=new Button(this); b.setText(label); b.setTextColor(Color.WHITE);
        b.setTextSize(16); b.setAllCaps(false); b.setBackground(bg(0xFF246BCE,14)); return b;
    }
    private void generate() {
        int n;
        try { n=Integer.parseInt(lengthInput.getText().toString().trim()); }
        catch(Exception e) { n=20; }
        if(n<8 || n>64) { Toast.makeText(this,"طول رمز باید بین 8 تا 64 باشد",Toast.LENGTH_SHORT).show(); return; }

        String pool="";
        if(upper.isChecked()) pool+=UPPER;
        if(lower.isChecked()) pool+=LOWER;
        if(digits.isChecked()) pool+=DIGITS;
        if(symbols.isChecked()) pool+=SYMBOLS;
        if(exclude.isChecked()) pool=pool.replace("0","").replace("O","").replace("1","").replace("l","");
        if(pool.isEmpty()) { Toast.makeText(this,"حداقل یک گروه کاراکتر انتخاب کنید",Toast.LENGTH_SHORT).show(); return; }

        StringBuilder result=new StringBuilder();
        // Ensure at least one character from each selected category.
        String[] groups={upper.isChecked()?filter(UPPER):"", lower.isChecked()?filter(LOWER):"",
                         digits.isChecked()?filter(DIGITS):"", symbols.isChecked()?filter(SYMBOLS):""};
        for(String g:groups) if(!g.isEmpty()) result.append(g.charAt(random.nextInt(g.length())));
        while(result.length()<n) result.append(pool.charAt(random.nextInt(pool.length())));
        // Securely shuffle to avoid fixed category positions.
        char[] chars=result.toString().toCharArray();
        for(int i=chars.length-1;i>0;i--) { int j=random.nextInt(i+1); char t=chars[i]; chars[i]=chars[j]; chars[j]=t; }
        output.setText(new String(chars));
        double bits=n*(Math.log(pool.length())/Math.log(2));
        String grade=bits>=100?"بسیار قوی":bits>=70?"قوی":bits>=50?"متوسط":"ضعیف";
        strength.setText("قدرت تخمینی: "+grade+"  •  آنتروپی تقریبی: "+(int)bits+" بیت");
    }
    private String filter(String s) {
        if(!exclude.isChecked()) return s;
        return s.replace("0","").replace("O","").replace("1","").replace("l","");
    }
}
