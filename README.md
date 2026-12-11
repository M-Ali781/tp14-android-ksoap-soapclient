# TP 14 — Client Android Kotlin SOAP avec KSOAP

Application Android Kotlin qui consomme le service bancaire SOAP du TP 13 avec KSOAP 2. Elle affiche les comptes, en crée et en supprime via l’interface.

## Prérequis

- Android Studio et Android SDK 35
- JDK 17
- Un émulateur Android (API 21 ou ultérieure)
- Le service TP 13 démarré sur la machine hôte à `http://localhost:8082/services/ws`

## Démarrage

Ouvrir le projet dans Android Studio, laisser Gradle synchroniser les dépendances, puis lancer la configuration `app` sur un émulateur. Depuis l’émulateur, `10.0.2.2` désigne la machine hôte. L’URL SOAP par défaut est donc `http://10.0.2.2:8082/services/ws`.

Pour un appareil physique, remplacer cette URL par l’adresse IP locale de l’ordinateur qui héberge le service, dans `CompteSoapService.DEFAULT_ENDPOINT`.

## Fonctionnalités

- Chargement et affichage des comptes dans un `RecyclerView`.
- Création d’un compte `COURANT` ou `EPARGNE`.
- Suppression d’un compte après confirmation.
- Appels réseau exécutés sur `Dispatchers.IO` avec Kotlin Coroutines.
- Modèle Kotlin `Compte` et enum `TypeCompte`.

L’application utilise le namespace du service TP 13 (`http://ws.demo.example.com/`) et son endpoint `/services/ws`. Les deux projets TP 13 et TP 14 doivent être utilisés ensemble.

## Sécurité réseau

Le trafic HTTP en clair est activé pour l’émulateur et le serveur local du TP. Cette configuration est réservée au laboratoire ; une application distribuée doit employer HTTPS.
