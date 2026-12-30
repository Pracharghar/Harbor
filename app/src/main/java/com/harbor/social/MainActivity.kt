package com.harbor.social

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val HarborNavy = Color(0xFF09265D)
private val HarborBlue = Color(0xFF1769E8)
private val HarborBg = Color(0xFFF4F7FC)
private val HarborInk = Color(0xFF17233D)
private val HarborMuted = Color(0xFF77839A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(9, 38, 93)
        window.navigationBarColor = android.graphics.Color.rgb(9, 38, 93)
        setContent { HarborApp() }
    }
}

private data class HarborPost(
    val id: String,
    val uid: String,
    val author: String,
    val username: String,
    val body: String,
    val createdAt: Long,
    val likes: List<String>
)

@Composable
private fun HarborApp() {
    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }
    var currentUser by remember { mutableStateOf(auth.currentUser) }
    var page by remember { mutableStateOf("Feed") }
    var notice by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var posts by remember { mutableStateOf(listOf<HarborPost>()) }
    var users by remember { mutableStateOf(listOf<Map<String, Any>>()) }
    var selectedChat by remember { mutableStateOf<Map<String, Any>?>(null) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { currentUser = it.currentUser }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    DisposableEffect(currentUser?.uid) {
        val uid = currentUser?.uid
        if (uid == null) return@DisposableEffect onDispose { }
        var profileListener: ListenerRegistration? = null
        var postListener: ListenerRegistration? = null
        profileListener = db.collection("users").document(uid).addSnapshotListener { snap, _ ->
            if (snap != null && snap.exists()) {
                displayName = snap.getString("displayName").orEmpty()
                username = snap.getString("username").orEmpty()
                bio = snap.getString("bio").orEmpty()
            } else {
                displayName = currentUser?.displayName.orEmpty()
            }
        }
        postListener = db.collection("posts").addSnapshotListener { snap, _ ->
            posts = snap?.documents.orEmpty().mapNotNull { d ->
                val owner = d.getString("uid") ?: return@mapNotNull null
                HarborPost(d.id, owner, d.getString("author").orEmpty(),
                    d.getString("username").orEmpty(), d.getString("body").orEmpty(),
                    d.getLong("createdAt") ?: 0L,
                    (d.get("likes") as? List<*>)?.filterIsInstance<String>().orEmpty())
            }.sortedByDescending { it.createdAt }
        }
        onDispose { profileListener?.remove(); postListener?.remove() }
    }

    MaterialTheme(colorScheme = lightColorScheme(
        primary = HarborBlue, background = HarborBg, surface = Color.White
    )) {
        if (currentUser == null) {
            AuthScreen(
                onLogin = { email, pass ->
                    auth.signInWithEmailAndPassword(email.trim(), pass)
                        .addOnSuccessListener { notice = "" }
                        .addOnFailureListener { notice = it.localizedMessage ?: "Login failed" }
                },
                onRegister = { name, handle, email, pass ->
                    auth.createUserWithEmailAndPassword(email.trim(), pass)
                        .addOnSuccessListener { result ->
                            val uid = result.user?.uid ?: return@addOnSuccessListener
                            db.collection("users").document(uid).set(
                                mapOf("uid" to uid, "displayName" to name.trim(),
                                    "username" to handle.trim().removePrefix("@"),
                                    "email" to email.trim(), "bio" to "", "createdAt" to FieldValue.serverTimestamp())
                            ).addOnFailureListener { notice = it.localizedMessage ?: "Profile setup failed" }
                        }.addOnFailureListener { notice = it.localizedMessage ?: "Registration failed" }
                },
                onReset = { email ->
                    auth.sendPasswordResetEmail(email.trim())
                        .addOnSuccessListener { notice = "Password reset email sent." }
                        .addOnFailureListener { notice = it.localizedMessage ?: "Could not send reset email" }
                },
                notice = notice
            )
        } else {
            Scaffold(
                containerColor = HarborBg,
                topBar = { HarborTopBar(title = "Harbor", onLogout = { auth.signOut(); page = "Feed" }) },
                bottomBar = {
                    NavigationBar(containerColor = Color.White) {
                        listOf("Feed", "Explore", "Inbox", "Profile").forEach { destination ->
                            NavigationBarItem(
                                selected = page == destination,
                                onClick = { page = destination },
                                icon = { Text(when(destination) { "Feed" -> "⌂"; "Explore" -> "⌕"; "Inbox" -> "✉"; else -> "◉" }, fontSize = 20.sp) },
                                label = { Text(destination) }
                            )
                        }
                    }
                }
            ) { padding ->
                Column(Modifier.fillMaxSize().padding(padding)) {
                    if (notice.isNotBlank()) {
                        Text(notice, color = HarborBlue, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
                    }
                    when (page) {
                        "Feed" -> FeedScreen(posts, currentUser!!.uid, displayName, username,
                            onPost = { body ->
                                db.collection("posts").add(mapOf(
                                    "uid" to currentUser!!.uid, "author" to displayName.ifBlank { currentUser!!.email.orEmpty() },
                                    "username" to username, "body" to body.trim(),
                                    "createdAt" to System.currentTimeMillis(), "likes" to emptyList<String>()
                                )).addOnSuccessListener { notice = "Post published." }
                                    .addOnFailureListener { notice = it.localizedMessage ?: "Post failed" }
                            },
                            onLike = { post ->
                                val ref = db.collection("posts").document(post.id)
                                val op = if (currentUser!!.uid in post.likes) FieldValue.arrayRemove(currentUser!!.uid)
                                         else FieldValue.arrayUnion(currentUser!!.uid)
                                ref.update("likes", op)
                            },
                            onComments = { post -> page = "Comments:${post.id}" }
                        )
                        "Explore" -> ExploreScreen(db, currentUser!!.uid, onChat = { user ->
                            selectedChat = user; page = "Chat"
                        })
                        "Inbox" -> InboxScreen(db, currentUser!!.uid, onOpen = { chat ->
                            selectedChat = chat; page = "Chat"
                        })
                        "Chat" -> selectedChat?.let { ChatScreen(db, currentUser!!.uid, it, onBack = { page = "Inbox" }) }
                        "Profile" -> ProfileScreen(displayName, username, bio,
                            onSave = { name, handle, about ->
                                db.collection("users").document(currentUser!!.uid).set(
                                    mapOf("uid" to currentUser!!.uid, "displayName" to name.trim(),
                                        "username" to handle.trim().removePrefix("@"), "bio" to about.trim(),
                                        "email" to currentUser!!.email.orEmpty()), com.google.firebase.firestore.SetOptions.merge()
                                ).addOnSuccessListener { notice = "Profile saved." }
                                    .addOnFailureListener { notice = it.localizedMessage ?: "Save failed" }
                            },
                            onDeleteAccount = {
                                currentUser!!.delete().addOnSuccessListener { auth.signOut() }
                                    .addOnFailureListener { notice = "Please sign in again before deleting your account." }
                            }
                        )
                        else -> {
                            if (page.startsWith("Comments:")) {
                                val postId = page.substringAfter(":")
                                CommentsScreen(db, postId, currentUser!!.uid, displayName, onBack = { page = "Feed" })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HarborTopBar(title: String, onLogout: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(HarborNavy).padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(38.dp).background(HarborBlue, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            Text("H", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 23.sp)
        }
        Text(title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f).padding(start = 10.dp))
        TextButton(onClick = onLogout) { Text("Log out", color = Color.White) }
    }
}

@Composable
private fun AuthScreen(
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String, String) -> Unit,
    onReset: (String) -> Unit,
    notice: String
) {
    var mode by remember { mutableStateOf("Login") }
    var name by remember { mutableStateOf("") }
    var handle by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(HarborBg).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {
        Box(Modifier.size(66.dp).background(HarborNavy, RoundedCornerShape(20.dp)), contentAlignment = Alignment.Center) {
            Text("H", color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Bold)
        }
        Text("Harbor", color = HarborNavy, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text("Connect • Share • Discover", color = HarborMuted)
        Spacer(Modifier.height(22.dp))
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(if (mode == "Login") "Welcome back" else if (mode == "Register") "Create your account" else "Reset password",
                    fontSize = 22.sp, fontWeight = FontWeight.Bold, color = HarborInk)
                if (mode == "Register") {
                    HarborField(name, { name = it }, "Full name")
                    HarborField(handle, { handle = it }, "Username")
                }
                HarborField(email, { email = it }, "Email", keyboard = KeyboardType.Email)
                if (mode != "Reset") HarborField(password, { password = it }, "Password", password = true)
                Button(onClick = {
                    when(mode) {
                        "Login" -> onLogin(email, password)
                        "Register" -> onRegister(name, handle, email, password)
                        else -> onReset(email)
                    }
                }, Modifier.fillMaxWidth(), enabled = email.isNotBlank() && (mode == "Reset" || password.length >= 6)) {
                    Text(if (mode == "Login") "Login" else if (mode == "Register") "Create account" else "Send reset email")
                }
                if (notice.isNotBlank()) Text(notice, color = HarborBlue, fontSize = 13.sp)
                TextButton(onClick = { mode = if (mode == "Login") "Register" else "Login" }, Modifier.align(Alignment.CenterHorizontally)) {
                    Text(if (mode == "Login") "New to Harbor? Create account" else "Already have an account? Login")
                }
                if (mode == "Login") TextButton(onClick = { mode = "Reset" }, Modifier.align(Alignment.CenterHorizontally)) {
                    Text("Forgot password?")
                }
            }
        }
    }
}

@Composable
private fun HarborField(value: String, onValue: (String) -> Unit, label: String,
                        keyboard: KeyboardType = KeyboardType.Text, password: Boolean = false) {
    OutlinedTextField(value, onValue, label = { Text(label) }, modifier = Modifier.fillMaxWidth(),
        singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        visualTransformation = if (password) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None)
}

@Composable
private fun FeedScreen(posts: List<HarborPost>, uid: String, name: String, username: String,
                       onPost: (String) -> Unit, onLike: (HarborPost) -> Unit, onComments: (HarborPost) -> Unit) {
    var draft by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(14.dp)) {
            Text("Your feed", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = HarborInk)
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(12.dp)) {
                    OutlinedTextField(draft, { draft = it }, Modifier.fillMaxWidth(),
                        placeholder = { Text("What’s happening?") }, minLines = 2)
                    Button(onClick = { if (draft.isNotBlank()) { onPost(draft); draft = "" } },
                        enabled = draft.isNotBlank(), modifier = Modifier.align(Alignment.End)) { Text("Publish") }
                }
            }
        }
        if (posts.isEmpty()) {
            Text("No posts yet. Be the first to share something.", color = HarborMuted, modifier = Modifier.padding(18.dp))
        } else LazyColumn(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(posts, key = { it.id }) { post ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(15.dp)) {
                        Text(post.author.ifBlank { "Harbor member" }, fontWeight = FontWeight.Bold, color = HarborInk)
                        if (post.username.isNotBlank()) Text("@${post.username}", color = HarborMuted, fontSize = 12.sp)
                        Spacer(Modifier.height(10.dp))
                        Text(post.body, color = HarborInk, fontSize = 16.sp)
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { onLike(post) }) { Text(if (uid in post.likes) "♥ Liked" else "♡ Like") }
                            Text("${post.likes.size}", color = HarborMuted)
                            TextButton(onClick = { onComments(post) }) { Text("Comments") }
                            Spacer(Modifier.weight(1f))
                            Text(formatTime(post.createdAt), color = HarborMuted, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExploreScreen(db: FirebaseFirestore, uid: String, onChat: (Map<String, Any>) -> Unit) {
    var query by remember { mutableStateOf("") }
    var people by remember { mutableStateOf(listOf<Map<String, Any>>()) }
    DisposableEffect(Unit) {
        val listener = db.collection("users").addSnapshotListener { snap, _ ->
            people = snap?.documents.orEmpty().map { it.data.orEmpty() }.filter { it["uid"] != uid }
        }
        onDispose { listener.remove() }
    }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Discover people", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = HarborInk)
        HarborField(query, { query = it }, "Search name or username")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(people.filter {
                val q = query.trim().removePrefix("@")
                q.isBlank() || it["displayName"].toString().contains(q, true) || it["username"].toString().contains(q, true)
            }) { person ->
                val personUid = person["uid"]?.toString().orEmpty()
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(person["displayName"]?.toString().orEmpty(), fontWeight = FontWeight.Bold)
                            Text("@${person["username"] ?: ""}", color = HarborMuted)
                        }
                        TextButton(onClick = {
                            db.collection("follows").document("${uid}_$personUid").set(
                                mapOf("followerId" to uid, "followingId" to personUid, "createdAt" to System.currentTimeMillis())
                            )
                        }) { Text("Follow") }
                        TextButton(onClick = { onChat(person) }) { Text("Message") }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileScreen(name: String, username: String, bio: String,
                          onSave: (String, String, String) -> Unit, onDeleteAccount: () -> Unit) {
    var n by remember(name) { mutableStateOf(name) }
    var u by remember(username) { mutableStateOf(username) }
    var b by remember(bio) { mutableStateOf(bio) }
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Your profile", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = HarborInk)
        HarborField(n, { n = it }, "Display name")
        HarborField(u, { u = it }, "Username")
        OutlinedTextField(b, { b = it }, Modifier.fillMaxWidth(), label = { Text("Bio") }, minLines = 3)
        Button(onClick = { onSave(n, u, b) }, Modifier.fillMaxWidth()) { Text("Save profile") }
        Spacer(Modifier.height(12.dp))
        Text("Account", fontWeight = FontWeight.Bold, color = HarborInk)
        Text("Account deletion permanently removes your Firebase Authentication account. Associated Firestore content needs a separate deletion workflow.", color = HarborMuted, fontSize = 12.sp)
        OutlinedButton(onClick = onDeleteAccount, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)) {
            Text("Delete account")
        }
    }
}

@Composable
private fun CommentsScreen(db: FirebaseFirestore, postId: String, uid: String, author: String, onBack: () -> Unit) {
    var body by remember { mutableStateOf("") }
    var comments by remember { mutableStateOf(listOf<Map<String, Any>>()) }
    DisposableEffect(postId) {
        val listener = db.collection("posts").document(postId).collection("comments")
            .addSnapshotListener { snap, _ -> comments = snap?.documents.orEmpty().map { it.data.orEmpty() }.sortedBy { it["createdAt"] as? Long ?: 0L } }
        onDispose { listener.remove() }
    }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        TextButton(onClick = onBack) { Text("← Back to feed") }
        Text("Comments", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(body, { body = it }, Modifier.weight(1f), placeholder = { Text("Write a comment") })
            IconButton(onClick = {
                if (body.isNotBlank()) db.collection("posts").document(postId).collection("comments").add(
                    mapOf("uid" to uid, "author" to author, "body" to body.trim(), "createdAt" to System.currentTimeMillis())
                ).addOnSuccessListener { body = "" }
            }) { Text("➤") }
        }
        LazyColumn { items(comments) { item ->
            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Column(Modifier.padding(12.dp)) {
                    Text(item["author"]?.toString().orEmpty(), fontWeight = FontWeight.Bold)
                    Text(item["body"]?.toString().orEmpty())
                }
            }
        } }
    }
}

@Composable
private fun InboxScreen(db: FirebaseFirestore, uid: String, onOpen: (Map<String, Any>) -> Unit) {
    var people by remember { mutableStateOf(listOf<Map<String, Any>>()) }
    DisposableEffect(Unit) {
        val listener = db.collection("users").addSnapshotListener { snap, _ ->
            people = snap?.documents.orEmpty().map { it.data.orEmpty() }.filter { it["uid"] != uid }
        }
        onDispose { listener.remove() }
    }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Messages", fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Choose a Harbor member to start a conversation.", color = HarborMuted)
        LazyColumn {
            items(people) { person ->
                Row(Modifier.fillMaxWidth().clickable { onOpen(person) }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(person["displayName"]?.toString().orEmpty(), fontWeight = FontWeight.Bold)
                        Text("@${person["username"] ?: ""}", color = HarborMuted)
                    }
                    Text("Open chat", color = HarborBlue)
                }
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun ChatScreen(db: FirebaseFirestore, uid: String, person: Map<String, Any>, onBack: () -> Unit) {
    val other = person["uid"]?.toString().orEmpty()
    val chatId = listOf(uid, other).sorted().joinToString("_")
    var draft by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf(listOf<Map<String, Any>>()) }
    DisposableEffect(chatId) {
        val listener = db.collection("chats").document(chatId).collection("messages")
            .addSnapshotListener { snap, _ -> messages = snap?.documents.orEmpty().map { it.data.orEmpty() }.sortedBy { it["createdAt"] as? Long ?: 0L } }
        onDispose { listener.remove() }
    }
    Column(Modifier.fillMaxSize().padding(12.dp)) {
        TextButton(onClick = onBack) { Text("← Messages") }
        Text(person["displayName"]?.toString().orEmpty(), fontSize = 21.sp, fontWeight = FontWeight.Bold)
        LazyColumn(Modifier.weight(1f), reverseLayout = false) {
            items(messages) { msg ->
                val mine = msg["senderId"] == uid
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
                    Surface(color = if (mine) Color(0xFFDCE9FF) else Color.White, shape = RoundedCornerShape(14.dp)) {
                        Column(Modifier.padding(10.dp)) {
                            Text(msg["body"]?.toString().orEmpty())
                            Text(if (mine) "You" else person["displayName"]?.toString().orEmpty(), fontSize = 10.sp, color = HarborMuted)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(draft, { draft = it }, Modifier.weight(1f), placeholder = { Text("Message…") })
            IconButton(onClick = {
                if (draft.isNotBlank() && other.isNotBlank()) {
                    db.collection("chats").document(chatId).collection("messages").add(
                        mapOf("senderId" to uid, "receiverId" to other, "body" to draft.trim(), "createdAt" to System.currentTimeMillis())
                    ).addOnSuccessListener { draft = "" }
                }
            }) { Text("➤") }
        }
    }
}

private fun formatTime(time: Long): String =
    if (time <= 0L) "" else SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(time))
