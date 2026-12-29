package com.example.grabt.auth

import com.google.firebase.auth.FirebaseAuth

// Helper object that handles all Firebase Authentication operations
object AuthManager {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    // Create a new user account in Firebase with email and password
    fun signUp(
        email: String,
        password: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (password.length < 6) {
            onError("A password deve ter pelo menos 6 caracteres.")
            return
        }

        auth.createUserWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = task.result.user?.uid ?: ""
                    onSuccess(uid)
                } else {
                    val message = task.exception?.localizedMessage ?: "Erro ao criar conta."
                    onError(message)
                }
            }
    }

    // Sign in an existing user in Firebase with email and password
    fun signIn(
        email: String,
        password: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = task.result.user?.uid ?: ""
                    onSuccess(uid)
                } else {
                    onError("Email ou password incorretos.")
                }
            }
    }

    // Sign out the current Firebase user
    fun signOut() {
        auth.signOut()
    }

    // Get the currently signed-in user's Firebase UID (or null if logged out)
    fun getCurrentUid(): String? {
        return auth.currentUser?.uid
    }
}
