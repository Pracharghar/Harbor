
package com.harbor.social

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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

private val Navy = Color(0xFF09265D)
private val Blue = Color(0xFF1769E8)
private val LightBg = Color(0xFFF3F6FC)
private val Ink = Color(0xFF17233D)
private val Muted = Color(0xFF77839A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Navy.toArgb()
        window.navigationBarColor = Color(0xFF071A40).toArgb()
        window.decorView.systemUiVisibility = 0

        setContent {
            MaterialTheme {
                HarborApp()
            }
        }
    }
}

@Composable
fun HarborApp() {
    var page by remember { mutableStateOf("Welcome") }
    var selectedTab by remember { mutableStateOf("Home") }

    var darkMode by remember { mutableStateOf(false) }
    var notifications by remember { mutableStateOf(true) }
    var privateAccount by remember { mutableStateOf(false) }
    var onlineStatus by remember { mutableStateOf(true) }
    var messageRequests by remember { mutableStateOf(true) }
    var biometric by remember { mutableStateOf(false) }
    var dataSaver by remember { mutableStateOf(false) }

    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val background = if (darkMode) Color(0xFF101827) else LightBg
    val cardColor = if (darkMode) Color(0xFF1C293C) else Color.White
    val textColor = if (darkMode) Color.White else Ink

    fun navigate(destination: String) {
        page = destination
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = background
    ) {
        when (page) {
            "Welcome" -> WelcomeScreen(
                onSkip = { navigate("Home") },
                onLogin = { navigate("Login") },
                onSignup = { navigate("Signup") }
            )

            "Login" -> AuthScreen(
                title = "Welcome Back!",
                subtitle = "Login to your Harbor account",
                username = email,
                onUsername = { email = it },
                password = password,
                onPassword = { password = it },
                buttonText = "Login",
                onSubmit = { navigate("Home") },
                onOther = { navigate("Signup") },
                otherText = "Create New Account",
                onBack = { navigate("Welcome") }
            )

            "Signup" -> AuthScreen(
                title = "Join Harbor",
                subtitle = "Create your new account",
                username = username,
                onUsername = { username = it },
                password = password,
                onPassword = { password = it },
                buttonText = "Create Account",
                onSubmit = { navigate("Home") },
                onOther = { navigate("Login") },
                otherText = "Already have an account? Login",
                onBack = { navigate("Welcome") }
            )

            else -> {
                Column(Modifier.fillMaxSize()) {
                    if (page != "Settings" &&
                        page != "About" &&
                        page != "Privacy" &&
                        page != "Terms"
                    ) {
                        HarborHeader(
                            onSearch = { navigate("Search") },
                            onMessages = { navigate("Messages") }
                        )
                    }

                    Box(Modifier.weight(1f)) {
                        when (page) {
                            "Home" -> HomeScreen(
                                cardColor, textColor,
                                onProfile = { navigate("Profile") }
                            )

                            "Search" -> SearchScreen(cardColor, textColor)

                            "Messages" -> MessagesScreen(cardColor, textColor)

                            "Profile" -> ProfileScreen(
                                cardColor, textColor,
                                onSettings = { navigate("Settings") },
                                onAbout = { navigate("About") },
                                onSaved = { navigate("Saved") }
                            )

                            "Settings" -> SettingsScreen(
                                cardColor, textColor,
                                darkMode, { darkMode = it },
                                notifications, { notifications = it },
                                privateAccount, { privateAccount = it },
                                onlineStatus, { onlineStatus = it },
                                messageRequests, { messageRequests = it },
                                biometric, { biometric = it },
                                dataSaver, { dataSaver = it },
                                onBack = { navigate("Profile") },
                                onAbout = { navigate("About") },
                                onPrivacy = { navigate("Privacy") },
                                onTerms = { navigate("Terms") }
                            )

                            "About" -> InformationScreen(
                                "About Harbor",
                                cardColor, textColor,
                                onBack = { navigate("Settings") }
                            )

                            "Privacy" -> InformationScreen(
                                "Privacy Policy",
                                cardColor, textColor,
                                onBack = { navigate("Settings") }
                            )

                            "Terms" -> InformationScreen(
                                "Terms & Conditions",
                                cardColor, textColor,
                                onBack = { navigate("Settings") }
                            )

                            "Saved" -> SimpleScreen(
                                "Saved Posts",
                                "Your saved posts will appear here.",
                                cardColor, textColor
                            )

                            else -> HomeScreen(
                                cardColor, textColor,
                                onProfile = { navigate("Profile") }
                            )
                        }
                    }

                    if (page !in listOf(
                            "Settings", "About", "Privacy", "Terms"
                        )
                    ) {
                        HarborBottomBar(
                            selectedTab = selectedTab,
                            onSelect = {
                                selectedTab = it
                                navigate(it)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HarborLogo(size: Int = 48) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .background(
                Blue,
                RoundedCornerShape((size / 3).dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            "H",
            color = Color.White,
            fontSize = (size * 0.62).sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun WelcomeScreen(
    onSkip: () -> Unit,
    onLogin: () -> Unit,
    onSignup: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
    ) {
        Text(
            "Skip",
            modifier = Modifier
                .align(Alignment.TopStart)
                .clickable { onSkip() }
                .padding(22.dp),
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HarborLogo(112)

            Spacer(Modifier.height(20.dp))

            Text(
                "Harbor",
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )

            Text(
                "SOCIAL NETWORK",
                color = Color(0xFFB9D5FF),
                fontSize = 13.sp,
                letterSpacing = 4.sp
            )

            Spacer(Modifier.height(22.dp))

            Text(
                "Connect • Share • Discover",
                color = Color.White,
                fontSize = 17.sp
            )

            Spacer(Modifier.height(12.dp))

            Text(
                "Discover people, share your moments\nand build meaningful connections.",
                color = Color(0xFFD1DDF2),
                fontSize = 14.sp,
                lineHeight = 22.sp
            )

            Spacer(Modifier.height(55.dp))

            Button(
                onClick = onSignup,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Navy
                )
            ) {
                Text("Create New Account", fontSize = 16.sp)
            }

            Spacer(Modifier.height(14.dp))

            OutlinedButton(
                onClick = onLogin,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(30.dp),
                border = BorderStroke(1.dp, Color.White)
            ) {
                Text("Login", color = Color.White, fontSize = 16.sp)
            }

            Spacer(Modifier.height(18.dp))

            Text(
                "By continuing, you agree to our Terms & Privacy Policy.",
                color = Color(0xFFB9C9E0),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun AuthScreen(
    title: String,
    subtitle: String,
    username: String,
    onUsername: (String) -> Unit,
    password: String,
    onPassword: (String) -> Unit,
    buttonText: String,
    onSubmit: () -> Unit,
    onOther: () -> Unit,
    otherText: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBg)
            .verticalScroll(rememberScrollState())
            .padding(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "← Back",
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onBack() },
            color = Blue
        )

        Spacer(Modifier.height(55.dp))
        HarborLogo(80)
        Spacer(Modifier.height(20.dp))

        Text(
            title,
            fontSize = 29.sp,
            fontWeight = FontWeight.Bold,
            color = Navy
        )

        Text(subtitle, color = Muted)

        Spacer(Modifier.height(35.dp))

        OutlinedTextField(
            value = username,
            onValueChange = onUsername,
            label = { Text("Email address") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true
        )

        Spacer(Modifier.height(14.dp))

        OutlinedTextField(
            value = password,
            onValueChange = onPassword,
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onSubmit,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(buttonText)
        }

        Spacer(Modifier.height(20.dp))

        Text(
            otherText,
            color = Blue,
            modifier = Modifier.clickable { onOther() }
        )
    }
}

@Composable
fun HarborHeader(
    onSearch: () -> Unit,
    onMessages: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Navy)
            .padding(horizontal = 17.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HarborLogo(39)

        Spacer(Modifier.width(10.dp))

        Text(
            "Harbor",
            color = Color.White,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )

        Text(
            "♡",
            color = Color.White,
            fontSize = 28.sp,
            modifier = Modifier.clickable { onMessages() }
        )

        Spacer(Modifier.width(20.dp))

        Text(
            "⌕",
            color = Color.White,
            fontSize = 28.sp,
            modifier = Modifier.clickable { onSearch() }
        )
    }
}

@Composable
fun HomeScreen(
    cardColor: Color,
    textColor: Color,
    onProfile: () -> Unit
) {
    val stories = listOf(
        "Your Story", "Rahul", "Priya",
        "Aman", "Neha", "Rohit"
    )

    val posts = listOf(
        "harbor_official" to
                "Welcome to Harbor! Connect, share and discover new people.",
        "rahul_verma" to
                "Beautiful moments make beautiful memories. ✨",
        "priya_sharma" to
                "Keep learning, keep growing! 🌸"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardColor)
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                stories.forEachIndexed { index, name ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(59.dp)
                                .background(
                                    if (index == 0) Blue
                                    else Color(0xFFE5EAF5),
                                    CircleShape
                                )
                                .border(
                                    2.dp,
                                    if (index == 0) Blue
                                    else Color(0xFFE34D91),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                if (index == 0) "+" else name.take(1),
                                color = if (index == 0) Color.White else Navy,
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(Modifier.height(5.dp))
                        Text(name, fontSize = 12.sp, color = textColor)
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .clickable { onProfile() },
                colors = CardDefaults.cardColors(
                    containerColor = cardColor
                ),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier.padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Avatar("A", 42)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "What's on your mind?",
                        color = Muted,
                        modifier = Modifier.weight(1f)
                    )
                    Text("＋", color = Blue, fontSize = 25.sp)
                }

                HorizontalDivider(color = LightBg)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(13.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text("▣ Photo", color = Blue)
                    Text("▶ Video", color = Color(0xFFE34D55))
                    Text("◉ Poll", color = Color(0xFF8C55DC))
                }
            }
        }

        items(posts) { post ->
            PostCard(post.first, post.second, cardColor, textColor)
        }
    }
}

@Composable
fun PostCard(
    name: String,
    content: String,
    cardColor: Color,
    textColor: Color
) {
    var liked by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 7.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(name.take(1).uppercase(), 42)

                Spacer(Modifier.width(10.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        name,
                        color = textColor,
                        fontWeight = FontWeight.Bold
                    )
                    Text("India • Recently", color = Muted, fontSize = 11.sp)
                }

                Text("•••", color = Muted)
            }

            Spacer(Modifier.height(15.dp))

            Text(
                content,
                color = textColor,
                fontSize = 15.sp,
                lineHeight = 23.sp
            )

            Spacer(Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
                    .background(
                        Color(0xFFE4EBF8),
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("Harbor Social Post", color = Muted)
            }

            Spacer(Modifier.height(13.dp))

            HorizontalDivider(color = LightBg)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    if (liked) "♥ Liked" else "♡ Like",
                    color = if (liked) Color.Red else textColor,
                    modifier = Modifier.clickable { liked = !liked }
                )
                Text("◯ Comment", color = textColor)
                Text("➤ Share", color = textColor)
            }
        }
    }
}

@Composable
fun Avatar(letter: String, size: Int) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .background(Color(0xFFE1E9F8), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            letter,
            color = Navy,
            fontSize = (size / 2.4).sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun HarborBottomBar(
    selectedTab: String,
    onSelect: (String) -> Unit
) {
    val tabs = listOf(
        "Home" to "⌂",
        "Search" to "⌕",
        "Create" to "+",
        "Messages" to "✉",
        "Profile" to "◉"
    )

    NavigationBar(
        containerColor = Color.White,
        contentColor = Navy
    ) {
        tabs.forEach { (name, symbol) ->
            NavigationBarItem(
                selected = selectedTab == name,
                onClick = {
                    if (name != "Create") onSelect(name)
                    else onSelect("Profile")
                },
                icon = {
                    Text(symbol, fontSize = 23.sp)
                },
                label = {
                    Text(name, fontSize = 10.sp)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Blue,
                    selectedTextColor = Blue,
                    indicatorColor = Color(0xFFE5EDFF),
                    unselectedIconColor = Muted,
                    unselectedTextColor = Muted
                )
            )
        }
    }
}

@Composable
fun SearchScreen(cardColor: Color, textColor: Color) {
    var query by remember { mutableStateOf("") }

    Column(Modifier.padding(18.dp)) {
        Text("Explore Harbor", fontSize = 25.sp,
            fontWeight = FontWeight.Bold, color = textColor)

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search people and posts") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(25.dp),
            singleLine = true
        )

        Spacer(Modifier.height(22.dp))
        Text("Discover", color = textColor, fontSize = 19.sp,
            fontWeight = FontWeight.Bold)

        listOf("People", "Popular Posts", "Communities", "Trending")
            .forEach {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    colors = CardDefaults.cardColors(containerColor = cardColor)
                ) {
                    Text(
                        "⌕   $it",
                        modifier = Modifier.padding(18.dp),
                        color = textColor
                    )
                }
            }
    }
}

@Composable
fun MessagesScreen(cardColor: Color, textColor: Color) {
    Column(Modifier.padding(18.dp)) {
        Text("Messages", fontSize = 26.sp,
            fontWeight = FontWeight.Bold, color = textColor)

        Spacer(Modifier.height(18.dp))

        listOf("Rahul", "Priya", "Aman", "Neha").forEach {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .background(cardColor, RoundedCornerShape(14.dp))
                    .padding(13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Avatar(it.take(1), 45)
                Spacer(Modifier.width(13.dp))
                Column {
                    Text(it, color = textColor, fontWeight = FontWeight.Bold)
                    Text("Start a conversation", color = Muted, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    cardColor: Color,
    textColor: Color,
    onSettings: () -> Unit,
    onAbout: () -> Unit,
    onSaved: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Navy)
                .padding(25.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()) {
                Avatar("A", 85)
                Spacer(Modifier.height(12.dp))
                Text("Amit Chaudhary", color = Color.White,
                    fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("@amitchaudhary", color = Color(0xFFBDD3F5))
            }
        }

        Spacer(Modifier.height(15.dp))

        val options = listOf(
            "My Profile",
            "Saved Posts",
            "My Groups",
            "My Pages",
            "Settings",
            "About Harbor",
            "Privacy Policy",
            "Terms & Conditions",
            "Contact Us",
            "Logout"
        )

        options.forEach { option ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 13.dp, vertical = 4.dp)
                    .clickable {
                        when (option) {
                            "Settings" -> onSettings()
                            "About Harbor" -> onAbout()
                            "Saved Posts" -> onSaved()
                        }
                    },
                colors = CardDefaults.cardColors(containerColor = cardColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "  ${when (option) {
                        "Settings" -> "⚙"
                        "Saved Posts" -> "▣"
                        "Logout" -> "⇥"
                        else -> "●"
                    }}     $option",
                    modifier = Modifier.padding(15.dp),
                    color = if (option == "Logout") Color.Red else textColor,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun SettingsScreen(
    cardColor: Color,
    textColor: Color,
    darkMode: Boolean,
    onDarkMode: (Boolean) -> Unit,
    notifications: Boolean,
    onNotifications: (Boolean) -> Unit,
    privateAccount: Boolean,
    onPrivateAccount: (Boolean) -> Unit,
    onlineStatus: Boolean,
    onOnlineStatus: (Boolean) -> Unit,
    messageRequests: Boolean,
    onMessageRequests: (Boolean) -> Unit,
    biometric: Boolean,
    onBiometric: (Boolean) -> Unit,
    dataSaver: Boolean,
    onDataSaver: (Boolean) -> Unit,
    onBack: () -> Unit,
    onAbout: () -> Unit,
    onPrivacy: () -> Unit,
    onTerms: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            "← Back",
            color = Blue,
            modifier = Modifier.clickable { onBack() }
        )

        Spacer(Modifier.height(16.dp))

        Text(
            "Settings",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )

        Text("Manage your Harbor experience", color = Muted)

        Spacer(Modifier.height(20.dp))

        SettingHeading("ACCOUNT")

        SettingItem("Edit Profile", "Manage your personal information", cardColor, textColor)
        SettingItem("Change Password", "Update your account password", cardColor, textColor)

        SettingHeading("PREFERENCES")

        SettingSwitch("Dark Mode", "Use a darker interface",
            darkMode, onDarkMode, cardColor, textColor)

        SettingSwitch("Notifications", "Receive app notifications",
            notifications, onNotifications, cardColor, textColor)

        SettingSwitch("Private Account", "Control who can see your profile",
            privateAccount, onPrivateAccount, cardColor, textColor)

        SettingSwitch("Online Status", "Show when you are active",
            onlineStatus, onOnlineStatus, cardColor, textColor)

        SettingHeading("PRIVACY & SECURITY")

        SettingSwitch("Message Requests", "Allow message requests",
            messageRequests, onMessageRequests, cardColor, textColor)

        SettingSwitch("Biometric Lock", "Fingerprint or device authentication",
            biometric, onBiometric, cardColor, textColor)

        SettingSwitch("Data Saver", "Reduce data usage",
            dataSaver, onDataSaver, cardColor, textColor)

        SettingHeading("APP SETTINGS")

        SettingItem("Language", "English", cardColor, textColor)
        SettingItem("App Theme", "System appearance", cardColor, textColor)
        SettingItem("Storage & Cache", "Manage app storage", cardColor, textColor)
        SettingItem("Blocked Accounts", "Manage blocked users", cardColor, textColor)

        SettingHeading("INFORMATION")

        SettingItem("About Harbor", "App information and founder", cardColor, textColor,
            onClick = onAbout)

        SettingItem("Privacy Policy", "Your privacy and data",
            cardColor, textColor, onClick = onPrivacy)

        SettingItem("Terms & Conditions", "App usage conditions",
            cardColor, textColor, onClick = onTerms)

        SettingItem("Check for Updates", "Current version: 2.0.0",
            cardColor, textColor)

        Spacer(Modifier.height(22.dp))

        Text(
            "Harbor v2.0.0\n© 2026 Harbor. All Rights Reserved.",
            color = Muted,
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
fun SettingHeading(title: String) {
    Text(
        title,
        color = Blue,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.2.sp,
        modifier = Modifier.padding(top = 20.dp, bottom = 9.dp)
    )
}

@Composable
fun SettingSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    cardColor: Color,
    textColor: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, color = textColor, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Muted, fontSize = 11.sp)
            }

            Switch(checked = checked, onCheckedChange = onChange)
        }
    }
}

@Composable
fun SettingItem(
    title: String,
    subtitle: String,
    cardColor: Color,
    textColor: Color,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = cardColor),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, color = textColor, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Muted, fontSize = 11.sp)
            }
            Text("›", color = Muted, fontSize = 24.sp)
        }
    }
}

