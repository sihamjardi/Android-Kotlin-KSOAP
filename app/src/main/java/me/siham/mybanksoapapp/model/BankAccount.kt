package me.siham.mybanksoapapp.model

import java.util.Date

// Data class représentant un compte bancaire
data class BankAccount(
    val accountId: Long?,           // Identifiant unique
    val balance: Double,            // Solde du compte
    val creationDate: Date,         // Date de création
    val accountType: AccountType    // Type du compte
)

// Enumération pour les types de comptes
enum class AccountType {
    CURRENT, SAVINGS
}