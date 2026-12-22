package com.vyomantra.momslist;


import android.app.*;
import android.content.*;

import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;

import android.text.InputType;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.util.*;

public class MainActivity extends Activity {
    static final int GREEN=0xff10503e, INK=0xff182f26, SOFT=0xffe4f1e8,
        PAPER=0xfffffaf0, GOLD=0xffffe6ad, MUTED=0xff52665c, WHITE=Color.WHITE;
    static final String[] QUOTES={
        "Never forget what Mom said.",
        "Made for every Indian home.",
        "Little lists. Happier homes.",
        "Everything Mom needs, remembered."
    };
    FrameLayout root;
    LinearLayout welcome, tools;
    boolean showOnStart, sharing;
    final Runnable closeIntro=()->dismissWelcome();
    void dismissWelcome(){
        if(welcome==null)return;
        welcome.removeCallbacks(closeIntro);
        root.removeView(welcome);
        welcome=null;
        page.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
    }
    @Override protected void onStart(){
        super.onStart();
        if(showOnStart&&!sharing)showWelcome();
        showOnStart=false;
        sharing=false;
    }
    @Override protected void onResume(){
        super.onResume();
        sharing=false;
    }
    @Override protected void onStop(){
        dismissWelcome();
        showOnStart=true;
        super.onStop();
    }
    void showWelcome(){
        int index=prefs.getInt("nextQuote",0);
        prefs.edit().putInt("nextQuote",(index+1)%QUOTES.length).apply();
        welcome=line(true);
        welcome.setGravity(Gravity.CENTER);
        welcome.setPadding(dp(22),dp(14),dp(22),dp(14));
        welcome.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{0xfffff2c9,PAPER,0xffdff5e7}));
        welcome.setOnClickListener(v->dismissWelcome());
        page.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        boolean compact=getResources().getConfiguration().screenHeightDp<440;
        ImageView logo=put(welcome,new ImageView(this),0,false);
        logo.setImageResource(R.drawable.basket);
        logo.getLayoutParams().height=dp(compact?86:150);
        TextView brand=put(welcome,label("Mom’s List",compact?32:42,GREEN,true),10,false);
        brand.setTypeface(Typeface.create("serif",Typeface.BOLD));
        brand.setGravity(Gravity.CENTER);
        TextView quote=put(welcome,label(QUOTES[index],18,INK,false),12,false);
        quote.setGravity(Gravity.CENTER);
        quote.setTypeface(Typeface.create("serif",Typeface.ITALIC));
        quote.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        root.addView(welcome,new FrameLayout.LayoutParams(-1,-1));
        logo.setScaleX(.83f);logo.setScaleY(.83f);
        logo.animate().scaleX(1).scaleY(1).setDuration(390)
            .setInterpolator(new android.view.animation.OvershootInterpolator(1.4f)).start();
        quote.setAlpha(0);quote.setTranslationY(dp(10));
        quote.animate().alpha(1).translationY(0).setStartDelay(430).setDuration(280).start();
        welcome.postDelayed(closeIntro,2550);
    }

    boolean ta;
    String t(String en,String tamil){return ta?tamil:en;}
    final ArrayList<Item> items=new ArrayList<>();
    final String[] units={"pcs","kg","g","L","ml","pack","dozen"};
    SharedPreferences prefs;
    LinearLayout page, rows;
    TextView counter;
    ProgressBar bar;
    EditText name, qty;
    Spinner unit;
    String undo;
    Button restore;
    static class Item {
        String name, qty, unit;
        boolean picked;
        Item(String n,String q,String u,boolean p){name=n; qty=q; unit=u; picked=p;}
    }
    int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
    GradientDrawable bg(int color,int radius){
        GradientDrawable d=new GradientDrawable();
        d.setCornerRadius(dp(radius)); d.setColor(color); return d;
    }
    LinearLayout line(boolean vertical){
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(vertical?LinearLayout.VERTICAL:LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }
    <T extends View> T put(LinearLayout l,T view,int gap,boolean fill){
        boolean vertical=l.getOrientation()==LinearLayout.VERTICAL;
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(vertical?-1:fill?0:-2,-2,fill?1:0);
        if(vertical)p.topMargin=dp(gap); else p.setMarginStart(dp(gap));
        l.addView(view,p); return view;
    }
    TextView label(String s,int size,int color,boolean bold){
        TextView t=new TextView(this); t.setText(s); t.setTextColor(color);
        t.setTextSize(size); if(bold)t.setTypeface(Typeface.DEFAULT_BOLD); return t;
    }
    Button button(String s,int color,View.OnClickListener action){
        Button b=new Button(this); b.setAllCaps(false); b.setText(s);
        b.setTextSize(15); b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setMinWidth(0); b.setMinimumWidth(0); b.setMinHeight(dp(48));
        b.setTextColor(color==GREEN?WHITE:GREEN);
        b.setBackground(new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(0x22757575),bg(color,16),null));
        b.setPadding(dp(12),dp(9),dp(12),dp(9)); b.setElevation(0);
        b.setOnClickListener(action); return b;
    }
    EditText input(String hint,String value){
        EditText e=new EditText(this); e.setSingleLine(); e.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG); e.setHint(hint);
        e.setText(value); e.setTextSize(17); e.setTextColor(INK); e.setHintTextColor(MUTED);
        e.setContentDescription(hint); e.setMinHeight(dp(52)); e.setBackground(bg(0xfff2f5ed,14));
        e.setPadding(dp(12),dp(8),dp(10),dp(8)); return e;
    }
    Spinner units(String current){
        Spinner s=new Spinner(this); s.setContentDescription(t("Unit","அலகு"));
        ArrayAdapter<String> a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,units);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        s.setAdapter(a); s.setSelection(Math.max(0,a.getPosition(current)));
        s.setMinimumHeight(dp(48)); return s;
    }
    void tip(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        prefs=getSharedPreferences("shopping",MODE_PRIVATE);
        ta=prefs.getBoolean("ta","ta".equals(Locale.getDefault().getLanguage()));
        decode(prefs.getString("items","[]"));
        getWindow().setStatusBarColor(PAPER);
        getWindow().setNavigationBarColor(GREEN);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        ScrollView scroll=new ScrollView(this); scroll.setBackgroundColor(PAPER);
        scroll.setFillViewport(true);
        scroll.setOnApplyWindowInsetsListener((v,insets)->{
            v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());
            return insets;
        });
        page=line(true); page.setGravity(Gravity.TOP); page.setPadding(dp(18),dp(18),dp(18),dp(28));
        scroll.addView(page);
        root=new FrameLayout(this); root.addView(scroll); setContentView(root);
        showOnStart=state==null;
        page.setFocusableInTouchMode(true);page.requestFocus();
        LinearLayout head=put(page,line(false),0,false);
        TextView title=put(head,label("Mom’s List",32,GREEN,true),0,true);
        title.setTypeface(Typeface.create("serif",Typeface.BOLD));
        put(head,button(ta?"EN":"தமிழ்",SOFT,v->{
            prefs.edit().putBoolean("ta",!ta).apply();recreate();
        }),4,false).setContentDescription(t("Switch to Tamil","ஆங்கிலத்திற்கு மாற்று"));
        LinearLayout hero=put(page,line(false),12,false);
        hero.setPadding(dp(16),dp(9),dp(10),dp(9));
        hero.setBackground(bg(GREEN,24));
        LinearLayout info=put(hero,line(true),0,true);
        TextView caption=put(info,label(t("MY BASKET","என் கூடை"),12,GOLD,true),0,false);
        caption.setLetterSpacing(.1f);
        counter=put(info,label("",17,WHITE,true),5,false);
        ImageView art=put(hero,new ImageView(this),8,false);
        art.setImageResource(R.drawable.basket);
        art.getLayoutParams().height=dp(72);art.getLayoutParams().width=dp(72);
        bar=put(info,new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal),6,false);
        bar.setProgressTintList(android.content.res.ColorStateList.valueOf(0xffffc458));
        bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff43816a));
        LinearLayout form=put(page,line(true),12,false);
        form.setPadding(dp(12),dp(12),dp(12),dp(12));
        form.setBackground(bg(WHITE,22));form.setElevation(dp(2));
        
        name=put(form,input(t("Item, e.g. Toor dal","பொருள், எ.கா. அரிசி"),""),0,false);
        LinearLayout fields=put(form,line(false),8,false);
        qty=put(fields,input(t("Qty","அளவு"),""),0,true);
        qty.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
        unit=put(fields,units("pcs"),4,false);
        put(fields,button(t("+ Add","+ சேர்"),GREEN,v->addItem()),4,false);
        name.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        name.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_NEXT);
        name.setOnEditorActionListener((v,id,event)->{qty.requestFocus();return true;});
        qty.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
        qty.setOnEditorActionListener((v,id,event)->{
            if(event==null||event.getAction()==KeyEvent.ACTION_UP)addItem();
            return true;
        });
        put(page,label(t("Quick picks","விரைவு தேர்வு"),15,MUTED,true),16,false);
        HorizontalScrollView shortcuts=put(page,new HorizontalScrollView(this),6,false);
        shortcuts.setHorizontalScrollBarEnabled(false);
        LinearLayout chips=line(false); shortcuts.addView(chips);
        String[] labels={"அரிசி","பால்","துவரம் பருப்பு","தக்காளி","வெங்காயம்","கோதுமை மாவு","சர்க்கரை","உப்பு","சமையல் எண்ணெய்","உருளைக்கிழங்கு","தேயிலை","பிரெட்","சோப்பு","சலவைத் தூள்"};
        String[] pictures={"🍚","🥛","🥣","🍅","🧅","🌾","🍬","🧂","🍶","🥔","🍵","🍞","🧼","💧"};
        int[] shades={0xffffebbd,0xffdceffe,0xffffdfc6,0xffffded9,0xffefe2fc,SOFT};
        for(String food:new String[]{"Rice","Milk","Toor dal","Tomato","Onion","Wheat atta","Sugar","Salt","Cooking oil","Potato","Tea powder","Bread","Soap","Detergent"}){
            String local=ta?labels[chips.getChildCount()]:food;
            int pos=chips.getChildCount();
            Button chip=put(chips,button(local,shades[pos%shades.length],v->{
                v.animate().scaleX(.92f).scaleY(.92f).setDuration(85).withEndAction(
                    ()->v.animate().scaleX(1).scaleY(1).setDuration(130).start()).start();
                name.setText(local); qty.setText("");
                unit.setSelection(food.equals("Milk")||food.equals("Cooking oil")?3:
                    Arrays.asList("Bread","Soap","Detergent").contains(food)?0:1);
                qty.requestFocus();
            }),pos==0?0:7,false);
            Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setTextSize(dp(20));paint.setTextAlign(Paint.Align.CENTER);
            Bitmap pic=Bitmap.createBitmap(dp(28),dp(28),Bitmap.Config.ARGB_8888);
            new Canvas(pic).drawText(pictures[pos],dp(14),dp(21),paint);
            chip.setCompoundDrawablesWithIntrinsicBounds(new android.graphics.drawable.BitmapDrawable(getResources(),pic),null,null,null);
            chip.setCompoundDrawablePadding(dp(4));
        }
        rows=put(page,line(true),10,false);
        tools=put(page,line(true),0,false);
        put(tools,button(t("Share","பகிர்"),GREEN,v->share()),14,false);
        LinearLayout actions=put(tools,line(false),8,false);
        put(actions,button(t("Clear picked","எடுத்ததை நீக்கு"),SOFT,v->clear(true)),0,true);
        put(actions,button(t("Clear all","அனைத்தையும் நீக்கு"),WHITE,v->clear(false)),8,true);
        restore=put(page,button(t("Undo last change","முந்தைய நிலைக்குத் திரும்பு"),GOLD,v->{
            if(undo!=null){decode(undo);undo=null;save();}
        }),8,false);
        if(state!=null){
            name.setText(state.getString("name"));qty.setText(state.getString("qty"));
            unit.setSelection(state.getInt("unit"));undo=state.getString("undo");
        }
        render();
    }
    @Override protected void onSaveInstanceState(Bundle b){
        super.onSaveInstanceState(b);b.putString("name",name.getText().toString());
        b.putString("qty",qty.getText().toString());b.putInt("unit",unit.getSelectedItemPosition());
        b.putString("undo",undo);
    }
    String encode(){
        JSONArray all=new JSONArray();
        for(Item i:items)all.put(new JSONArray().put(i.name).put(i.qty).put(i.unit).put(i.picked));
        return all.toString();
    }
    void decode(String json){
        try{
            JSONArray all=new JSONArray(json);
            ArrayList<Item> loaded=new ArrayList<>();
            for(int n=0;n<all.length();n++){
                JSONArray a=all.getJSONArray(n);
                loaded.add(new Item(a.getString(0),a.getString(1),a.getString(2),a.getBoolean(3)));
            }
            items.clear();items.addAll(loaded);
        }catch(JSONException e){tip(t("Could not read saved list.","பட்டியலைத் திறக்க முடியவில்லை."));}
    }
    void save(){prefs.edit().putString("items",encode()).apply();render();}
    boolean valid(EditText n,EditText q){
        if(n.getText().toString().trim().isEmpty()){n.setError(t("Enter an item","பொருளை உள்ளிடவும்"));return false;}
        String value=q.getText().toString().trim().replace(',','.');
        if(!value.isEmpty()){
            try{
                if(!value.matches("[0-9]*[.]?[0-9]+")||new java.math.BigDecimal(value).signum()<=0)throw new NumberFormatException();
            }catch(NumberFormatException e){q.setError(t("Enter a positive quantity","பூஜ்ஜியத்திற்கு மேல் உள்ளிடவும்"));return false;}
        }
        return true;
    }
    String amount(EditText q){
        String v=q.getText().toString().trim();return v.isEmpty()?"1":v.replace(',','.');
    }
    void addItem(){
        if(!valid(name,qty))return;
        undo=encode();
        items.add(new Item(name.getText().toString().trim(),amount(qty),unit.getSelectedItem().toString(),false));
        name.setText(""); qty.setText(""); unit.setSelection(0);
        ((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE))
            .hideSoftInputFromWindow(name.getWindowToken(),0);
        name.clearFocus();qty.clearFocus();save();
    }
    void render(){
        rows.removeAllViews();int count=0;
        for(Item i:items)if(i.picked)count++;
        counter.setText(items.isEmpty()?t("Ready for your next trip","இன்று என்ன வாங்கலாம்?"):t(count+" of "+items.size()+" picked",items.size()+" இல் "+count+" எடுத்தவை")+(count==items.size()?t("  ·  All done!","  ·  முடிந்தது!"):""));
        bar.setMax(Math.max(1,items.size()));bar.setProgress(count);
        tools.setVisibility(items.isEmpty()?View.GONE:View.VISIBLE);
        restore.setVisibility(undo==null?View.GONE:View.VISIBLE);
        if(items.isEmpty()){
            TextView bloom=put(rows,label("✦   ♡   ✦",23,0xffac5919,true),14,false);
            bloom.setGravity(Gravity.CENTER);
            bloom.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            put(rows,label(t("Your basket is empty","கூடை காலியாக உள்ளது"),20,GREEN,true),12,false).setGravity(Gravity.CENTER);
            put(rows,label(t("Pick a favourite above or enter your first item.","மேலே தேர்வு செய்யவும் அல்லது பொருளை உள்ளிடவும்."),15,MUTED,false),6,false).setGravity(Gravity.CENTER);
        }
        for(boolean picked:new boolean[]{false,true})for(Item i:items){
            if(i.picked!=picked)continue;
            LinearLayout row=put(rows,line(false),8,false);
            row.setBackground(bg(picked?SOFT:WHITE,18));row.setElevation(dp(1));
            row.setPadding(dp(8),dp(6),dp(8),dp(6));
            CheckBox box=put(row,new CheckBox(this),0,true);
            box.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);box.setText(i.name+"\n"+i.qty+" "+i.unit);box.setTextSize(17);
            box.setTextColor(picked?MUTED:INK); box.setMinHeight(dp(54));box.setChecked(picked);
            box.setButtonTintList(android.content.res.ColorStateList.valueOf(GREEN));
            if(picked)box.setPaintFlags(box.getPaintFlags()|Paint.STRIKE_THRU_TEXT_FLAG);
            box.setOnClickListener(v->{undo=encode();i.picked=box.isChecked();save();});
            put(row,button(t("Edit","திருத்து"),PAPER,v->edit(i)),6,false).setContentDescription(t("Edit ","திருத்து ")+i.name);
        }
    }
    void edit(Item i){
        LinearLayout panel=line(true);panel.setPadding(dp(20),dp(8),dp(20),0);
        EditText n=put(panel,input(t("Item","பொருள்"),i.name),0,false);
        EditText q=put(panel,input(t("Quantity","அளவு"),i.qty),6,false);
        q.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
        Spinner u=put(panel,units(i.unit),4,false);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(t("Edit item","பொருளைத் திருத்து")).setView(panel)
            .setNegativeButton(t("Cancel","ரத்து"),null).setNeutralButton(t("Delete","நீக்கு"),(d,w)->{
                undo=encode();items.remove(i);save();
            }).setPositiveButton(t("Save","சேமி"),null).show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            if(!valid(n,q))return;
            undo=encode();i.name=n.getText().toString().trim();i.qty=amount(q);
            i.unit=u.getSelectedItem().toString();dialog.dismiss();save();
        });
    }
    void clear(boolean pickedOnly){
        if(items.isEmpty())return;
        if(pickedOnly){
            if(bar.getProgress()==0){tip(t("No picked items yet","இன்னும் எதுவும் எடுக்கவில்லை"));return;}
            undo=encode();
            for(int k=items.size()-1;k>=0;k--)if(items.get(k).picked)items.remove(k);
            save();
        }else new AlertDialog.Builder(this).setTitle(t("Clear the entire list?","அனைத்தையும் நீக்கவா?"))
            .setMessage(t("This removes all "+items.size()+" items, including anything still to buy.","வாங்க வேண்டியவை உட்பட அனைத்தும் நீக்கப்படும்."))
            .setNegativeButton(t("Keep list","வேண்டாம்"),null).setPositiveButton(t("Clear all","அனைத்தையும் நீக்கு"),(d,w)->{
                undo=encode();items.clear();save();
            }).show();
    }
    void share(){
        if(items.isEmpty()){tip(t("Add something first","முதலில் பொருளைச் சேர்க்கவும்"));return;}
        StringBuilder s=new StringBuilder("Mom’s List\n");
        for(Item i:items)s.append(i.picked?"✓ ":"□ ").append(i.name).append(" — ")
            .append(i.qty).append(" ").append(i.unit).append("\n");
        sharing=true;
        startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT,s.toString()),t("Share grocery list","பட்டியலைப் பகிர்")));
    }
}
