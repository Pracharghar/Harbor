
package com.harbor.social

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

private val Navy = Color(0xFF09265D)
private val Blue = Color(0xFF1769E8)
private val LightBg = Color(0xFFF3F6FC)
private val Ink = Color(0xFF17233D)
private val Muted = Color(0xFF77839A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Navy.toArgb()
        window.navigationBarColor = Navy.toArgb()

        setContent {
            MaterialTheme {
                HarborApp()
            }
        }
    }
}

@Composable
fun HarborApp() {
    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }

    var user by remember { mutableStateOf(auth.currentUser) }
    var page by remember { mutableStateOf("Welcome") }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var profileName by remember { mutableStateOf("") }
    var profileUsername by remember { mutableStateOf("") }
    var profileBio by remember { mutableStateOf("") }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            user = firebaseAuth.currentUser
            if (firebaseAuth.currentUser != null) {
                page = "Home"
            } else if (page == "Home" || page == "Profile") {
                page = "Welcome"
            }
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    fun loadProfile(firebaseUser: FirebaseUser) {
        db.collection("users")
            .document(firebaseUser.uid)
            .get()
            .addOnSuccessListener { doc ->
                profileName = doc.getString("displayName")
                    ?: firebaseUser.displayName ?: ""
                profileUsername = doc.getString("username") ?: ""
                profileBio = doc.getString("bio") ?: ""
            }
    }

    fun saveProfile(firebaseUser: FirebaseUser) {
        val data = hashMapOf(
            "uid" to firebaseUser.uid,
            "displayName" to profileName,
            "username" to profileUsername,
            "email" to (firebaseUser.email ?: ""),
            "bio" to profileBio,
            "updatedAt" to System.currentTimeMillis()
        )

        db.collection("users")
            .document(firebaseUser.uid)
            .set(data, SetOptions.merge())
            .addOnSuccessListener {
                message = "Profile updated successfully."
            }
            .addOnFailureListener {
                message = it.localizedMessage ?: "Profile update failed."
            }
    }

    fun register() {
        if (name.isBlank() || username.isBlank() ||
            email.isBlank() || password.length < 6
        ) {
            message = "Fill all fields. Password must be at least 6 characters."
            return
        }

        busy = true
        message = ""

        auth.createUserWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                busy = false
                if (task.isSuccessful) {
                    val newUser = auth.currentUser
                    if (newUser != null) {
                        val data = hashMapOf(
                            "uid" to newUser.uid,
                            "displayName" to name.trim(),
                            "username" to username.trim(),
                            "email" to email.trim(),
                            "bio" to "",
                            "photoUrl" to "",
                            "isPrivate" to false,
                            "createdAt" to System.currentTimeMillis()
                        )

                        db.collection("users")
                            .document(newUser.uid)
                            .set(data)
                            .addOnSuccessListener {
                                profileName = name.trim()
                                profileUsername = username.trim()
                                profileBio = ""
                                message = "Account created successfully."
                                page = "Home"
                            }
                            .addOnFailureListener {
                                message = "Account created, but profile save failed: ${it.localizedMessage}"
                                page = "Home"
                            }
                    }
                } else {
                    message = task.exception?.localizedMessage
                        ?: "Registration failed."
                }
            }
    }

    fun login() {
        if (email.isBlank() || password.isBlank()) {
            message = "Enter email and password."
            return
        }

        busy = true
        message = ""

        auth.signInWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                busy = false
                if (task.isSuccessful) {
                    auth.currentUser?.let { loadProfile(it) }
                    page = "Home"
                } else {
                    message = task.exception?.localizedMessage
                        ?: "Login failed."
                }
            }
    }

    fun resetPassword() {
        if (email.isBlank()) {
            message = "Enter your email address first."
            return
        }

        busy = true
        auth.sendPasswordResetEmail(email.trim())
            .addOnCompleteListener { task ->
                busy = false
                message = if (task.isSuccessful) {
                    "Password reset email sent. Check your inbox."
                } else {
                    task.exception?.localizedMessage ?: "Could not send reset email."
                }
            }
    }

    LaunchedEffect(user?.uid) {
        user?.let { loadProfile(it) }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = LightBg
    ) {
        Column(Modifier.fillMaxSize()) {

            if (page !in listOf("Welcome", "Login", "Signup")) {
                HarborHeader(
                    onHome = { page = "Home" },
                    onProfile = { page = "Profile" }
                )
            }

            Box(Modifier.weight(1f)) {
                when (page) {
                    "Welcome" -> WelcomeScreen(
                        onLogin = { message = ""; page = "Login" },
                        onSignup = { message = ""; page = "Signup" },
                        onGuest = { page = "Home" }
                    )

                    "Login" -> AuthScreen(
                        title = "Welcome Back",
                        subtitle = "Login to your Harbor account",
                        email = email,
                        onEmail = { email = it },
                        password = password,
                        onPassword = { password = it },
                        busy = busy,
                        message = message,
                        buttonText = "Login",
                        onSubmit = { login() },
                        onOther = { message = ""; page = "Signup" },
                        otherText = "Create New Account",
                        onReset = { resetPassword() },
                        onBack = { page = "Welcome" }
                    )

                    "Signup" -> SignupScreen(
                        name = name,
                        onName = { name = it },
                        username = username,
                        onUsername = { username = it },
                        email = email,
                        onEmail = { email = it },
                        password = password,
                        onPassword = { password = it },
                        busy = busy,
                        message = message,
                        onSubmit = { register() },
                        onLogin = { message = ""; page = "Login" },
                        onBack = { page = "Welcome" }
                    )

                    "Home" -> HomeScreen(
                        user = user,
                        onProfile = { page = "Profile" },
                        onLogout = {
                            auth.signOut()
                            message = "You have logged out."
                            page = "Welcome"
                        }
                    )

                    "Profile" -> ProfileScreen(
                        name = profileName,
                        onName = { profileName = it },
                        username = profileUsername,
                        onUsername = { profileUsername = it },
                        bio = profileBio,
                        onBio = { profileBio = it },
                        email = user?.email ?: "",
                        message = message,
                        onSave = {
                            user?.let { saveProfile(it) }
                        },
                        onLogout = {
                            auth.signOut()
                            page = "Welcome"
                        }
                    )

                    "Contact" -> InformationScreen(
                        title = "Contact Us",
                        onBack = { page = "Home" }
                    )

                    "Privacy" -> InformationScreen(
                        title = "Privacy Policy",
                        onBack = { page = "Home" }
                    )

                    "Terms" -> InformationScreen(
                        title = "Terms & Conditions",
                        onBack = { page = "Home" }
                    )
                }
            }

            if (page in listOf("Home", "Profile")) {
                HarborBottomBar(
                    selected = page,
                    onHome = { page = "Home" },
                    onProfile = { page = "Profile" }
                )
            }
        }
    }
}

