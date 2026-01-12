package me.siham.mybanksoapapp

import android.os.Bundle
import android.widget.Button
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.siham.mybanksoapapp.adapters.BankAccountAdapter
import me.siham.mybanksoapapp.model.AccountType
import me.siham.mybanksoapapp.soap.BankService

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var btnAdd: Button
    private val adapter = BankAccountAdapter()
    private val bankService = BankService()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupRecyclerView()
        setupListeners()
        loadAccounts()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerView)
        btnAdd = findViewById(R.id.btnAddAccount)
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        adapter.onDeleteClick = { account ->
            MaterialAlertDialogBuilder(this)
                .setTitle("Supprimer le compte")
                .setMessage("Voulez-vous vraiment supprimer ce compte ?")
                .setPositiveButton("Supprimer") { _, _ ->
                    lifecycleScope.launch(Dispatchers.IO) {
                        val success = bankService.deleteAccount(account.accountId!!)
                        withContext(Dispatchers.Main) {
                            if (success) {
                                adapter.removeAccount(account)
                                Toast.makeText(this@MainActivity, "Compte supprimé.", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(this@MainActivity, "Erreur lors de la suppression.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
                .setNegativeButton("Annuler", null)
                .show()
        }
    }

    private fun setupListeners() {
        btnAdd.setOnClickListener { showAddAccountDialog() }
    }

    private fun showAddAccountDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_account, null)

        MaterialAlertDialogBuilder(this)
            .setView(dialogView)
            .setTitle("Ajouter un compte")
            .setPositiveButton("Ajouter") { _, _ ->
                val etBalance = dialogView.findViewById<TextInputEditText>(R.id.etBalance)
                val radioCurrent = dialogView.findViewById<RadioButton>(R.id.radioCurrent)

                val balance = etBalance.text.toString().toDoubleOrNull() ?: 0.0
                val type = if (radioCurrent.isChecked) AccountType.CURRENT else AccountType.SAVINGS

                lifecycleScope.launch(Dispatchers.IO) {
                    val success = bankService.createAccount(balance, type)
                    withContext(Dispatchers.Main) {
                        if (success) {
                            Toast.makeText(this@MainActivity, "Compte ajouté.", Toast.LENGTH_SHORT).show()
                            loadAccounts()
                        } else {
                            Toast.makeText(this@MainActivity, "Erreur lors de l'ajout.", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun loadAccounts() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val accounts = bankService.getAccounts()
                withContext(Dispatchers.Main) {
                    if (accounts.isNotEmpty()) {
                        adapter.updateAccounts(accounts)
                    } else {
                        Toast.makeText(this@MainActivity, "Aucun compte trouvé.", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "Erreur: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
