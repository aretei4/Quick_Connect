package com.khaga.mobile.mokhata.account

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.RecyclerView
import com.khaga.mobile.mokhata.R
import com.khaga.mobile.mokhata.model.AccountModel
import com.khaga.mobile.mokhata.util.Constants
import com.khaga.mobile.mokhata.util.Util

class AccountAdapter(
    private val context: FragmentActivity?,
    private val accViewModel: AccountViewModel,
    private var accountList: List<AccountModel> = emptyList()
) :
    RecyclerView.Adapter<AccountAdapter.MyViewHolder>() {

    private val inflater: LayoutInflater = LayoutInflater.from(context)

    inner class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val tvAccName: TextView = itemView.findViewById(R.id.tvAccName)
        val tvAccMobileNo: TextView = itemView.findViewById(R.id.tvAccMobileNo)
        val tvAccGave: TextView = itemView.findViewById(R.id.tvAccAmtGave)
        val tvAccGot: TextView = itemView.findViewById(R.id.tvAccAmtTaken)
        val ibRightDelete: ImageButton = itemView.findViewById(R.id.ibAccDelete)
        val accDeatils: LinearLayout = itemView.findViewById(R.id.rowLytAccAmt)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = inflater.inflate(R.layout.adapters_account, parent, false)
        return MyViewHolder(view)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        var accDetails:AccountModel = accountList[position]
        holder.tvAccName.text = accDetails.accName
        holder.tvAccMobileNo.text =accDetails.accMobileNo
        holder.tvAccGave.text = ""+accDetails.accGiven
        holder.tvAccGot.text = accDetails.accTaken.toString()

        //olors =
        holder.ibRightDelete.setOnClickListener {
            accViewModel.deleteAccount(accountList[position],this)

        }
        holder.accDeatils.setOnClickListener {
            accViewModel.accountetails(accountList[position])

        }

    }

    override fun getItemCount(): Int {
        return accountList!!.size
    }

    fun refreshAdapter(dataList: List<AccountModel>) {
        this.accountList = dataList
        notifyDataSetChanged()
    }

    fun sumAcc(totalG:TextView,totalT:TextView) {
        var given:Double = 0.00
        var taken:Double = 0.00
        for (item in this.accountList){
            given = given+ item.accGiven!!
            taken = taken+item.accTaken!!
        }
        totalG.text = ""+given
        totalT.text = ""+taken

    }

    fun addNewAcc(account: AccountModel) {

        var acccList:ArrayList<AccountModel> =  (ArrayList<AccountModel>(this.accountList))
        acccList.add(account)
        this.accountList= emptyList()
        this.accountList = acccList
        notifyDataSetChanged()
    }

    fun removeAcc(account: AccountModel) {
        var empId = account.accId
        var acccList:ArrayList<AccountModel> =  (ArrayList<AccountModel>(this.accountList))
        this.accountList =  acccList.filter {! (it.accId!!.equals(empId)) }
        notifyDataSetChanged()
    }
    fun isAccountExits(empId: String):Boolean {
        var accList:ArrayList<AccountModel> =  (ArrayList<AccountModel>(this.accountList))
        val filterList=  accList.filter { (it.accId!!.equals(empId)) }
        return filterList.size >0
    }

    fun clear(){
        this.accountList = emptyList();
        notifyDataSetChanged()
    }
}