@Composable
fun HarborLogo() {
    Box(
        Modifier
            .size(92.dp)
            .background(Navy, RoundedCornerShape(25.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            "H",
            color = Color.White,
            fontSize = 62.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun WelcomeScreen(
    onLogin: () -> Unit,
    onSignup: () -> Unit,
    onGuest: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Navy)
            .verticalScroll(rememberScrollState())
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        HarborLogo()
        Spacer(Modifier.height(20.dp))

        Text(
            "Harbor",
            color = Color.White,
            fontSize = 40.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            "SOCIAL NETWORK",
            color = Color(0xFFB9D5FF),
            letterSpacing = 4.sp
        )

        Spacer(Modifier.height(20.dp))
        Text(
            "Connect • Share • Discover",
            color = Color.White,
            fontSize = 17.sp
        )

        Spacer(Modifier.height(40.dp))

        Button(
            onClick = onSignup,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = Navy
            )
        ) {
            Text("Create New Account")
        }

        OutlinedButton(
            onClick = onLogin,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Login", color = Color.White)
        }

        TextButton(onClick = onGuest) {
            Text("Continue as Guest", color = Color.White)
        }
    }
}

@Composable
fun AuthScreen(
    title: String,
    subtitle: String,
    email: String,
    onEmail: (String) -> Unit,
    password: String,
    onPassword: (String) -> Unit,
    busy: Boolean,
    message: String,
    buttonText: String,
    onSubmit: () -> Unit,
    onOther: () -> Unit,
    otherText: String,
    onReset: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "← Back",
            color = Blue,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onBack() }
        )

        Spacer(Modifier.height(30.dp))
        HarborLogo()
        Spacer(Modifier.height(18.dp))

        Text(title, fontSize = 28.sp, color = Navy,
            fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted)

        Spacer(Modifier.height(28.dp))

        OutlinedTextField(
            value = email,
            onValueChange = onEmail,
            label = { Text("Email address") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = onPassword,
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        TextButton(onClick = onReset) {
            Text("Forgot Password?")
        }

        if (message.isNotBlank()) {
            Text(message, color = Color(0xFFB3261E))
            Spacer(Modifier.height(8.dp))
        }

        Button(
            onClick = onSubmit,
            enabled = !busy,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            if (busy) CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = Color.White
            ) else Text(buttonText)
        }

        Spacer(Modifier.height(16.dp))
        Text(otherText, color = Blue,
            modifier = Modifier.clickable { onOther() })
    }
}

