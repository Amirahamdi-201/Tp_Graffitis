package com.sagarkoli.tp_graffitis


import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/**
 * Client simple pour un canal de graffitis.
 *
 * - Ouvre une WebSocket sur baseUrl/ws/channelName
 * - Expose :
 *   - state : état de la connexion ("Disconnected", "Opened", "Closed", "Failure: ...")
 *   - messages : flux des messages texte reçus (chaque message = un tracé au format demandé)
 *   - sendText(...) : envoie un message texte sur le canal
 *
 * Le paramètre [scope] doit être un scope "vivant" pendant la durée de connexion
 * (par ex. viewModelScope ou rememberCoroutineScope()).
 */
class SketchChannelClient(
    private val baseUrl: String,
    private val channelName: String,
    private val scope: CoroutineScope
) {
    // Flots créés par la fonction utilitaire du TP
    // WebsocketFlows = Pair<MutableSharedFlow<WebsocketInputMessage>, Flow<WebsocketOutputMessage>>
    private val flows: WebsocketFlows =
        communicateWithWebsocket("$baseUrl/ws/$channelName")

    // Premier élément du pair : flot d'entrée -> ce que NOUS envoyons au serveur
    private val inputFlow = flows.first

    // Deuxième élément : flot de sortie -> ce que le SERVEUR nous envoie
    private val outputFlow = flows.second

    // --------- État de connexion ---------

    // état interne modifiable
    private val _state = MutableStateFlow("Disconnected")

    // état exposé en lecture seule
    val state: StateFlow<String> = _state

    // --------- Messages texte reçus ---------

    // flux interne bufferisé des messages texte bruts
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 64)

    // flux exposé à l'extérieur, en lecture seule
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    // Job qui collecte les messages de outputFlow
    private var outputJob: Job? = null

    /**
     * Lance la connexion (si pas déjà en cours) et commence à écouter les messages du serveur.
     */
    fun connect() {
        // éviter de lancer plusieurs collectors pour la même WebSocket
        if (outputJob != null) return

        outputJob = scope.launch(Dispatchers.IO) {
            outputFlow.collect { msg: WebsocketOutputMessage ->
                when (msg) {
                    is OpenedMessage -> _state.value = "Opened"
                    is ClosedMessage -> _state.value = "Closed"
                    is FailureMessage -> _state.value = "Failure: ${msg.cause.message}"

                    is TextMessage -> {
                        // message texte reçu : on le propage au flux messages
                        _messages.emit(msg.content)
                    }

                    // BinaryMessage est ignoré pour ce TP
                    else -> Unit
                }
            }
        }
    }

    /**
     * Envoie un message texte au serveur via la WebSocket.
     * (Ici chaque message sera une ligne décrivant un tracé.)
     */
    suspend fun sendText(message: String) {
        inputFlow.emit(TextMessage(message))
    }

    /**
     * Arrête l'écoute et ferme proprement la connexion.
     */
    fun disconnect() {
        outputJob?.cancel()
        outputJob = null
    }
}
