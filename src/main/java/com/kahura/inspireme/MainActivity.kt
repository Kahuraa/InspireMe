package com.kahura.inspireme

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.database.FirebaseDatabase

class MainActivity : ComponentActivity() {

    // Firebase references
    private val database = FirebaseDatabase.getInstance()
    private val quotesRef = database.getReference("quotes")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var quote by remember { mutableStateOf("Loading your first inspiration ✨") }
            var isLoading by remember { mutableStateOf(true) }

            // Fetch a random quote on app start
            LaunchedEffect(Unit) {
                fetchRandomQuote { fetchedQuote ->
                    quote = fetchedQuote
                    isLoading = false
                }
            }

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = quote,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(20.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            isLoading = true
                            fetchRandomQuote { fetchedQuote ->
                                quote = fetchedQuote
                                isLoading = false
                            }
                        }
                    ) {
                        if (isLoading) Text("Loading...")
                        else Text("New Quote ✨")
                    }
                }
            }
        }
    }

    // Helper function to fetch a random quote from Firebase
    private fun fetchRandomQuote(callback: (String) -> Unit) {
        quotesRef.get().addOnSuccessListener { snapshot ->
            if (snapshot.exists()) {
                val quotesList = snapshot.children.mapNotNull { it.getValue(String::class.java) }
                callback(if (quotesList.isNotEmpty()) quotesList.random() else "No quotes found 😅")
            } else {
                callback("No quotes in Firebase 😅")
            }
        }.addOnFailureListener {
            callback("Error loading quotes 😢")
        }
    }
}