@Composable
fun SignupScreen(
    name: String,
    onName: (String) -> Unit,
    username: String,
    onUsername: (String) -> Unit,
    email: String,
    onEmail: (String) -> Unit,
    password: String,
    onPassword: (String) -> Unit,
    busy: Boolean,
    message: String,
    onSubmit: () -> Unit,
    onLogin: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "← Back",
            color = Blue,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onBack() }
        )

        Spacer(Modifier.height(20.dp))
        HarborLogo()
        Text("Create Account", fontSize = 27.sp,
            fontWeight = FontWeight.Bold, color = Navy)

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = name,
            onValueChange = onName,
            label = { Text("Full Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        OutlinedTextField(
            value = username,
            onValueChange = onUsername,
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        OutlinedTextField(
            value = email,
            onValueChange = onEmail,
            label = { Text("Email Address") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        OutlinedTextField(
            value = password,
            onValueChange = onPassword,
            label = { Text("Password (minimum 6 characters)") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        if (message.isNotBlank()) {
            Text(message, color = Color.Red)
        }

        Spacer(Modifier.height(15.dp))
        Button(
            onClick = onSubmit,
            enabled = !busy,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            if (busy) CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = Color.White
            ) else Text("Create Account")
        }

        TextButton(onClick = onLogin) {
            Text("Already have an account? Login")
        }
    }
}

@Composable
fun HarborHeader(
    onHome: () -> Unit,
    onProfile: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(Navy)
            .padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(40.dp)
                .background(Blue, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("H", color = Color.White, fontSize = 27.sp,
                fontWeight = FontWeight.Bold)
        }

        Text(
            "Harbor",
            color = Color.White,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .weight(1f)
                .clickable { onHome() }
                .padding(start = 12.dp)
        )

        Text(
            "Profile",
            color = Color.White,
            modifier = Modifier.clickable { onProfile() }
        )
    }
}

@Composable
fun HomeScreen(
    user: FirebaseUser?,
    onProfile: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Text(
            "Welcome to Harbor",
            color = Navy,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))
        Text(
            if (user != null) "Signed in as ${user.email}"
            else "Guest mode",
            color = Muted
        )

        Spacer(Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("Connect • Share • Discover",
                    color = Navy, fontSize = 19.sp,
                    fontWeight = FontWeight.Bold)
                Text(
                    "Your Harbor social experience starts here.",
                    color = Muted
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        HomeItem("My Profile", "View and update your profile") {
            onProfile()
        }

        HomeItem("Contact Us", "Get in touch with Harbor") {
            onProfile()
        }

        HomeItem("Privacy Policy", "Learn how your data is handled") {
            onProfile()
        }

        HomeItem("Terms & Conditions", "Read the app usage rules") {
            onProfile()
        }

        if (user != null) {
            Spacer(Modifier.height(20.dp))
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Logout", color = Color.Red)
            }
        }
    }
}

@Composable
fun HomeItem(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = Navy,
                fontWeight = FontWeight.Bold)
            Text(subtitle, color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
fun ProfileScreen(
    name: String,
    onName: (String) -> Unit,
    username: String,
    onUsername: (String) -> Unit,
    bio: String,
    onBio: (String) -> Unit,
    email: String,
    message: String,
    onSave: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text("My Profile", fontSize = 27.sp,
            color = Navy, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = name,
            onValueChange = onName,
            label = { Text("Full Name") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = username,
            onValueChange = onUsername,
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = bio,
            onValueChange = onBio,
            label = { Text("Bio") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(10.dp))
        Text("Email: $email", color = Muted)

        if (message.isNotBlank()) {
            Text(message, color = Blue)
        }

        Spacer(Modifier.height(15.dp))
        Button(
            onClick = onSave,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Profile")
        }

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Logout")
        }
    }
}

@Composable
fun HarborBottomBar(
    selected: String,
    onHome: () -> Unit,
    onProfile: () -> Unit
) {
    NavigationBar(containerColor = Color.White) {
        NavigationBarItem(
            selected = selected == "Home",
            onClick = onHome,
            icon = { Text("⌂", fontSize = 22.sp) },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = selected == "Profile",
            onClick = onProfile,
            icon = { Text("●", fontSize = 22.sp) },
            label = { Text("Profile") }
        )
    }
}

@Composable
fun InformationScreen(
    title: String,
    onBack: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            "← Back",
            color = Blue,
            modifier = Modifier.clickable { onBack() }
        )

        Spacer(Modifier.height(20.dp))
        Text(title, color = Navy, fontSize = 27.sp,
            fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(18.dp))

        when (title) {
            "Contact Us" -> {
                InfoHeading("Harbor Social Network")
                InfoText("Founder: Amit Chaudhary")
                InfoText("Email: crackzoneexam@gmail.com")
                InfoText(
                    "For support, feedback or questions about Harbor, contact us through the official email address above."
                )
            }

            "Privacy Policy" -> {
                InfoHeading("1. Introduction")
                InfoText(
                    "Harbor is a social networking application. This policy explains how information may be collected, used and protected when you use the application."
                )
                InfoHeading("2. Information We Collect")
                InfoText(
                    "Account information such as name, username and email address may be stored to provide account and profile services. Information you choose to add to your profile may also be stored."
                )
                InfoHeading("3. How Information Is Used")
                InfoText(
                    "Information is used to create and manage accounts, provide app features, maintain security and respond to support requests."
                )
                InfoHeading("4. Storage and Security")
                InfoText(
                    "Harbor uses Firebase services for authentication and database storage. Reasonable measures are intended to protect account information. No online service can guarantee absolute security."
                )
                InfoHeading("5. Sharing")
                InfoText(
                    "Harbor does not intend to sell personal information. Information may be processed by service providers required to operate the application or disclosed when legally required."
                )
                InfoHeading("6. Data Deletion")
                InfoText(
                    "To request account or personal data deletion, contact crackzoneexam@gmail.com. Requests will be reviewed and handled subject to applicable legal requirements."
                )
                InfoHeading("7. Children's Privacy")
                InfoText(
                    "Harbor is not intended for children under the minimum age permitted to use the service in their region without required consent."
                )
                InfoHeading("8. Policy Updates")
                InfoText(
                    "This policy may be updated as Harbor develops. Updated terms will be made available in the application."
                )
                InfoHeading("Contact")
                InfoText("crackzoneexam@gmail.com")
            }

            "Terms & Conditions" -> {
                InfoHeading("1. Acceptance")
                InfoText(
                    "By accessing or using Harbor, you agree to these Terms & Conditions. If you do not agree, do not use the application."
                )
                InfoHeading("2. Account")
                InfoText(
                    "You are responsible for providing accurate account information and keeping your login credentials secure."
                )
                InfoHeading("3. User Conduct")
                InfoText(
                    "You must not post unlawful, abusive, threatening, misleading or infringing content, harass others, impersonate people or misuse the platform."
                )
                InfoHeading("4. User Content")
                InfoText(
                    "You remain responsible for content you submit. You must have the necessary rights and permissions to share it."
                )
                InfoHeading("5. Security")
                InfoText(
                    "Do not attempt to access another person's account, disrupt the service or bypass security controls."
                )
                InfoHeading("6. Account Suspension")
                InfoText(
                    "Accounts may be restricted or suspended where there is a serious violation of these terms or a security or legal concern."
                )
                InfoHeading("7. Service Changes")
                InfoText(
                    "Features may change, be limited or become unavailable as the application is developed."
                )
                InfoHeading("8. Disclaimer")
                InfoText(
                    "The application is provided on an as-available basis. To the extent permitted by law, no guarantee is made that the service will always be uninterrupted or error-free."
                )
                InfoHeading("9. Contact")
                InfoText("crackzoneexam@gmail.com")
            }
        }

        Spacer(Modifier.height(25.dp))
        Text(
            "Harbor • Connect • Share • Discover",
            color = Muted
        )
    }
}

@Composable
fun InfoHeading(text: String) {
    Text(
        text,
        color = Navy,
        fontSize = 17.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 16.dp, bottom = 5.dp)
    )
}

@Composable
fun InfoText(text: String) {
    Text(
        text,
        color = Ink,
        fontSize = 14.sp,
        lineHeight = 22.sp,
        modifier = Modifier.padding(vertical = 4.dp)
    )
}
