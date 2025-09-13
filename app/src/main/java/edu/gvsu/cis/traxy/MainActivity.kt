package edu.gvsu.cis.traxy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.repeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import edu.gvsu.cis.traxy.ui.theme.SignInDemoTheme


class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val loginViewModel: LoginViewModel by viewModels()
        enableEdgeToEdge()
        setContent {
            SignInDemoTheme {
                Scaffold(modifier = Modifier.fillMaxSize(),
                    topBar = {
                        TopAppBar(
                            colors = topAppBarColors(containerColor = Color.Blue,
                                titleContentColor = Color.White),
                            title = {Text("GVSU.edu") })
                    }) { innerPadding ->
                    LoginScreen(Modifier.padding(innerPadding),
                        viewModel = loginViewModel)
                }
            }
        }
    }
}

//@Composable
//fun Greeting(name: String, modifier: Modifier = Modifier) {
//    Text(
//        text = "Hello $name!",
//        modifier = modifier
//    )
//}

//@Preview(showBackground = true)
//@Composable
//fun GreetingPreview() {
//    SignInDemoTheme {
//        Greeting("Android")
//    }
//}

@Composable
fun LoginScreen(modifier: Modifier = Modifier, viewModel: LoginViewModel){
    val isAuthenticated by viewModel.isAuthenticated.collectAsState()
    val email by viewModel.userEmail.collectAsState("")
    var password by remember { mutableStateOf("") }
    var isShaking by remember { mutableStateOf(false) }
    val offsetX by animateFloatAsState(
        targetValue = if (isShaking) 16f else 0f,
        animationSpec = repeatable(
            iterations = 3,
            animation = tween(durationMillis = 50, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse),
        finishedListener = {isShaking = false})
    LaunchedEffect(isAuthenticated) {
        isShaking = !(isAuthenticated ?: true)
    }
    Column(modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Welcome to", modifier = Modifier.padding(top = 16.dp),
            fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Image(modifier = modifier.fillMaxWidth(0.5f), painter = painterResource(R.drawable.logo),
            contentScale = ContentScale.FillWidth, contentDescription = null)
        OutlinedTextField(value = email, onValueChange = {viewModel.setUserEmail(it)},
            placeholder = {
                Text("Enter email")
            })
        OutlinedTextField(value = password, onValueChange = {password = it},
            visualTransformation = PasswordVisualTransformation(),
            placeholder = {
                Text("Enter password")
            })
        ElevatedButton(onClick = { viewModel.authenticate(email,password) },
            modifier = Modifier.offset(x = offsetX.dp)) {
            Text("Signin")
        }
        Text(
          text = if (isAuthenticated ?: false) "Created by Alex Reiffer\nWelcome $email" else "Created by Alex Reiffer",
          modifier = modifier
        )


    }
}