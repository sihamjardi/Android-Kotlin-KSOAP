package me.siham.mybanksoapapp.soap

import me.siham.mybanksoapapp.model.BankAccount
import me.siham.mybanksoapapp.model.AccountType
import org.ksoap2.SoapEnvelope
import org.ksoap2.serialization.SoapObject
import org.ksoap2.serialization.SoapSerializationEnvelope
import org.ksoap2.transport.HttpTransportSE

import java.text.SimpleDateFormat
import java.util.*

/**
 * Service SOAP pour gérer les comptes bancaires
 */
class BankService {

    // Namespace et URL du service SOAP
    private val NAMESPACE = "http://ws.bankservice/"
    private val URL = "http://10.0.2.2:8082/services/bankService"

    // Méthodes exposées par le service
    private val METHOD_GET_ACCOUNTS = "getAccounts"
    private val METHOD_CREATE_ACCOUNT = "createAccount"
    private val METHOD_DELETE_ACCOUNT = "deleteAccount"

    /**
     * Récupère la liste des comptes depuis le service SOAP
     * @return Liste des BankAccount
     */
    fun getAccounts(): List<BankAccount> {
        val request = SoapObject(NAMESPACE, METHOD_GET_ACCOUNTS)
        val envelope = SoapSerializationEnvelope(SoapEnvelope.VER11).apply {
            dotNet = false // Indique qu'on ne consomme pas un service .NET
            setOutputSoapObject(request)
        }

        val transport = HttpTransportSE(URL)
        val accounts = mutableListOf<BankAccount>()

        try {
            // Appel du service SOAP
            transport.call("", envelope)
            val response = envelope.bodyIn as SoapObject

            // Parcours de tous les comptes renvoyés
            for (i in 0 until response.propertyCount) {
                val soapAccount = response.getProperty(i) as SoapObject
                val account = BankAccount(
                    accountId = soapAccount.getPropertySafelyAsString("accountId")?.toLongOrNull(),
                    balance = soapAccount.getPropertySafelyAsString("balance")?.toDoubleOrNull() ?: 0.0,
                    creationDate = SimpleDateFormat("yyyy-MM-dd").parse(
                        soapAccount.getPropertySafelyAsString("creationDate")
                    ) ?: Date(),
                    accountType = AccountType.valueOf(
                        soapAccount.getPropertySafelyAsString("accountType")
                    )
                )
                accounts.add(account)
            }
        } catch (e: Exception) {
            e.printStackTrace() // Log des erreurs pour le débogage
        }

        return accounts
    }

    /**
     * Crée un nouveau compte bancaire
     * @param balance Solde initial
     * @param type Type de compte (CURRENT ou SAVINGS)
     * @return true si création réussie, false sinon
     */
    fun createAccount(balance: Double, type: AccountType): Boolean {
        val request = SoapObject(NAMESPACE, METHOD_CREATE_ACCOUNT).apply {
            addProperty("balance", balance)
            addProperty("accountType", type.name)
        }

        val envelope = SoapSerializationEnvelope(SoapEnvelope.VER11).apply {
            dotNet = false
            setOutputSoapObject(request)
        }

        val transport = HttpTransportSE(URL)

        return try {
            transport.call("", envelope)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Supprime un compte bancaire par son ID
     * @param accountId ID du compte à supprimer
     * @return true si suppression réussie, false sinon
     */
    fun deleteAccount(accountId: Long): Boolean {
        val request = SoapObject(NAMESPACE, METHOD_DELETE_ACCOUNT).apply {
            addProperty("accountId", accountId)
        }

        val envelope = SoapSerializationEnvelope(SoapEnvelope.VER11).apply {
            dotNet = false
            setOutputSoapObject(request)
        }

        val transport = HttpTransportSE(URL)

        return try {
            transport.call("", envelope)
            envelope.response as Boolean
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
