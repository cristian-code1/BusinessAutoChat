package br.com.businessautochat.data.repository

import br.com.businessautochat.data.dao.ClientDao
import br.com.businessautochat.data.dao.AttendanceDao
import br.com.businessautochat.data.entity.Client
import br.com.businessautochat.data.entity.AttendanceHistory
import kotlinx.coroutines.flow.Flow

class ClientRepository(
    private val clientDao: ClientDao,
    private val attendanceDao: AttendanceDao
) {
    fun getAllClients(): Flow<List<Client>> = clientDao.getAll()
    fun searchClients(query: String): Flow<List<Client>> = clientDao.search(query)
    fun getBySegment(segment: String): Flow<List<Client>> = clientDao.getBySegment(segment)
    fun getByTag(tag: String): Flow<List<Client>> = clientDao.getByTag(tag)
    fun clientCount(): Flow<Int> = clientDao.count()
    fun getSegments(): Flow<List<String>> = clientDao.getAllSegments()

    suspend fun getClient(id: Long): Client? = clientDao.getById(id)

    suspend fun insertClient(client: Client): Long = clientDao.insert(client)

    suspend fun updateClient(client: Client) = clientDao.update(
        client.copy(updatedAt = System.currentTimeMillis())
    )

    suspend fun deleteClient(client: Client) = clientDao.delete(client)

    suspend fun deleteClientById(id: Long) = clientDao.deleteById(id)

    // Histórico
    fun getHistory(clientId: Long): Flow<List<AttendanceHistory>> =
        attendanceDao.getByClient(clientId)

    suspend fun addHistory(history: AttendanceHistory): Long =
        attendanceDao.insert(history)

    fun pendingAttendances(): Flow<Int> = attendanceDao.countPending()
}
