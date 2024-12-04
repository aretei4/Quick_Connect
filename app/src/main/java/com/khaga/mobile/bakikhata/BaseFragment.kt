package com.khaga.mobile.bakikhata

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment


open class BaseFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view: View = onCreateView(inflater, container, savedInstanceState)

        return view
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
    }
    open fun logout(context:Context){
      //  Timber.d("inside logger")
       // context.showSnackbar(view, "user Crated succesufly", Snackbar.LENGTH_LONG)
   //     FirebaseAuth.getInstance().signOut()
       // (context as MainActivity).commitNreplaceFragment(LoginFragment(), null)
    }
    override fun onResume() {
        super.onResume()
    }

    override fun onPause() {
        super.onPause()
    }

    override fun onStop() {
        super.onStop()
    }

    override fun onDestroyView() {
        super.onDestroyView()
    }

    open fun onBackPressed(): Boolean {
        return false
    }

    open fun addTextWatcherListner() {
    }

    open fun removeTextWatcherListner() {
    }

    open fun clickOnBackbtn() {
    }

    open fun showToastMsg(string: String) {

    }



}

