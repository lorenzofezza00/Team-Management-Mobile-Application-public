package com.example.teammanagementapp.login

import android.content.Intent
import android.os.Build
import androidx.activity.result.ActivityResultLauncher
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.android.gms.common.SignInButton
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.teammanagementapp.Factory
import com.example.teammanagementapp.TeamManagementGUI
import com.example.teammanagementapp.TeamManagementModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginScreenModel(model: TeamManagementModel) : ViewModel() {
    private val _authState = MutableStateFlow(Firebase.auth.currentUser != null)
    val authState: StateFlow<Boolean> = _authState

    private val firebaseAuth: FirebaseAuth = Firebase.auth

    init {
        firebaseAuth.addAuthStateListener { auth ->
            _authState.value = auth.currentUser != null
        }
    }
}


@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun LoginScreen(
    firebaseAuth: FirebaseAuth,
    signInLauncher: ActivityResultLauncher<Intent>,
    googleSignInManager: GoogleSignInManager,
    vm: LoginScreenModel = viewModel(factory = Factory(LocalContext.current)),
    onGoogleSignInClick: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val isSignedIn = vm.authState.collectAsState().value

//    var currentUser by remember { mutableStateOf(firebaseAuth.currentUser) }
//
//    DisposableEffect(firebaseAuth) {
//        val authStateListener = FirebaseAuth.AuthStateListener { auth ->
//            currentUser = auth.currentUser
//        }
//        firebaseAuth.addAuthStateListener(authStateListener)
//        onDispose {
//            firebaseAuth.removeAuthStateListener(authStateListener)
//        }
//    }

    if (!isSignedIn) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Login", style = MaterialTheme.typography.headlineLarge)

            Spacer(modifier = Modifier.height(16.dp))

            AndroidView(factory = {
                SignInButton(it).apply {
                    setSize(SignInButton.SIZE_WIDE)
                    setOnClickListener {
                        coroutineScope.launch {
                            onGoogleSignInClick()
                        }
                    }
                }
            })
        }
    } else {
        TeamManagementGUI(
            firebaseAuth = googleSignInManager.firebaseAuth,
            signInLauncher = signInLauncher,
            googleSignInManager = googleSignInManager,
        ) {
            Firebase.auth.signOut()
            googleSignInManager.googleSignInClient.signOut()
        }
    }
}
