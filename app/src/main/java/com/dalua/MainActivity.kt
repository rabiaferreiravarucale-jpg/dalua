package com.dalua

import android.os.Bundle
import android.text.InputType
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }
    private lateinit var status: TextView
    private lateinit var friends: LinearLayout
    private val navy = 0xFF0B1730.toInt()
    private val panel = 0xFF16264A.toInt()
    private val blue = 0xFF2F6BFF.toInt()
    private val white = 0xFFFFFFFF.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showUi()
        val user = auth.currentUser
        if (user == null) {
            auth.signInAnonymously()
                .addOnSuccessListener {
                    status.text = "Conta criada. Regista o teu número."
                    loadFriends()
                }
                .addOnFailureListener {
                    status.text = "Firebase: ${it.localizedMessage}"
                }
        } else {
            status.text = "Sessão iniciada."
            loadFriends()
        }
    }

    private fun showUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(44, 56, 44, 40)
            setBackgroundColor(navy)
        }
        root.addView(TextView(this).apply {
            text = "Da-lua Mensagens"; textSize = 27f; setTextColor(white)
        })
        root.addView(TextView(this).apply {
            text = "Conectados, mesmo sem internet."
            textSize = 14f; setTextColor(0xFF9AAAC0.toInt()); setPadding(0, 10, 0, 36)
        })
        status = TextView(this).apply {
            text = "A iniciar..."; setTextColor(white)
            setPadding(28, 28, 28, 28); setBackgroundColor(panel)
        }
        root.addView(status)
        root.addView(button("Registar / atualizar o meu número") { registerNumber() })
        root.addView(button("Adicionar amigo pelo número") { addFriend() })
        root.addView(TextView(this).apply {
            text = "Conversas"; textSize = 20f; setTextColor(white); setPadding(0, 48, 0, 20)
        })
        friends = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(friends)
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun button(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        setTextColor(white)
        backgroundTintList = android.content.res.ColorStateList.valueOf(blue)
        setOnClickListener { action() }
    }

    private fun askNumber(title: String, onOk: (String) -> Unit) {
        val box = EditText(this).apply {
            hint = "Número com indicativo, ex.: +258841234567"
            inputType = InputType.TYPE_CLASS_PHONE
        }
        AlertDialog.Builder(this).setTitle(title).setView(box)
            .setPositiveButton("OK") { _, _ ->
                val n = box.text.toString().trim()
                if (n.length >= 8) onOk(n) else toast("Número inválido")
            }
            .setNegativeButton("Cancelar", null).show()
    }

    private fun registerNumber() {
        val uid = auth.currentUser?.uid ?: return toast("Sem sessão ainda")
        askNumber("O teu número") { n ->
            db.collection("users").document(uid).set(mapOf("phone" to n))
                .addOnSuccessListener { status.text = "Número registado: $n" }
                .addOnFailureListener { status.text = "Erro: ${it.localizedMessage}" }
        }
    }

    private fun addFriend() {
        val uid = auth.currentUser?.uid ?: return toast("Sem sessão ainda")
        askNumber("Número do amigo") { n ->
            db.collection("users").whereEqualTo("phone", n).get()
                .addOnSuccessListener { res ->
                    val doc = res.documents.firstOrNull()
                    if (doc == null) { toast("Esse número ainda não está registado"); return@addOnSuccessListener }
                    db.collection("users").document(uid).collection("friends")
                        .document(doc.id).set(mapOf("phone" to n))
                        .addOnSuccessListener { toast("Amigo adicionado"); loadFriends() }
                }
                .addOnFailureListener { toast("Erro: ${it.localizedMessage}") }
        }
    }

    private fun loadFriends() {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).collection("friends").get()
            .addOnSuccessListener { res ->
                friends.removeAllViews()
                if (res.isEmpty) {
                    friends.addView(TextView(this).apply {
                        text = "Ainda sem amigos."; setTextColor(0xFF9AAAC0.toInt())
                    })
                }
                for (d in res.documents) {
                    friends.addView(TextView(this).apply {
                        text = d.getString("phone") ?: d.id
                        setTextColor(white); textSize = 17f
                        setPadding(28, 28, 28, 28); setBackgroundColor(panel)
                    })
                }
            }
    }

    private fun toast(m: String) = Toast.makeText(this, m, Toast.LENGTH_LONG).show()
}
