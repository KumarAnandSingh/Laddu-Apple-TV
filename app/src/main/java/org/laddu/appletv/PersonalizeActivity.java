package org.laddu.appletv;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.text.InputFilter;
import java.util.TreeSet;
import android.view.WindowManager;
import android.widget.*;
import java.util.Arrays;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class PersonalizeActivity extends Activity {
    private static final String[] ALBUMS={"Auto","Art","Destinations","Devotional","Festivals","Photos"};
    private static final int PICK=70;
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private SharedPreferences gallery, home;
    private LinearLayout list;
    private PhotoStore store;
    private boolean busy;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        gallery=getSharedPreferences("gallery",MODE_PRIVATE);
        home=getSharedPreferences("laddu",MODE_PRIVATE);
        store=new PhotoStore(this);
        ScrollView page=new ScrollView(this);
        page.setBackgroundColor(0xff102327);
        list=new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        int margin=getResources().getDisplayMetrics().widthPixels/8;
        list.setPadding(margin,dp(24),margin,dp(48));
        page.addView(list);
        setContentView(page);
        menu(0);
    }

    private int dp(int size) { return Math.round(size*getResources().getDisplayMetrics().density); }

    private GradientDrawable background(int color) {
        GradientDrawable shape=new GradientDrawable();
        shape.setCornerRadius(dp(12));
        shape.setColor(color);
        return shape;
    }

    private void row(String label,Runnable action) {
        Button button=new Button(this);
        button.setAllCaps(false);
        button.setText(label);
        button.setTextSize(18);
        button.setMinHeight(dp(48));
        button.setGravity(android.view.Gravity.START|android.view.Gravity.CENTER_VERTICAL);
        button.setPadding(dp(18),dp(8),dp(18),dp(8));
        StateListDrawable bg=new StateListDrawable();
        bg.addState(new int[]{android.R.attr.state_focused},background(0xffffda89));
        bg.addState(new int[]{android.R.attr.state_pressed},background(0xff42635d));
        bg.addState(new int[]{},background(0xff21393b));
        button.setBackground(bg);
        button.setTextColor(0xfffaf7ee);
        button.setOnFocusChangeListener((v,f)->button.setTextColor(f?0xff102327:0xfffaf7ee));
        button.setOnClickListener(v->{if(busy) notice(R.string.busy); else action.run();});
        LinearLayout.LayoutParams bounds=new LinearLayout.LayoutParams(-1,-2);
        bounds.bottomMargin=dp(6);
        list.addView(button,bounds);
    }

    private void menu(int focus) {
        list.removeAllViews();
        TextView heading=new TextView(this);
        heading.setText(R.string.settings_title);
        heading.setTextSize(29);
        heading.setTextColor(0xffffda89);
        heading.setPadding(0,0,0,dp(12));
        list.addView(heading);
        String album=gallery.getString("album","Auto");
        row(getString(R.string.album,album),()->new AlertDialog.Builder(this)
                .setTitle(R.string.auto_hint).setSingleChoiceItems(ALBUMS,Arrays.asList(ALBUMS).indexOf(album),(dialog,index)->{
                    gallery.edit().putString("album",ALBUMS[index]).apply();
                    dialog.dismiss();
                    menu(0);
                }).show());
        row(getString(R.string.room),()->edit(false));
        row(getString(R.string.import_photos,store.count()),()->confirm(R.string.photo_warning,this::pick));
        row(getString(R.string.birthday),()->edit(true));
        boolean enabled=home.getBoolean("celebrations",true);
        row(getString(R.string.celebrate,getString(enabled?R.string.on:R.string.off)),()->{
            home.edit().putBoolean("celebrations",!enabled).apply();
            menu(4);
        });
        row(getString(R.string.done),this::finish);
        row(getString(R.string.clear_birthday),()->{
            String[] entries=birthdays().toArray(new String[0]);
            if(entries.length==0) { notice(R.string.no_birthdays); return; }
            new AlertDialog.Builder(this).setTitle(R.string.clear_birthday)
                    .setItems(entries,(dialog,index)->confirm(R.string.forget,()->{
                        TreeSet<String> dates=birthdays();
                        dates.remove(entries[index]);
                        home.edit().putStringSet("birthdays",dates).apply();
                        notice(R.string.saved);
                    })).show();
        });
        row(getString(R.string.remove_photos),()->confirm(R.string.erase_warning,()->{
            if(!store.clear()) notice(R.string.erase_error);
            gallery.edit().putLong("revision",System.currentTimeMillis()).apply();
            menu(7);
        }));
        list.getChildAt(focus+1).requestFocus();
    }

    private void confirm(int text,Runnable ok) {
        new AlertDialog.Builder(this).setMessage(text).setNegativeButton(android.R.string.cancel,null)
                .setPositiveButton(android.R.string.ok,(dialog,index)->ok.run()).show();
    }

    private TreeSet<String> birthdays() {
        return new TreeSet<>(home.getStringSet("birthdays",java.util.Collections.emptySet()));
    }

    private void edit(boolean birthday) {
        EditText field=new EditText(this);
        String key="greeting";
        field.setSingleLine(true);
        field.setFilters(new InputFilter[]{new InputFilter.LengthFilter(birthday?18:40)});
        if(!birthday) field.setText(home.getString(key,""));
        field.selectAll();
        new AlertDialog.Builder(this).setTitle(birthday?R.string.birthday_name:R.string.room)
                .setView(field).setNegativeButton(android.R.string.cancel,null)
                .setPositiveButton(android.R.string.ok,(dialog,index)->{
                    String value=field.getText().toString().trim();
                    if(!birthday) {
                        home.edit().putString(key,value).apply();
                        notice(R.string.saved);
                        return;
                    }
                    if(value.isEmpty()) { notice(R.string.birthday_name); return; }
                    DatePickerDialog picker=new DatePickerDialog(this,(view,year,month,day)->{
                        TreeSet<String> dates=birthdays();
                        dates.add(String.format(Locale.ROOT,"%02d-%02d %s",month+1,day,value));
                        home.edit().putStringSet("birthdays",dates).apply();
                        notice(R.string.saved);
                    },2000,0,1);
                    picker.setTitle(R.string.pick_date);
                    picker.show();
                }).show();
    }

    private void pick() {
        Intent request=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType("image/*").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try { startActivityForResult(request,PICK); }
        catch(ActivityNotFoundException | SecurityException unavailable) { notice(R.string.no_picker); }
    }

    @Override protected void onActivityResult(int code,int result,Intent data) {
        super.onActivityResult(code,result,data);
        if(code!=PICK || result!=RESULT_OK || data==null || data.getData()==null) return;
        busy=true;
        notice(R.string.working);
        worker.execute(()->{
            boolean saved=store.add(data.getData());
            if(saved) gallery.edit().putLong("revision",System.currentTimeMillis()).apply();
            runOnUiThread(()->{
                busy=false;
                if(isDestroyed() || isFinishing()) return;
                notice(saved?R.string.import_ok:R.string.import_error);
                menu(2);
            });
        });
    }

    private void notice(int text) { Toast.makeText(this,text,Toast.LENGTH_LONG).show(); }
    @Override protected void onDestroy() { worker.shutdown(); super.onDestroy(); }
}