@Composable
fun InformationScreen(
    title: String,
    cardColor: Color,
    textColor: Color,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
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
        HarborLogo(65)
        Spacer(Modifier.height(15.dp))

        Text(title, color = textColor, fontSize = 27.sp,
            fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(18.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = cardColor),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(Modifier.padding(18.dp)) {
                if (title == "About Harbor") {
                    Text(
                        "Welcome to Harbor – Social Network",
                        color = textColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    )

                    Spacer(Modifier.height(13.dp))

                    InfoParagraph(
                        "Harbor is a modern social networking platform designed to bring people together through communication, creativity, and meaningful connections.",
                        textColor
                    )

                    InfoParagraph("Our Vision", textColor, true)
                    InfoParagraph(
                        "To build a simple, secure and user-friendly social networking experience.",
                        textColor
                    )

                    InfoParagraph("What You Can Do on Harbor", textColor, true)

                    listOf(
                        "Create and manage your personal profile.",
                        "Share photos, videos and text posts.",
                        "Connect and communicate with other users.",
                        "Discover content and communities.",
                        "Like, comment on and share posts.",
                        "Receive notifications and updates.",
                        "Manage your privacy and account settings."
                    ).forEach {
                        InfoParagraph("• $it", textColor)
                    }

                    InfoParagraph("Founder", textColor, true)
                    InfoParagraph("Amit Chaudhary\nFounder & Creator of Harbor Social Network.", textColor)

                    InfoParagraph("Application Information", textColor, true)
                    InfoParagraph(
                        "Application Name: Harbor\nPlatform: Android\nVersion: 2.0.0\nCategory: Social Media\nCopyright: © 2026 Harbor. All Rights Reserved.",
                        textColor
                    )

                    InfoParagraph("Connect • Share • Discover", textColor, true)
                    InfoParagraph("Thank you for being part of Harbor!", textColor)
                } else {
                    InfoParagraph(
                        "$title\n\nHarbor respects its users and aims to provide a safe and responsible social networking experience.\n\nPlease review this document and the official policy before using the platform.",
                        textColor
                    )
                }
            }
        }
    }
}

@Composable
fun InfoParagraph(
    text: String,
    color: Color,
    heading: Boolean = false
) {
    Text(
        text,
        color = color,
        fontSize = if (heading) 17.sp else 14.sp,
        fontWeight = if (heading) FontWeight.Bold else FontWeight.Normal,
        lineHeight = 23.sp,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
fun SimpleScreen(
    title: String,
    subtitle: String,
    cardColor: Color,
    textColor: Color
) {
    Column(Modifier.padding(20.dp)) {
        Text(title, color = textColor, fontSize = 25.sp,
            fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(20.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = cardColor)
        ) {
            Text(
                subtitle,
                color = textColor,
                modifier = Modifier.padding(20.dp)
            )
        }
    }
}
