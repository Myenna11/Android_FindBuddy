package com.mandy.findbuddy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    data class Ui(val email: String = "", val pwd: String = "")
    private val _ui = MutableStateFlow(Ui())
    val ui: StateFlow<Ui> = _ui

    fun onEmail(s: String) = _ui.update { it.copy(email = s) }
    fun onPwd(s: String)   = _ui.update { it.copy(pwd = s) }

    fun login(onOk: () -> Unit, onErr: (String) -> Unit) {
        val auth = FirebaseAuth.getInstance()
        val db   = FirebaseFirestore.getInstance()
        val (e,p) = _ui.value

        viewModelScope.launch {
            auth.signInWithEmailAndPassword(e, p).addOnSuccessListener { onOk() }
                .addOnFailureListener { err ->
                    if (err is FirebaseAuthInvalidUserException) {
                        auth.createUserWithEmailAndPassword(e, p).addOnSuccessListener {
                            db.collection("users").document(it.user!!.uid)
                                .set(mapOf("email" to e, "createdAt" to FieldValue.serverTimestamp()))
                            onOk()
                        }.addOnFailureListener { onErr(it.message ?: "注册失败") }
                    } else onErr(err.message ?: "登录失败")
                }
        }
    }
}
