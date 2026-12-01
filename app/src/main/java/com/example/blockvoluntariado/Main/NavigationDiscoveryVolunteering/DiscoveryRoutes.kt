package com.example.blockvoluntariado.Main.NavigationDiscoveryVolunteering


import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

@Serializable
data object MyProjectsRoute

@Serializable
data class ManageProjectRoute(val convocatoriaId: Int)

@Serializable
data class DetailRoute(val id: Int)