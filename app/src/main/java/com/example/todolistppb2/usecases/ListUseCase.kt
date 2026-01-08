package com.example.todolistppb2.usecases

import com.example.todolistppb2.entity.List
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

class ListUseCase {

    private val db = Firebase.firestore
    // Sesuaikan nama collection di Firestore kamu (misal "todo" atau "list")
    private val collectionName = "list"

    // 1. GET ALL DATA
    suspend fun getList(): kotlin.collections.List<List> {
        try {
            val data = db.collection(collectionName)
                .get()
                .await()

            if (!data.isEmpty) {
                return data.documents.map {
                    List(
                        id = it.id,
                        judul = it.getString("judul") ?: "", // Mapping title -> judul
                        ket = it.getString("ket") ?: ""      // Mapping description -> ket
                    )
                }
            }
            return arrayListOf()
        } catch (exc: Exception) {
            throw Exception(exc.message)
        }
    }

    // 2. GET SINGLE DATA (Untuk Edit)
    suspend fun getListById(id: String): List? {
        val data = db.collection(collectionName)
            .document(id)
            .get()
            .await()

        if (data.exists()) {
            return List(
                id = data.id,
                judul = data.getString("judul") ?: "",
                ket = data.getString("ket") ?: ""
            )
        }
        return null
    }

    // 3. CREATE DATA
    suspend fun createList(list: List): List {
        val data = hashMapOf(
            "judul" to list.judul,
            "ket" to list.ket
        )

        try {
            val docRef = db.collection(collectionName)
                .add(data)
                .await()

            // Return object baru dengan ID dari firebase
            return List(
                id = docRef.id,
                judul = list.judul,
                ket = list.ket
            )
        } catch (exc: Exception) {
            throw Exception(exc.message)
        }
    }

    // 4. UPDATE DATA
    suspend fun updateList(list: List) {
        val payload = hashMapOf(
            "judul" to list.judul,
            "ket" to list.ket
        )

        try {
            if (list.id != null) {
                db.collection(collectionName)
                    .document(list.id) // Menggunakan list.id langsung karena di Entity Rizky id-nya String?
                    .set(payload)
                    .await()
            }
        } catch (exc: Exception) {
            throw Exception(exc.message)
        }
    }

    // 5. DELETE DATA
    suspend fun deleteList(id: String) {
        try {
            db.collection(collectionName)
                .document(id)
                .delete()
                .await()
        } catch (exc: Exception) {
            throw Exception(exc.message)
        }
    }
}