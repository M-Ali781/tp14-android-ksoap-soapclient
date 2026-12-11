package ma.projet.soapclient.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ma.projet.soapclient.R
import ma.projet.soapclient.beans.Compte
import ma.projet.soapclient.databinding.ItemCompteBinding
import java.text.SimpleDateFormat
import java.util.Locale

class CompteAdapter(
    private val onDeleteClick: (Compte) -> Unit
) : RecyclerView.Adapter<CompteAdapter.CompteViewHolder>() {
    private val comptes = mutableListOf<Compte>()

    fun updateComptes(newComptes: List<Compte>) {
        comptes.clear()
        comptes.addAll(newComptes)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CompteViewHolder {
        val binding = ItemCompteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CompteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CompteViewHolder, position: Int) {
        holder.bind(comptes[position])
    }

    override fun getItemCount() = comptes.size

    inner class CompteViewHolder(
        private val binding: ItemCompteBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(compte: Compte) {
            binding.textId.text = binding.root.context.getString(
                R.string.account_number,
                compte.id ?: "—"
            )
            binding.textSolde.text = binding.root.context.getString(R.string.balance_value, compte.solde)
            val formattedDate = SimpleDateFormat(DATE_PATTERN, Locale.getDefault()).format(compte.dateCreation)
            binding.textDetails.text = "$formattedDate  •  ${compte.type.name}"
            binding.buttonDelete.setOnClickListener { onDeleteClick(compte) }
        }
    }

    private companion object {
        const val DATE_PATTERN = "dd/MM/yyyy"
    }
}
