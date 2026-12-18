package com.example.data

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.StudentAccount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "scholar_accounts")

enum class AuthErrorCode {
    NAME_REQUIRED,
    NAME_TOO_SHORT,
    PASSWORD_TOO_SHORT,
    PASSWORD_MISMATCH,
    ACCOUNT_EXISTS,
    INVALID_CREDENTIALS
}

sealed interface AuthResult {
    data class Success(val account: StudentAccount) : AuthResult
    data class Failure(val code: AuthErrorCode) : AuthResult
}

private data class StoredAccountRecord(
    val id: String,
    val name: String,
    val saltBase64: String,
    val hashBase64: String,
    val createdAt: Long
) {
    fun toStudentAccount() = StudentAccount(id = id, name = name, createdAt = createdAt)
}

class LocalAuthRepository(private val context: Context) {

    private object Keys {
        val ACCOUNTS_JSON = stringPreferencesKey("accounts_json")
        val ACTIVE_STUDENT_ID = stringPreferencesKey("active_student_id")
    }

    val currentAccount: Flow<StudentAccount?> = context.authDataStore.data.map { prefs ->
        val activeId = prefs[Keys.ACTIVE_STUDENT_ID] ?: return@map null
        if (activeId.isBlank()) return@map null
        val accounts = parseAccounts(prefs[Keys.ACCOUNTS_JSON])
        accounts.firstOrNull { it.id == activeId }?.toStudentAccount()
    }

    suspend fun signUp(name: String, password: String, confirmPassword: String): AuthResult {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return AuthResult.Failure(AuthErrorCode.NAME_REQUIRED)
        if (cleanName.length < 2) return AuthResult.Failure(AuthErrorCode.NAME_TOO_SHORT)
        if (password.length < 4) return AuthResult.Failure(AuthErrorCode.PASSWORD_TOO_SHORT)
        if (password != confirmPassword) return AuthResult.Failure(AuthErrorCode.PASSWORD_MISMATCH)

        val salt = generateSalt()
        val hash = withContext(Dispatchers.Default) { hashPassword(password, salt) }
        val record = StoredAccountRecord(
            id = UUID.randomUUID().toString(),
            name = cleanName,
            saltBase64 = Base64.encodeToString(salt, Base64.NO_WRAP),
            hashBase64 = Base64.encodeToString(hash, Base64.NO_WRAP),
            createdAt = System.currentTimeMillis()
        )

        var duplicateFound = false
        context.authDataStore.edit { mutable ->
            val accounts = parseAccounts(mutable[Keys.ACCOUNTS_JSON]).toMutableList()
            if (accounts.any { it.name.equals(cleanName, ignoreCase = true) }) {
                duplicateFound = true
            } else {
                accounts.add(record)
                mutable[Keys.ACCOUNTS_JSON] = encodeAccounts(accounts)
                mutable[Keys.ACTIVE_STUDENT_ID] = record.id
            }
        }
        return if (duplicateFound) {
            AuthResult.Failure(AuthErrorCode.ACCOUNT_EXISTS)
        } else {
            AuthResult.Success(record.toStudentAccount())
        }
    }

    suspend fun signIn(name: String, password: String): AuthResult {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return AuthResult.Failure(AuthErrorCode.NAME_REQUIRED)
        if (password.length < 4) return AuthResult.Failure(AuthErrorCode.PASSWORD_TOO_SHORT)

        val prefs = context.authDataStore.data.first()
        val accounts = parseAccounts(prefs[Keys.ACCOUNTS_JSON])
        val record = accounts.firstOrNull { it.name.equals(cleanName, ignoreCase = true) }
            ?: return AuthResult.Failure(AuthErrorCode.INVALID_CREDENTIALS)

        val matches = withContext(Dispatchers.Default) {
            val salt = Base64.decode(record.saltBase64, Base64.NO_WRAP)
            val expectedHash = Base64.decode(record.hashBase64, Base64.NO_WRAP)
            val candidateHash = hashPassword(password, salt)
            MessageDigest.isEqual(expectedHash, candidateHash)
        }

        if (!matches) {
            return AuthResult.Failure(AuthErrorCode.INVALID_CREDENTIALS)
        }

        context.authDataStore.edit { mutable ->
            mutable[Keys.ACTIVE_STUDENT_ID] = record.id
        }
        return AuthResult.Success(record.toStudentAccount())
    }

    suspend fun signOut() {
        context.authDataStore.edit { mutable ->
            mutable[Keys.ACTIVE_STUDENT_ID] = ""
        }
    }

    private fun generateSalt(): ByteArray {
        val salt = ByteArray(SALT_LENGTH_BYTES)
        SecureRandom().nextBytes(salt)
        return salt
    }

    private fun hashPassword(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, HASH_KEY_BITS)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun parseAccounts(raw: String?): List<StoredAccountRecord> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                val id = obj.optString("id")
                val name = obj.optString("name")
                val salt = obj.optString("salt")
                val hash = obj.optString("hash")
                val createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                if (id.isNotBlank() && name.isNotBlank() && salt.isNotBlank() && hash.isNotBlank()) {
                    StoredAccountRecord(id, name, salt, hash, createdAt)
                } else null
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeAccounts(records: List<StoredAccountRecord>): String {
        val arr = JSONArray()
        records.forEach { rec ->
            arr.put(JSONObject().apply {
                put("id", rec.id)
                put("name", rec.name)
                put("salt", rec.saltBase64)
                put("hash", rec.hashBase64)
                put("createdAt", rec.createdAt)
            })
        }
        return arr.toString()
    }

    companion object {
        private const val SALT_LENGTH_BYTES = 16
        private const val PBKDF2_ITERATIONS = 12_000
        private const val HASH_KEY_BITS = 256
    }
}
