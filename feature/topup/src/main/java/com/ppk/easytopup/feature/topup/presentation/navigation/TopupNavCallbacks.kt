package com.ppk.easytopup.feature.topup.presentation.navigation

sealed interface TopupNavCallbacks {
    data object NavigateUp : TopupNavCallbacks

    sealed interface Home : TopupNavCallbacks {
        data object ToConfirm : Home
        data object ToProfile : Home
    }

    sealed interface Confirm : TopupNavCallbacks {
        data class ToReview(val route: TopupRoutes.Review) : Confirm
    }

    sealed interface Review : TopupNavCallbacks {
        data class ToSuccess(val trnxId: String) : Review
        data class ToFailed(val route: TopupRoutes.Failed) : Review
    }

    sealed interface Success : TopupNavCallbacks {
        data object BackToTopup : Success
        data object ToHistory : Success
    }

    sealed interface Failed : TopupNavCallbacks {
        data object BackToTopup : Failed
    }
}
