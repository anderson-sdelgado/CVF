package br.com.usinasantafe.cvf.presenter.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.com.usinasantafe.cvf.lib.Option
import br.com.usinasantafe.cvf.lib.OptionMenu
import br.com.usinasantafe.cvf.lib.OptionReturn
import br.com.usinasantafe.cvf.presenter.navigation.Args.POS_CART_ARG
import br.com.usinasantafe.cvf.presenter.navigation.Args.OPTION_ARG
import br.com.usinasantafe.cvf.presenter.navigation.Args.OPTION_MENU_ARG
import br.com.usinasantafe.cvf.presenter.navigation.Args.OPTION_RETURN_ARG
import br.com.usinasantafe.cvf.presenter.navigation.Routes.CART_ROUTE
import br.com.usinasantafe.cvf.presenter.navigation.Routes.CONFIG_ROUTE
import br.com.usinasantafe.cvf.presenter.navigation.Routes.DRIVER_ROUTE
import br.com.usinasantafe.cvf.presenter.navigation.Routes.FRONT_ROUTE
import br.com.usinasantafe.cvf.presenter.navigation.Routes.INITIAL_ROUTE
import br.com.usinasantafe.cvf.presenter.navigation.Routes.PASSWORD_ROUTE
import br.com.usinasantafe.cvf.presenter.navigation.Routes.RELEASE_ROUTE
import br.com.usinasantafe.cvf.presenter.navigation.Routes.REVIEW_ROUTE
import br.com.usinasantafe.cvf.presenter.navigation.Routes.SPLASH_ROUTE
import br.com.usinasantafe.cvf.presenter.navigation.Routes.TRUCK_ROUTE
import br.com.usinasantafe.cvf.presenter.view.UhfScreen
import br.com.usinasantafe.cvf.presenter.view.configuration.config.ConfigScreen
import br.com.usinasantafe.cvf.presenter.view.configuration.initial.InitialScreen
import br.com.usinasantafe.cvf.presenter.view.configuration.password.PasswordScreen
import br.com.usinasantafe.cvf.presenter.view.manager.front.FrontScreen
import br.com.usinasantafe.cvf.presenter.view.manager.release.ReleaseScreen
import br.com.usinasantafe.cvf.presenter.view.note.cart.CartScreen
import br.com.usinasantafe.cvf.presenter.view.note.driver.DriverScreen
import br.com.usinasantafe.cvf.presenter.view.note.review.ReviewScreen
import br.com.usinasantafe.cvf.presenter.view.note.truck.TruckScreen

import br.com.usinasantafe.cvf.lib.read.UhfManager
import br.com.usinasantafe.cvf.presenter.view.splash.SplashScreen
import kotlinx.coroutines.flow.StateFlow

