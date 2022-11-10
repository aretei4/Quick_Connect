package com.khaga.mobile.mokhata.trans

import android.graphics.Color
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.RecyclerView
import com.khaga.mobile.mokhata.R
import com.khaga.mobile.mokhata.model.AccountModel
import com.khaga.mobile.mokhata.model.TransModel
import com.khaga.mobile.mokhata.util.Constants
import com.khaga.mobile.mokhata.util.UserDetails
import com.khaga.mobile.mokhata.util.Util


class TransactionAdapter(
    private val context: FragmentActivity?,
    private val transViewModel: TransactionViewModel,
    private var transList: List<TransModel> = emptyList()
) :
    RecyclerView.Adapter<TransactionAdapter.MyViewHolder>() {

    private val inflater: LayoutInflater = LayoutInflater.from(context)
    private lateinit var extraView: HashMap<String,TextView>
    val TAG = "TransactionAdapter"
    inner class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val tvTransDate: TextView = itemView.findViewById(R.id.tvTransDate)
        val tvTransGave: TextView = itemView.findViewById(R.id.tvTransGave)
        val tvTransGot: TextView = itemView.findViewById(R.id.tvTransGot)
        val tvTransComments: TextView = itemView.findViewById(R.id.tvTransComments)
        val tvTransInterest: TextView = itemView.findViewById(R.id.tvTransInterest)
        val ibRightDelete: ImageButton = itemView.findViewById(R.id.ibTransDelete)
    }

    fun setExtraView(loExtraView: HashMap<String,TextView>){
        extraView = loExtraView
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = inflater.inflate(R.layout.adapters_transaction, parent, false)
        return MyViewHolder(view)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        var transDetails:TransModel = transList[position]
        holder.tvTransDate.text = transDetails.transDate
        holder.tvTransGave.text =""+transDetails.transGave
        holder.tvTransGot.text = ""+transDetails.transGot
        holder.tvTransComments.text = transDetails.transComment

        if((transDetails.transInterest!! > 0.00)){
            holder.tvTransInterest.text = transDetails.transInterest.toString()+"%/Month"
        }


       // if(!(transDetails.interestDate.isNullOrEmpty())
         //   && Util.checkInterst(transDetails.interestDate!!))
        //transViewModel.interestTrans(transDetails)
        //olors =
        holder.ibRightDelete.setOnClickListener {
            transViewModel.deleteTrans(transList[position],this)

        }
    }

    override fun getItemCount(): Int {
        return transList!!.size
    }

    fun refreshAdapter(dataList: List<TransModel>) {
        this.transList = dataList
        notifyDataSetChanged()

    }

    fun sumAcc() {

        var given:Double = 0.00
        var taken:Double = 0.00

        for (item in this.transList){
            Log.d(TAG,item.toString())

                given = given+item.transGave!!.toDouble()
                taken = taken+item.transGot!!.toDouble()
            Log.d(TAG,"taken "+taken+ "    g "+given)
        }
        Log.d(TAG," *************** taken "+taken+ "    g "+given)

        extraView.get(Constants.TAKEN)!!.text = ""+taken
        extraView.get(Constants.GIVEN)!!.text = ""+given
        var total = given-taken
        UserDetails.ACC_GIVEN_AMT = given
        UserDetails.ACC_TAKEN_AMT = taken
        UserDetails.ACC_TOTAL_AMT= total

        if(total > 0.0){
            extraView.get(Constants.TOTAL)!!.setTextColor(Color.parseColor("#22C829"))
        }else{
            extraView.get(Constants.TOTAL)!!.setTextColor(Color.parseColor("#F44336"))
            total = -1*total
        }
        extraView.get(Constants.TOTAL)!!.text = UserDetails.ACC_NAME+" :  "+(total)

       }

    fun addNewAcc(trans: TransModel) {
        var tranList:ArrayList<TransModel> =  (ArrayList<TransModel>(this.transList))
        tranList.add(trans)
        this.transList = tranList
        notifyDataSetChanged()
    }

    fun removeAcc(trans: TransModel) {
        var empId = trans.id
        var tranList:ArrayList<TransModel> =  (ArrayList<TransModel>(this.transList))
        this.transList =  tranList.filter {! (it.id.equals(empId)) }
        notifyDataSetChanged()
    }
}