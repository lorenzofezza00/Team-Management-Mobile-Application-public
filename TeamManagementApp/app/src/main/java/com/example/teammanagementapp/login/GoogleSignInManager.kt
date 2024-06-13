package com.example.teammanagementapp.login

import android.app.Activity
import android.content.Intent
import android.util.Log
import com.example.teammanagementapp.R
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider

class GoogleSignInManager(private val activity: Activity) {

    private val googleSignInClient: GoogleSignInClient
    val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()

    init {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(activity.getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(activity, gso)
    }

    val signInIntent: Intent
        get() = googleSignInClient.signInIntent

    fun handleSignInResult(data: Intent?, onSignInResult: (Boolean) -> Unit) {
        val task = GoogleSignIn.getSignedInAccountFromIntent(data)
        try {
            val account = task.getResult(ApiException::class.java)
            Log.d("GoogleSignIn", "firebaseAuthWithGoogle:" + account.id)
            firebaseAuthWithGoogle(account, onSignInResult)
        } catch (e: ApiException) {
            Log.w("GoogleSignIn", "signInResult:failed code=" + e.statusCode)
            onSignInResult(false)
        }
    }

    private fun firebaseAuthWithGoogle(account: GoogleSignInAccount?, onSignInResult: (Boolean) -> Unit) {
        val credential = GoogleAuthProvider.getCredential(account?.idToken, null)
        firebaseAuth.signInWithCredential(credential)
            .addOnCompleteListener(activity) { task ->
                if (task.isSuccessful) {
                    Log.d("GoogleSignIn", "signInWithCredential:success")
                    onSignInResult(true)
                } else {
                    Log.w("GoogleSignIn", "signInWithCredential:failure", task.exception)
                    onSignInResult(false)
                }
            }
    }
}
