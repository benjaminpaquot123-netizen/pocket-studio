package com.pocketstudio.app.report

import com.pocketstudio.app.download.VerifiedDownload
import com.pocketstudio.model.i18n.tr
import java.io.FileNotFoundException
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.ProtocolException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

/**
 * An error in words a beginner understands, in the interface's language: the network's and the
 * phone's usual failures get a sentence, anything else keeps its own message (or "erreur").
 */
fun Throwable.forUser(): String = when (this) {
    is UnknownHostException, is ConnectException, is NoRouteToHostException -> tr("pas de connexion internet")
    is SocketTimeoutException -> tr("la connexion est trop lente ou a coupé")
    is SSLException -> tr("la connexion sécurisée a échoué")
    is VerifiedDownload.ServerException -> tr("le serveur ne répond pas comme prévu")
    is SocketException, is ProtocolException -> tr("connexion coupée")
    is FileNotFoundException -> tr("fichier introuvable")
    is IOException -> if (message?.contains("ENOSPC") == true || message?.contains("No space") == true) tr("l'appareil est plein")
    else if (cutShort()) tr("connexion coupée") else message ?: tr("erreur de lecture ou d'écriture")
    else -> message ?: tr("erreur")
}

/** True when the connection (or the server) failed: the same try may do once the network is back. */
fun Throwable.isNetworkFailure(): Boolean = when (this) {
    is UnknownHostException, is SocketException, is SocketTimeoutException, is SSLException, is ProtocolException,
    is VerifiedDownload.NetworkException -> true
    else -> this is IOException && cutShort()
}

/** Android's own words for a connection cut in the middle of a file ("unexpected end of stream on …"). */
private fun Throwable.cutShort() = message?.contains("unexpected end of stream") == true

/** True when this failure is the phone's storage being full (ENOSPC). */
fun Throwable.isStorageFull(): Boolean =
    generateSequence(this) { it.cause }.take(5).any { e -> e.message?.let { it.contains("ENOSPC") || it.contains("No space") } == true }
