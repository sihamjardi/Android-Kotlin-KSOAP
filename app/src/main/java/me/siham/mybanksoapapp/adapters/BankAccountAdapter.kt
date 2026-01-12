package me.siham.mybanksoapapp.adapters
import me.siham.mybanksoapapp.model.*
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import java.text.SimpleDateFormat
import java.util.*
import me.siham.mybanksoapapp.R


class BankAccountAdapter : RecyclerView.Adapter<BankAccountAdapter.AccountViewHolder>() {

    private var accounts = mutableListOf<BankAccount>()

    // Listeners pour gérer les clics sur Modifier et Supprimer
    var onEditClick: ((BankAccount) -> Unit)? = null
    var onDeleteClick: ((BankAccount) -> Unit)? = null

    fun updateAccounts(newAccounts: List<BankAccount>) {
        accounts.clear()
        accounts.addAll(newAccounts)
        notifyDataSetChanged()
    }

    fun removeAccount(account: BankAccount) {
        val position = accounts.indexOf(account)
        if (position >= 0) {
            accounts.removeAt(position)
            notifyItemRemoved(position)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AccountViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_account, parent, false)
        return AccountViewHolder(view)
    }

    override fun onBindViewHolder(holder: AccountViewHolder, position: Int) {
        holder.bind(accounts[position])
    }

    override fun getItemCount() = accounts.size

    inner class AccountViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val idText: TextView = view.findViewById(R.id.textAccountId)
        private val balanceText: TextView = view.findViewById(R.id.textBalance)
        private val typeChip: Chip = view.findViewById(R.id.textAccountType)
        private val dateText: TextView = view.findViewById(R.id.textCreationDate)
        private val btnEdit: MaterialButton = view.findViewById(R.id.btnEditAccount)
        private val btnDelete: MaterialButton = view.findViewById(R.id.btnDeleteAccount)

        fun bind(account: BankAccount) {
            idText.text = "Compte ID: ${account.accountId}"
            balanceText.text = "${account.balance} DH"
            typeChip.text = account.accountType.name
            dateText.text = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(account.creationDate)

            btnEdit.setOnClickListener { onEditClick?.invoke(account) }
            btnDelete.setOnClickListener { onDeleteClick?.invoke(account) }
        }
    }
}