@Composable
fun NavigationGraph(
    navHostController: NavHostController = rememberNavController(),
    startDestination: String = SPLASH_ROUTE,
    uhfManager: UhfManager? = null,
    triggerEvent: StateFlow<Long>? = null,
    navActions: NavigationActions = remember(navHostController) {
        NavigationActions(navHostController)
    }
) {

    NavHost(
        navController = navHostController,
        startDestination = startDestination
    ) {



        composable(SPLASH_ROUTE) {
            SplashScreen(
                onNavInitial = navActions::navigateToInitial,
                onNavFront = navActions::navigateToFront,
                onNavRelease = navActions::navigateToRelease,
                onNavNote = navActions::navigateToDriver
            )
//            val manager = uhfManager ?: remember { UhfManager() }
//            val trigger = triggerEvent ?: remember { kotlinx.coroutines.flow.MutableStateFlow(0L) }
//            UhfScreen(
//                uhfManager = manager,
//                triggerEvent = trigger
//            )
        }

        composable(INITIAL_ROUTE) {
            InitialScreen(
                onNavDriver = navActions::navigateToDriver
            )
        }

        composable(
            PASSWORD_ROUTE,
            arguments = listOf(
                navArgument(OPTION_MENU_ARG) { type = NavType.IntType },
                navArgument(OPTION_RETURN_ARG) { type = NavType.IntType },
                navArgument(POS_CART_ARG) { type = NavType.IntType }
            )
        ){ entry ->
            val optionReturn = OptionReturn.entries[entry.arguments?.getInt(OPTION_RETURN_ARG)!!]
            val optionMenu = OptionMenu.entries[entry.arguments?.getInt(OPTION_MENU_ARG)!!]
            val posCart = entry.arguments?.getInt(POS_CART_ARG)!!
            PasswordScreen(
                onNavConfig = {
                    navActions.navigateToConfig(Option.EDIT.ordinal, optionReturn.ordinal, optionMenu.ordinal, posCart)
                },
                onNavFront = {
                    navActions.navigateToFront(Option.EDIT.ordinal, optionReturn.ordinal, optionMenu.ordinal, posCart)
                },
                onNavRelease = {
                    navActions.navigateToRelease(Option.EDIT.ordinal, optionReturn.ordinal, optionMenu.ordinal, posCart)
                },
                onNavNote = {
                    when(optionReturn) {
                        OptionReturn.DRIVER -> navActions.navigateToDriver()
                        OptionReturn.TRUCK -> navActions.navigateToTruck()
                        OptionReturn.CART -> navActions.navigateToCart(posCart)
                        OptionReturn.REVIEW -> navActions.navigateToReview()
                    }
                }
            )
        }

        composable(
            CONFIG_ROUTE,
            arguments = listOf(
                navArgument(OPTION_ARG) { type = NavType.IntType },
                navArgument(OPTION_RETURN_ARG) { type = NavType.IntType },
                navArgument(OPTION_MENU_ARG) { type = NavType.IntType },
                navArgument(POS_CART_ARG) { type = NavType.IntType }
            )
        ) { entry ->
            val optionReturn = OptionReturn.entries[entry.arguments?.getInt(OPTION_RETURN_ARG)!!]
            val optionMenu = OptionMenu.entries[entry.arguments?.getInt(OPTION_MENU_ARG)!!]
            val option = Option.entries[entry.arguments?.getInt(OPTION_ARG)!!]
            val posCart = entry.arguments?.getInt(POS_CART_ARG)!!
            ConfigScreen(
                onNavFront = {
                    navActions.navigateToFront(option = option.ordinal, optionReturn.ordinal, optionMenu.ordinal, posCart)
                },
                onNavNote = {
                    when(optionReturn) {
                        OptionReturn.DRIVER -> navActions.navigateToDriver()
                        OptionReturn.TRUCK -> navActions.navigateToTruck()
                        OptionReturn.CART -> navActions.navigateToCart(posCart)
                        OptionReturn.REVIEW -> navActions.navigateToReview()
                    }
                }
            )
        }

        composable(
            FRONT_ROUTE,
            arguments = listOf(
                navArgument(OPTION_ARG) { type = NavType.IntType },
                navArgument(OPTION_RETURN_ARG) { type = NavType.IntType },
                navArgument(OPTION_MENU_ARG) { type = NavType.IntType },
                navArgument(POS_CART_ARG) { type = NavType.IntType }
            )
        ){ entry ->
            val optionReturn = OptionReturn.entries[entry.arguments?.getInt(OPTION_RETURN_ARG)!!]
            val optionMenu = OptionMenu.entries[entry.arguments?.getInt(OPTION_MENU_ARG)!!]
            val option = Option.entries[entry.arguments?.getInt(OPTION_ARG)!!]
            val posCart = entry.arguments?.getInt(POS_CART_ARG)!!
            FrontScreen(
                onNavRelease = {
                    navActions.navigateToRelease(option = option.ordinal, optionReturn.ordinal, optionMenu.ordinal, posCart)
                },
                onNavConfig = {
                    navActions.navigateToConfig(option = option.ordinal, optionReturn.ordinal, optionMenu.ordinal, posCart)
                },
                onNavNote = {
                    when(optionReturn) {
                        OptionReturn.DRIVER -> navActions.navigateToDriver()
                        OptionReturn.TRUCK -> navActions.navigateToTruck()
                        OptionReturn.CART -> navActions.navigateToCart(posCart)
                        OptionReturn.REVIEW -> navActions.navigateToReview()
                    }
                }
            )
        }

        composable(
            RELEASE_ROUTE,
            arguments = listOf(
                navArgument(OPTION_ARG) { type = NavType.IntType },
                navArgument(OPTION_RETURN_ARG) { type = NavType.IntType },
                navArgument(OPTION_MENU_ARG) { type = NavType.IntType },
                navArgument(POS_CART_ARG) { type = NavType.IntType },
            )
        ){ entry ->
            val optionReturn = OptionReturn.entries[entry.arguments?.getInt(OPTION_RETURN_ARG)!!]
            val optionMenu = OptionMenu.entries[entry.arguments?.getInt(OPTION_MENU_ARG)!!]
            val option = Option.entries[entry.arguments?.getInt(OPTION_ARG)!!]
            val posCart = entry.arguments?.getInt(POS_CART_ARG)!!
            ReleaseScreen(
                onNavFront = {
                    navActions.navigateToFront(option = option.ordinal, optionReturn.ordinal, optionMenu.ordinal, posCart)
                },
                onNavDriver = navActions::navigateToDriver,
                onNavNote = {
                    when(optionReturn) {
                        OptionReturn.DRIVER -> navActions.navigateToDriver()
                        OptionReturn.TRUCK -> navActions.navigateToTruck()
                        OptionReturn.CART -> navActions.navigateToCart(posCart)
                        OptionReturn.REVIEW -> navActions.navigateToReview()
                    }
                }
            )
        }

        composable(DRIVER_ROUTE) {
            DriverScreen(
                onNavPassword = { optionMenu ->
                    navActions.navigateToPassword(optionMenu.ordinal, OptionReturn.DRIVER.ordinal, 0)
                },
                onNavTruck = navActions::navigateToTruck
            )
        }

        composable(TRUCK_ROUTE) {
            TruckScreen(
                uhfManager = uhfManager,
                triggerEvent = triggerEvent,
                onNavPassword = { optionMenu ->
                    navActions.navigateToPassword(optionMenu.ordinal, OptionReturn.TRUCK.ordinal, 0)
                },
                onNavDriver = navActions::navigateToDriver,
                onNavCart = navActions::navigateToCart,
            )
        }

        composable(
            CART_ROUTE,
            arguments = listOf(
                navArgument(POS_CART_ARG) { type = NavType.IntType },
            )
        ) {
            CartScreen(
                uhfManager = uhfManager,
                triggerEvent = triggerEvent,
                onNavReview = navActions::navigateToReview,
                onNavDriver = navActions::navigateToDriver,
                onNavTruck = navActions::navigateToTruck,
                onNavPassword = { optionMenu, posCart ->
                    navActions.navigateToPassword(optionMenu.ordinal, OptionReturn.CART.ordinal, posCart)
                }
            )
        }

        composable(REVIEW_ROUTE) {
            ReviewScreen(
                onNavSplash = navActions::navigateToSplash
            )
        }

    }
}