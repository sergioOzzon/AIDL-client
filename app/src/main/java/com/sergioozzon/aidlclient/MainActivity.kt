package com.sergioozzon.aidlclient

import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.sergioozzon.aidlclient.ui.theme.AIDLClientTheme
import com.sergioozzon.aidlserver.AidlInterface

class MainActivity : ComponentActivity() {

    private var isConnected = false
    private var remoteService: AidlInterface? = null


    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(
            name: ComponentName?,
            service: IBinder?,
        ) {
            isConnected = true
            remoteService = AidlInterface.Stub.asInterface(service)
            remoteService?.setDisplayValue(
                packageName,
                android.os.Process.myPid(),
                "Data from Client"
            )
        }

        override fun onServiceDisconnected(p0: ComponentName?) {
            isConnected = false
            remoteService = null
        }

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AIDLClientTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

                    var buttonTitle by remember {
                        mutableStateOf("Connect to Service")
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Button(
                            modifier = Modifier.align(Alignment.Center),
                            onClick = {
                                isConnected = if (isConnected) {
                                    buttonTitle = "Connect to Service"
                                    disconnectFromService()
                                    false
                                } else {
                                    buttonTitle = "Disconnect from Service"
                                    connectToService()
                                    true
                                }

                            }) {
                            Text(buttonTitle)
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        disconnectFromService()
        super.onDestroy()
    }

    private fun connectToService() {
        val intent = Intent("com.sergioozzon.aidlserver.IPC_SERVICE")
        intent.setClassName(
            "com.sergioozzon.aidlserver",
            "com.sergioozzon.aidlserver.ipc.IPCService"
        )

        if (applicationContext.bindService(intent, serviceConnection, BIND_AUTO_CREATE)) {
            Toast.makeText(applicationContext, "Service connected", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(applicationContext, "Connection error", Toast.LENGTH_SHORT).show()
        }
    }

    private fun disconnectFromService() {
        if (isConnected) {
            applicationContext.unbindService(serviceConnection)
            Toast.makeText(applicationContext, "Service disconnected", Toast.LENGTH_SHORT).show()
        }
    }
}