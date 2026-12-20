package br.com.businessautochat

import android.app.Application
import br.com.businessautochat.data.AppDatabase
import br.com.businessautochat.data.repository.ClientRepository

class BusinessAutoChatApp : Application() {

    val database by lazy { AppDatabase.getInstance(this) }

    val clientRepository by lazy {
        ClientRepository(
            database.clientDao(),
            database.attendanceDao()
        )
    }

    override fun onCreate() {
        super.onCreate()
    }
}
