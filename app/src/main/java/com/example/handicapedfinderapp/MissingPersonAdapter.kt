package com.example.handicapedfinderapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MissingPersonAdapter(
    private val personList: List<SightingReport>,
    private val isAdmin: Boolean = false,
    private val showStatus: Boolean = false,
    private val allowContact: Boolean = true,
    private val onAction: ((SightingReport, String) -> Unit)? = null // Action: "APPROVE", "REJECT"
) : RecyclerView.Adapter<MissingPersonAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgPhoto: android.widget.ImageView = view.findViewById(R.id.ivPhoto)
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvAge: TextView = view.findViewById(R.id.tvAge)
        val tvLocation: TextView = view.findViewById(R.id.tvLocation)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val actionLayout: LinearLayout = view.findViewById(R.id.actionButtonsLayout)
        val btnApprove: Button = view.findViewById(R.id.btnApprove)
        val btnReject: Button = view.findViewById(R.id.btnReject)
        val btnContactFamily: Button = view.findViewById(R.id.btnContactFamily)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_missing_person, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val report = personList[position]
        holder.imgPhoto.setImageResource(report.imageResId)
        holder.tvName.text = report.name
        holder.tvAge.text = "Age: ${report.age}"
        
        val cityText = if (!report.city.isNullOrEmpty()) "City: ${report.city}\n" else ""
        
        holder.tvLocation.text = "${cityText}Location: ${report.location}"

        // Status Display
        if (showStatus) {
            holder.tvStatus.visibility = View.VISIBLE
            holder.tvStatus.text = "Status: ${report.status}"
            
            val colorCode = when (report.status) {
                "PENDING" -> "#FFC107" // Orange
                "APPROVED" -> "#4CAF50" // Green
                "REJECTED" -> "#F44336" // Red
                else -> "#9E9E9E" // Grey
            }
            try {
                holder.tvStatus.setTextColor(android.graphics.Color.parseColor(colorCode))
            } catch (e: Exception) {}
        } else {
            holder.tvStatus.visibility = View.GONE
        }
        
        // Admin Logic
        if (isAdmin) {
            // Show Contact Button for Admin
            holder.btnContactFamily.visibility = View.VISIBLE
            holder.btnContactFamily.setOnClickListener {
                 val intent = android.content.Intent(android.content.Intent.ACTION_DIAL)
                 intent.data = android.net.Uri.parse("tel:${report.contactNumber}")
                 holder.itemView.context.startActivity(intent)
            }

            // Show Approve/Reject only if PENDING
            if (report.status == "PENDING") {
                holder.actionLayout.visibility = View.VISIBLE
            } else {
                holder.actionLayout.visibility = View.GONE
            }
        } else {
            // Family/Public View
            // STRICT RULE: HIDE CONTACT BUTTON FROM FAMILY
            holder.btnContactFamily.visibility = View.GONE
            holder.actionLayout.visibility = View.GONE
            
            if (allowContact) {
                 // Public Dashboard case - might want to allow contact?
                 // But requirements say "Remove Contact Family Button in My Reports".
                 // In Public Dashboard allowContact is true.
                 holder.btnContactFamily.visibility = View.VISIBLE
                 holder.btnContactFamily.setOnClickListener {
                     val intent = android.content.Intent(android.content.Intent.ACTION_DIAL)
                     intent.data = android.net.Uri.parse("tel:${report.contactNumber}")
                     holder.itemView.context.startActivity(intent)
                 }
            }
        }

        holder.btnApprove.setOnClickListener {
            onAction?.invoke(report, "APPROVE")
            // Adapter refresh handled by Activity
        }

        holder.btnReject.setOnClickListener {
            onAction?.invoke(report, "REJECT")
            // Adapter refresh handled by Activity
        }
        
        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = android.content.Intent(context, ReportDetailsActivity::class.java)
            intent.putExtra("REPORT_ID", report.id) 
            intent.putExtra("ALLOW_CONTACT", allowContact)
            context.startActivity(intent)
        }
    }

    override fun getItemCount() = personList.size
}
