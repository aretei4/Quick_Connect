package com.khaga.mobile.mokhata.transentry

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.fragment.findNavController
import com.khaga.mobile.mokhata.util.UserDetails


/**
 * A simple [Fragment] subclass as the default destination in the navigation.
 */
class TransactionEntry {


    @Composable
    fun FloatingButtonExample(label:String,callBack:(result:Int) -> Unit) {
        Scaffold(
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {callBack(0)},
                    //  backgroundColor = MaterialTheme.colors.primary
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = label,
                        tint = Color.White
                    )
                }
            },
            content = { padding ->
                // Main content goes here
                Text(
                    text = label,
                    fontSize = 24.sp,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )
            }
        )
    }

        @Composable
    fun CounterApp() {
        // Step 1: Define state variable with remember and mutableStateOf
        var count = remember { mutableStateOf(0) }

        // Step 2: Create UI components
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Count: $count",
               // style = MaterialTheme.typography..copy(fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = { count.value++ }) {
                Text("Increment")
            }

        }
    }

    @Preview(showBackground = true)
    @Composable
    fun PreviewCounterApp() {
        FloatingButtonExample("add",{
            Log.d("TransactionEntry","    ***********   "+it)
        })
      //  CounterApp()
    }





}