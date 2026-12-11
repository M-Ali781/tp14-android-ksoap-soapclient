package ma.projet.soapclient

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ma.projet.soapclient.adapter.CompteAdapter
import ma.projet.soapclient.beans.Compte
import ma.projet.soapclient.beans.TypeCompte
import ma.projet.soapclient.databinding.ActivityMainBinding
import ma.projet.soapclient.ws.CompteSoapService

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val soapService = CompteSoapService()
    private val compteAdapter = CompteAdapter(::confirmDelete)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = compteAdapter
        binding.buttonAdd.setOnClickListener { showCreateDialog() }
        loadComptes()
    }

    private fun loadComptes() {
        binding.textStatus.text = getString(R.string.loading_accounts)
        lifecycleScope.launch {
            runCatching { withContext(Dispatchers.IO) { soapService.getComptes() } }
                .onSuccess { comptes ->
                    compteAdapter.updateComptes(comptes)
                    binding.textStatus.text = if (comptes.isEmpty()) {
                        getString(R.string.empty_accounts)
                    } else {
                        getString(R.string.account_count, comptes.size)
                    }
                }
                .onFailure { showError(it) }
        }
    }

    private fun showCreateDialog() {
        val dialogContent = LayoutInflater.from(this).inflate(R.layout.dialog_compte, null)
        val balanceLayout = dialogContent.findViewById<TextInputLayout>(R.id.tilSolde)
        val balanceInput = dialogContent.findViewById<TextInputEditText>(R.id.etSolde)
        val typeGroup = dialogContent.findViewById<RadioGroup>(R.id.typeGroup)

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(R.string.add_account)
            .setView(dialogContent)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.create, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val balance = balanceInput.text?.toString()?.trim()?.replace(',', '.')?.toDoubleOrNull()
                if (balance == null || !balance.isFinite() || balance < 0.0) {
                    balanceLayout.error = getString(R.string.invalid_balance)
                    return@setOnClickListener
                }
                balanceLayout.error = null
                val type = if (typeGroup.checkedRadioButtonId == R.id.radioEpargne) {
                    TypeCompte.EPARGNE
                } else {
                    TypeCompte.COURANT
                }
                dialog.dismiss()
                createCompte(balance, type)
            }
        }
        dialog.show()
    }

    private fun createCompte(balance: Double, type: TypeCompte) {
        lifecycleScope.launch {
            runCatching { withContext(Dispatchers.IO) { soapService.createCompte(balance, type) } }
                .onSuccess {
                    Toast.makeText(this@MainActivity, R.string.account_created, Toast.LENGTH_SHORT).show()
                    loadComptes()
                }
                .onFailure { showError(it) }
        }
    }

    private fun confirmDelete(compte: Compte) {
        val id = compte.id ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_title)
            .setMessage(getString(R.string.delete_confirmation, id))
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete_account) { _, _ -> deleteCompte(id) }
            .show()
    }

    private fun deleteCompte(id: Long) {
        lifecycleScope.launch {
            runCatching { withContext(Dispatchers.IO) { soapService.deleteCompte(id) } }
                .onSuccess { deleted ->
                    if (deleted) {
                        Toast.makeText(this@MainActivity, R.string.account_deleted, Toast.LENGTH_SHORT).show()
                        loadComptes()
                    } else {
                        Toast.makeText(this@MainActivity, R.string.account_not_found, Toast.LENGTH_SHORT).show()
                    }
                }
                .onFailure { showError(it) }
        }
    }

    private fun showError(error: Throwable) {
        binding.textStatus.text = getString(R.string.server_error)
        Toast.makeText(
            this,
            getString(R.string.server_error_detail, error.localizedMessage ?: error.javaClass.simpleName),
            Toast.LENGTH_LONG
        ).show()
    }
}
