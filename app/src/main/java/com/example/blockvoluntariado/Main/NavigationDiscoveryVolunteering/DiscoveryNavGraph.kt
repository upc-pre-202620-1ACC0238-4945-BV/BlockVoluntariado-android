package com.example.blockvoluntariado.Main.NavigationDiscoveryVolunteering


import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.blockvoluntariado.feature.discoveryVolunteering.presentation.ConvocatoriaDetailScreen
import com.example.blockvoluntariado.feature.discoveryVolunteering.presentation.HomeScreen
import com.example.blockvoluntariado.feature.discoveryVolunteering.presentation.ManageProjectScreen
import com.example.blockvoluntariado.feature.discoveryVolunteering.presentation.MyProjectsScreen
import com.example.blockvoluntariado.feature.participationTracking.navigation.AttendanceRoute

fun NavGraphBuilder.discoveryNavGraph(navController: NavController) {

    composable<HomeRoute> {
        HomeScreen(
            OnNavigateToDetail = { id ->
                navController.navigate(DetailRoute(id))
            }
        )
    }

    composable<MyProjectsRoute> {
        MyProjectsScreen(
            onNavigateToManage = { convocatoriaId ->
                navController.navigate(ManageProjectRoute(convocatoriaId))
            }
        )
    }

    composable<ManageProjectRoute> { backStackEntry ->
        val route: ManageProjectRoute = backStackEntry.toRoute()
        ManageProjectScreen(
            convocatoriaId = route.convocatoriaId,
            onBack = { navController.popBackStack() },
            onNavigateToAttendance = { actividadId ->
                navController.navigate(AttendanceRoute(actividadId))
            }
        )
    }

    composable<DetailRoute> { backStackEntry ->
        val detailRoute: DetailRoute = backStackEntry.toRoute()
        val postActionViewModel: com.example.blockvoluntariado.feature.application.presentation.my_applications.PostulacionActionViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel()
        ConvocatoriaDetailScreen(
            convocatoriaId = detailRoute.id,
            onBack = { navController.popBackStack() },
            postActionViewModel = postActionViewModel,
            onPostular = { id, motivation, onDone, onError ->
                postActionViewModel.apply(id.toLong(), motivation, onDone, onError)
            },
            onNavigateToApplications = {
                navController.navigate(com.example.blockvoluntariado.feature.application.navigation.MyApplicationsRoute) {
                    popUpTo(HomeRoute) { inclusive = false }
                    launchSingleTop = true
                }
            }
        )
    }
}