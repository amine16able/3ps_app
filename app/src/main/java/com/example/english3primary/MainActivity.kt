package com.example.english3primary

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {
    private lateinit var root: LinearLayout
    private var tts: TextToSpeech? = null
    private val prefs by lazy { getSharedPreferences("student", Context.MODE_PRIVATE) }
    private var firstName = ""
    private var age = 8

    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); tts = TextToSpeech(this, this); showStart() }
    override fun onInit(status: Int) { if (status == TextToSpeech.SUCCESS) tts?.language = Locale.US }
    override fun onDestroy() { tts?.stop(); tts?.shutdown(); super.onDestroy() }

    private fun base(title: String): LinearLayout {
        root = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(28,24,28,24); setBackgroundColor(getColor(R.color.bg)) }
        val bar = TextView(this).apply { text=title; textSize=25f; setTextColor(getColor(R.color.primary)); gravity=Gravity.CENTER; setPadding(0,8,0,22) }
        root.addView(bar, LinearLayout.LayoutParams(-1,-2)); setContentView(root); return root
    }
    private fun button(text:String, action:()->Unit): Button = Button(this).apply { this.text=text; textSize=17f; setOnClickListener{action()}; root.addView(this, LinearLayout.LayoutParams(-1,60).apply{setMargins(0,8,0,8)}) }
    private fun speak(text:String) { tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "utt") }
    private fun label(text:String,size:Float=18f) { root.addView(TextView(this).apply{this.text=text;textSize=size;setTextColor(getColor(R.color.text));setPadding(4,8,4,8)}) }

    private fun showStart() {
        val r=base("🌟 English 3 Primary")
        label("Welcome! Let’s learn English together.",21f)
        if (prefs.contains("firstName")) { firstName=prefs.getString("firstName","") ?: ""; age=prefs.getInt("age",8); button("Continue as $firstName") { home() }; button("Edit student profile") { profile() } }
        else button("Create my profile") { profile() }
    }
    private fun profile() {
        base("👤 Student Profile")
        label("First name")
        val name=EditText(this).apply{hint="e.g. Adam"}; root.addView(name,LinearLayout.LayoutParams(-1,60))
        label("Last name")
        val last=EditText(this).apply{hint="e.g. Ben Ali"}; root.addView(last,LinearLayout.LayoutParams(-1,60))
        label("Age")
        val ageEdit=EditText(this).apply{hint="8";inputType=2}; root.addView(ageEdit,LinearLayout.LayoutParams(-1,60))
        button("Save and continue") {
            firstName=name.text.toString().trim().ifBlank{"Student"}; age=ageEdit.text.toString().toIntOrNull() ?: 8
            prefs.edit().putString("firstName",firstName).putString("lastName",last.text.toString()).putInt("age",age).apply(); home()
        }
    }
    private fun home() {
        base("🏠 Hello, $firstName!")
        label("Grade 3 Primary • Pre-Sequence",20f)
        label("Choose a lesson:")
        button("🔤 Lesson 1 — The Alphabet") { alphabet() }
        button("🏫 Lesson 2 — Classroom Instructions") { classroom() }
        button("👋 Lesson 3 — Introducing Myself") { intro() }
        button("⭐ My Progress") { progress() }
    }
    private fun alphabet() {
        base("🔤 The Alphabet")
        label("Tap a letter to hear its name. Then practice matching capital and small letters.")
        val grid=GridLayout(this).apply{columnCount=4}
        ('A'..'Z').forEach { c -> val b=Button(this).apply{text="$c  ${c.lowercaseChar()}";textSize=20f;setOnClickListener{speak(c.toString())}}; grid.addView(b,GridLayout.LayoutParams().apply{width=0;height=70;columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f);setMargins(3,3,3,3)}) }
        root.addView(grid,LinearLayout.LayoutParams(-1,0,1f)); button("Practice: Capital → Small") { matching() }; button("Back") { home() }
    }
    private fun matching() {
        base("🧩 Match Capital & Small")
        val pairs=listOf("A" to "a","B" to "b","C" to "c","D" to "d","E" to "e")
        label("Choose the small letter for the capital letter shown.")
        var index=0; var score=0; val q=TextView(this).apply{textSize=32f;gravity=Gravity.CENTER}; root.addView(q,LinearLayout.LayoutParams(-1,90))
        val choices=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL}; root.addView(choices,LinearLayout.LayoutParams(-1,-2))
        fun next(){ if(index>=pairs.size){showResult("Matching",score,pairs.size);return}; q.text=pairs[index].first; choices.removeAllViews(); val correct=pairs[index].second; val opts=(listOf(correct)+listOf("x","p","m").filter{it!=correct}.shuffled().take(2)).shuffled(); opts.forEach{o->val b=Button(this).apply{text=o;textSize=22f;setOnClickListener{if(o==correct)score++;index++;next()}};choices.addView(b)} }
        next(); button("Back") { alphabet() }
    }
    private fun classroom() {
        base("🏫 Classroom Instructions")
        label("Listen, understand, and choose the correct instruction.")
        val items=listOf("Stand up.","Sit down.","Listen.","Look.","Repeat.","Open your book.","Close your book.","Raise your hand.")
        items.forEach { s -> button("🔊  $s") { speak(s) } }
        button("Practice") { classroomQuiz(items) }; button("Back") { home() }
    }
    private fun classroomQuiz(items:List<String>) {
        base("🎯 Classroom Quiz"); var i=0;var score=0; val q=TextView(this).apply{textSize=22f;gravity=Gravity.CENTER};root.addView(q,LinearLayout.LayoutParams(-1,80)); val box=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL};root.addView(box)
        fun next(){if(i>=items.size){showResult("Classroom Instructions",score,items.size);return};val correct=items[i];q.text="Which instruction should you choose?";box.removeAllViews(); val opts=(listOf(correct)+items.shuffled().filter{it!=correct}.take(2)).shuffled();opts.forEach{o->val b=Button(this).apply{text=o;setOnClickListener{if(o==correct)score++;i++;next()}};box.addView(b)};speak(correct)};next();button("Back"){classroom()}
    }
    private fun intro() {
        base("👋 Introducing Myself")
        label("The app uses your profile to personalize the lesson.",19f)
        val lines=listOf("Hello!","My name is $firstName.","I am $age years old.")
        lines.forEach { s -> button("🔊  $s") { speak(s) } }
        label("Now practice:",20f); button("My name is…") { speak("My name is $firstName") }; button("How old are you?") { speak("How old are you?") }; button("Assessment") { introQuiz() }; button("Back") { home() }
    }
    private fun introQuiz(){base("📝 Introducing Myself — Assessment");var score=0; label("Complete your introduction:",20f); val a=Button(this).apply{text="My name is $firstName.";setOnClickListener{score++;showResult("Introducing Myself",score,1)}};root.addView(a,LinearLayout.LayoutParams(-1,60)); val b=Button(this).apply{text="My name is Sarah.";setOnClickListener{showResult("Introducing Myself",score,1)}};root.addView(b,LinearLayout.LayoutParams(-1,60));button("Back"){intro()}}
    private fun showResult(lesson:String,score:Int,total:Int){base("🏆 Great job!");label(lesson,21f);label("Score: $score / $total",25f);label(if(score==total)"Excellent! 🌟" else "Good try! Keep practicing. 💪",20f);button("Back to Home"){home()}}
    private fun progress(){base("⭐ My Progress");label("Student: $firstName",20f);label("Age: $age",18f);label("Pre-Sequence",18f);label("✓ 3 lessons available",18f);label("Keep learning and collect more stars! 🌟",19f);button("Back") { home() }}
}
