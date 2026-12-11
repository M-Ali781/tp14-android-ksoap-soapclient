package ma.projet.soapclient.ws

import ma.projet.soapclient.beans.Compte
import ma.projet.soapclient.beans.TypeCompte
import org.ksoap2.SoapEnvelope
import org.ksoap2.serialization.SoapObject
import org.ksoap2.serialization.SoapSerializationEnvelope
import org.ksoap2.transport.HttpTransportSE
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** KSOAP client for the Spring Boot/CXF service created in TP 13. */
class CompteSoapService(
    private val endpointUrl: String = DEFAULT_ENDPOINT
) {
    fun getComptes(): List<Compte> {
        val request = SoapObject(NAMESPACE, METHOD_GET_COMPTES)
        val envelope = envelopeFor(request)
        transport().call(SOAP_ACTION, envelope)

        val response = envelope.bodyIn as? SoapObject
            ?: error("Réponse SOAP getComptes invalide")
        return (0 until response.propertyCount).mapNotNull { index ->
            val account = response.getProperty(index) as? SoapObject ?: return@mapNotNull null
            account.toCompte()
        }
    }

    fun createCompte(solde: Double, type: TypeCompte): Compte {
        val request = SoapObject(NAMESPACE, METHOD_CREATE_COMPTE).apply {
            addProperty("solde", solde)
            addProperty("type", type.name)
        }
        val envelope = envelopeFor(request)
        transport().call(SOAP_ACTION, envelope)

        val response = envelope.bodyIn as? SoapObject
            ?: error("Réponse SOAP createCompte invalide")
        val account = (0 until response.propertyCount)
            .mapNotNull { response.getProperty(it) as? SoapObject }
            .firstOrNull()
            ?: error("Le service n'a pas renvoyé le compte créé")
        return account.toCompte()
    }

    fun deleteCompte(id: Long): Boolean {
        val request = SoapObject(NAMESPACE, METHOD_DELETE_COMPTE).apply {
            addProperty("id", id)
        }
        val envelope = envelopeFor(request)
        transport().call(SOAP_ACTION, envelope)

        val response = envelope.bodyIn
        if (response is SoapObject) {
            val result = (0 until response.propertyCount)
                .asSequence()
                .map { response.getProperty(it).toString() }
                .firstOrNull { it == "true" || it == "false" }
            return result?.toBoolean() ?: false
        }
        return response.toString().trim().toBoolean()
    }

    private fun envelopeFor(request: SoapObject) = SoapSerializationEnvelope(SoapEnvelope.VER11).apply {
        dotNet = false
        setOutputSoapObject(request)
    }

    private fun transport() = HttpTransportSE(endpointUrl, TIMEOUT_MILLIS)

    private fun SoapObject.toCompte(): Compte {
        val rawDate = getPropertySafelyAsString("dateCreation")
            .takeUnless { it.isNullOrBlank() || it == "anyType{}" }
            ?.take(10)
        val date = rawDate?.let {
            SimpleDateFormat(DATE_PATTERN, Locale.ROOT).parse(it)
        } ?: Date()
        val typeValue = getPropertySafelyAsString("type")
        val type = runCatching { TypeCompte.valueOf(typeValue) }
            .getOrDefault(TypeCompte.COURANT)

        return Compte(
            id = getPropertySafelyAsString("id").toLongOrNull(),
            solde = getPropertySafelyAsString("solde").toDoubleOrNull() ?: 0.0,
            dateCreation = date,
            type = type
        )
    }

    companion object {
        const val NAMESPACE = "http://ws.demo.example.com/"
        const val DEFAULT_ENDPOINT = "http://10.0.2.2:8082/services/ws"

        private const val METHOD_GET_COMPTES = "getComptes"
        private const val METHOD_CREATE_COMPTE = "createCompte"
        private const val METHOD_DELETE_COMPTE = "deleteCompte"
        private const val SOAP_ACTION = ""
        private const val TIMEOUT_MILLIS = 10_000
        private const val DATE_PATTERN = "yyyy-MM-dd"
    }
}
