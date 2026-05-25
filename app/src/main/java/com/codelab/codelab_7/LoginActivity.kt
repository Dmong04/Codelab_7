package com.codelab.codelab_7

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch
import androidx.core.content.edit

class LoginActivity : AppCompatActivity() {

    private lateinit var credentialManager: CredentialManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        credentialManager = CredentialManager.create(applicationContext)

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnGoogleSignIn)
            .setOnClickListener {
                startGoogleSignIn()
            }
    }

    private fun startGoogleSignIn() {
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(getString(R.string.web_client_id))
            .setAutoSelectEnabled(false)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        lifecycleScope.launch {
            try {
                val result = credentialManager.getCredential(
                    request = request,
                    context = this@LoginActivity
                )

                val credential = result.credential
                if (credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data)
                    Log.d(TAG, "Login OK: ${googleIdToken.id} | token=${googleIdToken.idToken.take(20)}...")

                    // Guardar sesión en SharedPreferences
                    getSharedPreferences("auth", MODE_PRIVATE).edit {
                        putString("email", googleIdToken.id)
                            .putString("name", googleIdToken.displayName)
                            .putString("photo", googleIdToken.profilePictureUri?.toString())
                    }

                    navigateToProfile()
                } else {
                    Toast.makeText(this@LoginActivity, "Error: credencial no reconocida", Toast.LENGTH_SHORT).show()
                }

            } catch (e: GetCredentialException) {
                Log.e(TAG, "Sign-in failed: ${e.message}")
                Toast.makeText(this@LoginActivity, "Error al iniciar sesión: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun navigateToProfile() {
        startActivity(Intent(this, ProfileActivity::class.java))
        finish()
    }

    companion object {
        private const val TAG = "AuthDemo"
    }
}