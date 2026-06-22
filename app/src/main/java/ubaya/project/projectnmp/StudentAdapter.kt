package ubaya.project.projectnmp

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import ubaya.project.projectnmp.databinding.StudentCardBinding

class StudentAdapter(var students: ArrayList<Student>, val isFriendList: Boolean = false)
    : RecyclerView.Adapter<StudentAdapter.StudentViewHolder>() {

    class StudentViewHolder(val binding: StudentCardBinding): RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
        val binding = StudentCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return StudentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StudentViewHolder, position: Int) {
        val student = students[position]

        holder.binding.txtNama.text = student.nama
        holder.binding.txtNRP.text = student.nrp
        holder.binding.txtProgram.text = student.program

        Picasso.get().load(student.photoUrl).into(holder.binding.imgStudent)

        if (isFriendList) {

            holder.binding.btnEmail.visibility = View.VISIBLE

            holder.binding.root.setOnClickListener(null)
            holder.binding.root.isClickable = false

            holder.binding.btnEmail.setOnClickListener {
                val intent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:")
                    putExtra(Intent.EXTRA_EMAIL, arrayOf(student.email))
                    putExtra(Intent.EXTRA_SUBJECT, "Hello ${student.nama}")
                }
                holder.itemView.context.startActivity(intent)
            }
        } else {

            holder.binding.btnEmail.visibility = View.GONE

            holder.binding.root.setOnClickListener {
                val intent = Intent(holder.itemView.context, StudentDetail::class.java)
                intent.putExtra("student_nrp", student.nrp)
                holder.itemView.context.startActivity(intent)
            }
        }
    }

    override fun getItemCount(): Int = students.size

    fun updateData(newStudents: ArrayList<Student>) {
        students.clear()
        students.addAll(newStudents)
        notifyDataSetChanged()
    }
}