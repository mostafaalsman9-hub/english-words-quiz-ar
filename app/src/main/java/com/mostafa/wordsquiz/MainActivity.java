package com.mostafa.wordsquiz;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    final boolean ar = Locale.getDefault().getLanguage().equals("ar");
    final String[] EN = {
        "apple",
        "book",
        "water",
        "house",
        "friend",
        "school",
        "teacher",
        "student",
        "table",
        "window",
        "door",
        "car",
        "street",
        "city",
        "country",
        "family",
        "mother",
        "father",
        "brother",
        "sister",
        "morning",
        "night",
        "day",
        "week",
        "month",
        "year",
        "time",
        "money",
        "food",
        "bread",
        "milk",
        "tea",
        "big",
        "small",
        "happy",
        "sad",
        "fast",
        "slow",
        "hot",
        "cold",
        "new",
        "old",
        "good",
        "bad",
        "beautiful",
        "difficult",
        "easy",
        "important",
        "learn",
        "write",
        "read",
        "speak",
        "listen",
        "work",
        "play",
        "sleep",
        "eat",
        "drink",
        "walk",
        "think"
    };
    final String[] AR = {
        "تفاحة",
        "كتاب",
        "ماء",
        "بيت",
        "صديق",
        "مدرسة",
        "معلم",
        "طالب",
        "طاولة",
        "شباك",
        "باب",
        "سيارة",
        "شارع",
        "مدينة",
        "دولة",
        "عائلة",
        "أم",
        "أب",
        "أخ",
        "أخت",
        "صباح",
        "ليل",
        "يوم",
        "أسبوع",
        "شهر",
        "سنة",
        "وقت",
        "فلوس",
        "طعام",
        "خبز",
        "لبن",
        "شاي",
        "كبير",
        "صغير",
        "سعيد",
        "حزين",
        "سريع",
        "بطيء",
        "ساخن",
        "بارد",
        "جديد",
        "قديم",
        "جيد",
        "سيئ",
        "جميل",
        "صعب",
        "سهل",
        "مهم",
        "يتعلم",
        "يكتب",
        "يقرأ",
        "يتكلم",
        "يسمع",
        "يعمل",
        "يلعب",
        "ينام",
        "يأكل",
        "يشرب",
        "يمشي",
        "يفكر"
    };
    final Button[] opts = new Button[4];
    final Random rnd = new Random();
    final Handler handler = new Handler();
    SharedPreferences sp;
    TextView question, info;
    int cur, right = 0, total = 0, streak = 0;
    boolean locked = false;
    int[] choiceIdx = new int[4];

    String t(String en, String a) { return ar ? a : en; }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(t("English Words Quiz", "اختبار كلمات إنجليزي"));
        sp = getSharedPreferences("w", MODE_PRIVATE);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(16), dp(20), dp(16));
        info = new TextView(this);
        info.setGravity(Gravity.CENTER);
        root.addView(info);
        question = new TextView(this);
        question.setTextSize(44);
        question.setGravity(Gravity.CENTER);
        question.setPadding(0, dp(24), 0, dp(24));
        root.addView(question);
        for (int i = 0; i < 4; i++) {
            Button o = new Button(this);
            o.setTextSize(22);
            final int k = i;
            o.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { pick(k); } });
            opts[i] = o;
            root.addView(o);
        }
        setContentView(root);
        next();
    }

    void next() {
        locked = false;
        cur = rnd.nextInt(EN.length);
        List<Integer> pool = new ArrayList<Integer>();
        pool.add(cur);
        while (pool.size() < 4) {
            int w = rnd.nextInt(EN.length);
            if (!pool.contains(w)) pool.add(w);
        }
        Collections.shuffle(pool);
        for (int i = 0; i < 4; i++) {
            choiceIdx[i] = pool.get(i);
            opts[i].setText(AR[choiceIdx[i]]);
            opts[i].setBackgroundResource(android.R.drawable.btn_default);
        }
        question.setText(EN[cur]);
        refresh();
    }

    void pick(int k) {
        if (locked) return;
        locked = true;
        total++;
        if (choiceIdx[k] == cur) {
            right++;
            streak++;
            if (streak > sp.getInt("best", 0)) sp.edit().putInt("best", streak).apply();
            opts[k].setBackgroundColor(Color.parseColor("#66BB6A"));
        } else {
            streak = 0;
            opts[k].setBackgroundColor(Color.parseColor("#EF5350"));
            for (int i = 0; i < 4; i++) if (choiceIdx[i] == cur) opts[i].setBackgroundColor(Color.parseColor("#66BB6A"));
        }
        refresh();
        handler.postDelayed(new Runnable() { public void run() { next(); } }, 1000);
    }

    void refresh() {
        info.setText(t("Correct: ", "صح: ") + right + "/" + total + "   " + t("Streak: ", "ورا بعض: ") + streak + "   " + t("Best: ", "الأفضل: ") + sp.getInt("best", 0));
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
